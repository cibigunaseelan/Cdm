use crate::{run_download, Parsed};
use core_api::AddRequest;
use core_http::downloader::Options;
use core_types::AfterQueue;
use std::collections::HashSet;
use std::fs::File;
use std::io::Read;
use std::process::ExitCode;
use url::Url;

const MAX_BYTES: usize = 256 * 1024;
const MAX_URLS: usize = 100;

pub(crate) enum BatchError {
    Input(String),
    Download(ExitCode),
}

fn parse_links(raw: &str) -> Result<Vec<String>, String> {
    let mut urls = Vec::new();
    let mut seen = HashSet::new();
    for (index, line) in raw.lines().enumerate() {
        let line = line.trim().trim_start_matches('\u{feff}');
        if line.is_empty() || line.starts_with('#') {
            continue;
        }
        let error = || {
            format!(
                "line {} must contain an HTTP(S) URL without credentials",
                index + 1
            )
        };
        let mut parsed = Url::parse(line).map_err(|_| error())?;
        if !matches!(parsed.scheme(), "http" | "https")
            || parsed.host().is_none()
            || !parsed.username().is_empty()
            || parsed.password().is_some()
            || line.chars().any(char::is_whitespace)
        {
            return Err(error());
        }
        parsed.set_fragment(None);
        let canonical = parsed.to_string();
        if seen.insert(canonical.clone()) {
            if urls.len() >= MAX_URLS {
                return Err(format!("batch is limited to {MAX_URLS} distinct URLs"));
            }
            urls.push(canonical);
        }
    }
    if urls.is_empty() {
        return Err("batch contains no download URLs".into());
    }
    Ok(urls)
}

fn read_links(path: &str) -> Result<Vec<String>, String> {
    let info = std::fs::metadata(path).map_err(|e| format!("could not inspect batch file: {e}"))?;
    if !info.is_file() {
        return Err("batch input must be a regular file".into());
    }
    if info.len() > MAX_BYTES as u64 {
        return Err("batch file must be at most 256 KiB".into());
    }
    let file = File::open(path).map_err(|e| format!("could not open batch file: {e}"))?;
    let mut contents = Vec::new();
    file.take(MAX_BYTES as u64 + 1)
        .read_to_end(&mut contents)
        .map_err(|e| format!("could not read batch file: {e}"))?;
    if contents.len() > MAX_BYTES {
        return Err("batch file must be at most 256 KiB".into());
    }
    let contents = std::str::from_utf8(&contents).map_err(|_| "batch file must be UTF-8")?;
    parse_links(contents)
}

pub(crate) async fn run(mut args: impl Iterator<Item = String>) -> Result<(), BatchError> {
    let mut file = None;
    let mut destination = ".".to_string();
    let mut quiet = false;
    while let Some(arg) = args.next() {
        match arg.as_str() {
            "-h" | "--help" => {
                print!("{}", crate::USAGE);
                return Ok(());
            }
            "-o" | "--output" => {
                destination = args
                    .next()
                    .filter(|path| !path.trim().is_empty())
                    .ok_or_else(|| BatchError::Input("batch output path is required".into()))?
            }
            "--quiet" => quiet = true,
            _ if arg.starts_with('-') => {
                return Err(BatchError::Input(format!("unknown batch option {arg}")));
            }
            _ if file.is_none() => file = Some(arg),
            _ => {
                return Err(BatchError::Input(
                    "batch accepts a single manifest file".into(),
                ));
            }
        }
    }
    let file = file.ok_or_else(|| BatchError::Input("batch manifest file is required".into()))?;
    let urls = read_links(&file).map_err(BatchError::Input)?;
    let total = urls.len();
    for (index, url) in urls.into_iter().enumerate() {
        if !quiet {
            eprintln!("cdm: batch download {}/{total}", index + 1);
        }
        let status = run_download(Parsed {
            add: AddRequest::new(url, destination.clone()),
            base: Options::default(),
            after: AfterQueue::Nothing,
            quiet,
        })
        .await;
        if status != ExitCode::SUCCESS {
            eprintln!(
                "cdm: batch stopped at item {}/{total}; earlier completed files were retained",
                index + 1
            );
            return Err(BatchError::Download(status));
        }
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn skips_comments_and_duplicate_fragments_without_reordering() {
        assert_eq!(
            parse_links("\u{feff}# list\r\n\r\nHTTPS://example.com/one#part\nhttps://example.com/two?version=2\nhttps://example.com/one")
                .unwrap(),
            ["https://example.com/one", "https://example.com/two?version=2"]
        );
    }

    #[test]
    fn rejects_non_download_urls_and_keeps_errors_free_of_url_credentials() {
        for input in [
            "file:///example.txt",
            "https://user:secret@example.com/x",
            "https://example.com/not a URL",
        ] {
            assert_eq!(
                parse_links(input).unwrap_err(),
                "line 1 must contain an HTTP(S) URL without credentials"
            );
        }
    }

    #[test]
    fn rejects_empty_manifest_and_excess_distinct_entries() {
        assert!(parse_links("# empty\n").is_err());
        let input = (0..=MAX_URLS)
            .map(|i| format!("https://example.com/{i}"))
            .collect::<Vec<_>>()
            .join("\n");
        assert!(parse_links(&input).is_err());
    }
}
