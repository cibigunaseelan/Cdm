use core_torrent::{inspect_torrent_file, Error, TorrentSummary};
use std::io::{self, Write};
use std::path::Path;
use std::process::ExitCode;

const HELP: &str = "usage: cdm torrent-inspect <local .torrent file>\n";

pub(super) fn run(mut args: impl Iterator<Item = String>) -> ExitCode {
    let mut first = args.next();
    if first.as_deref() == Some("--") {
        first = args.next();
    } else if let Some("-h" | "--help") = first.as_deref() {
        if args.next().is_none() {
            print!("{HELP}");
            return ExitCode::SUCCESS;
        }
        return super::fail(HELP.trim_end());
    }
    let Some(path) = first else {
        return super::fail(HELP.trim_end());
    };
    if args.next().is_some() {
        return super::fail(HELP.trim_end());
    }

    let summary = match inspect_torrent_file(Path::new(&path)) {
        Ok(summary) => summary,
        Err(Error::UnsafePath(path)) => {
            return super::fail(&format!("unsafe torrent path: {path:?}"))
        }
        Err(error) => return super::fail(&error.to_string()),
    };
    match write_summary(io::stdout().lock(), &summary) {
        Ok(()) => ExitCode::SUCCESS,
        Err(error) if error.kind() == io::ErrorKind::BrokenPipe => ExitCode::SUCCESS,
        Err(error) => super::fail(&error.to_string()),
    }
}

fn write_summary(mut out: impl Write, info: &TorrentSummary) -> io::Result<()> {
    // Debug-quote names from untrusted metadata to escape terminal controls
    // and preserve unambiguous paths containing spaces.
    if let Some(name) = &info.name {
        writeln!(out, "Name: {name:?}")?;
    } else {
        writeln!(out, "Name: (not set)")?;
    }
    writeln!(out, "Info hash (v1): {}", info.info_hash)?;
    writeln!(
        out,
        "{} file(s), {} bytes",
        info.files.len(),
        info.total_bytes
    )?;
    for file in &info.files {
        writeln!(out, "[{}] {} bytes {:?}", file.index, file.size, file.path)?;
    }
    Ok(())
}
