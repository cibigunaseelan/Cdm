use crate::{collect_files, Error, TorrentFile};
use std::fs::File;
use std::io::Read;
use std::path::Path;

/// Bound metainfo reads. Ordinary torrent payloads are not subject to this limit.
const MAX_METADATA_BYTES: u64 = 16 * 1024 * 1024;

#[derive(Debug, PartialEq, Eq)]
pub struct TorrentSummary {
    pub name: Option<String>,
    pub info_hash: String,
    pub total_bytes: u64,
    pub files: Vec<TorrentFile>,
}

/// Inspect a local v1 or v1-compatible .torrent file. Never creates a session,
/// connects to peers or trackers, schedules downloads, or writes to disk.
pub fn inspect_torrent_file(path: &Path) -> Result<TorrentSummary, Error> {
    let metadata = path
        .metadata()
        .map_err(|error| Error::InvalidSource(format!("could not inspect local file: {error}")))?;
    if !metadata.is_file() {
        return Err(Error::InvalidSource("expected a regular file".into()));
    }
    if metadata.len() > MAX_METADATA_BYTES {
        return Err(Error::InvalidSource(
            "torrent metainfo exceeds 16 MiB".into(),
        ));
    }
    let file = File::open(path)
        .map_err(|error| Error::InvalidSource(format!("could not open local file: {error}")))?;
    let mut bytes = Vec::new();
    file.take(MAX_METADATA_BYTES + 1)
        .read_to_end(&mut bytes)
        .map_err(|error| Error::InvalidSource(format!("could not read local file: {error}")))?;
    if bytes.len() as u64 > MAX_METADATA_BYTES {
        return Err(Error::InvalidSource(
            "torrent metainfo exceeds 16 MiB".into(),
        ));
    }

    let meta = librqbit::torrent_from_bytes(&bytes)
        .map_err(|_| Error::InvalidSource("invalid torrent metainfo".into()))?;
    let info_hash = hex::encode(meta.info_hash.0);
    let raw = meta.info.data;
    let total = match (raw.length, raw.files.as_deref()) {
        (Some(length), None) => Some(length),
        (None, Some(files)) => files
            .iter()
            .try_fold(0_u64, |sum, file| sum.checked_add(file.length)),
        _ => None,
    };
    let invalid_geometry =
        || Error::InvalidSource("invalid torrent file list or piece lengths".into());
    let total = total
        .filter(|&length| length > 0)
        .ok_or_else(invalid_geometry)?;
    // Validate geometry before calling librqbit: the on-disk piece hashes and
    // the declared size must agree, including when multiple file sizes are summed.
    let piece_bytes = raw.pieces.as_ref().len() as u64;
    if raw.piece_length == 0
        || !piece_bytes.is_multiple_of(20)
        || total.div_ceil(u64::from(raw.piece_length)) != piece_bytes / 20
    {
        return Err(invalid_geometry());
    }
    let info = raw.validate().map_err(|_| invalid_geometry())?;
    Ok(TorrentSummary {
        name: info.name().map(|name| name.into_owned()),
        info_hash,
        total_bytes: total,
        files: collect_files(&info)?,
    })
}
