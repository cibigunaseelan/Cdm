//! Exercise the batch command with only deterministic loopback downloads.
use std::path::Path;
use std::process::{Command, Output};
use testserver::{body, Config, TestServer};

async fn batch(manifest: &Path, folder: &Path, flags: &[&str]) -> Output {
    let manifest = manifest.to_owned();
    let folder = folder.to_owned();
    let flags: Vec<_> = flags.iter().map(|flag| flag.to_string()).collect();
    tokio::task::spawn_blocking(move || {
        Command::new(env!("CARGO_BIN_EXE_cdm"))
            .arg("batch")
            .arg(manifest)
            .arg("-o")
            .arg(folder)
            .arg("--quiet")
            .args(flags)
            .output()
            .unwrap()
    })
    .await
    .unwrap()
}

#[tokio::test(flavor = "multi_thread")]
async fn downloads_each_distinct_manifest_url_in_order() {
    let first =
        TestServer::start(Config::new(200).content_disposition("attachment; filename=first.bin"))
            .await;
    let second =
        TestServer::start(Config::new(400).content_disposition("attachment; filename=second.bin"))
            .await;
    let dir = tempfile::tempdir().unwrap();
    let file = dir.path().join("links.txt");
    std::fs::write(
        &file,
        format!(
            "# download list\n{}\n\n{}\n{}#ignored\n",
            first.url(),
            second.url(),
            first.url()
        ),
    )
    .unwrap();
    let result = batch(&file, dir.path(), &[]).await;
    assert!(result.status.success(), "{:?}", result.status);
    let lines = String::from_utf8(result.stdout).unwrap();
    let paths: Vec<_> = lines.lines().map(Path::new).collect();
    assert_eq!(paths.len(), 2);
    assert_eq!(paths[0].file_name().unwrap(), "first.bin");
    assert_eq!(paths[1].file_name().unwrap(), "second.bin");
    assert_eq!(std::fs::read(paths[0]).unwrap(), body(200));
    assert_eq!(std::fs::read(paths[1]).unwrap(), body(400));
}

#[tokio::test(flavor = "multi_thread")]
async fn invalid_later_entry_stops_before_first_download() {
    let server = TestServer::start(Config::new(200)).await;
    let dir = tempfile::tempdir().unwrap();
    let file = dir.path().join("links.txt");
    std::fs::write(&file, format!("{}\nftp://example.com/file\n", server.url())).unwrap();
    let result = batch(&file, dir.path(), &[]).await;
    assert_eq!(result.status.code(), Some(2));
    assert!(String::from_utf8(result.stderr).unwrap().contains("line 2"));
    assert!(server.requests().is_empty());
}

#[tokio::test(flavor = "multi_thread")]
async fn batch_continues_then_retries_only_the_failed_manifest_line() {
    let first =
        TestServer::start(Config::new(100).content_disposition("attachment; filename=first.bin"))
            .await;
    let second = TestServer::start(
        Config::new(200)
            .fail_first(2, 403, None)
            .content_disposition("attachment; filename=second.bin"),
    )
    .await;
    let third =
        TestServer::start(Config::new(300).content_disposition("attachment; filename=third.bin"))
            .await;
    let dir = tempfile::tempdir().unwrap();
    let file = dir.path().join("links.txt");
    std::fs::write(
        &file,
        format!(
            "# download list\n{}\n\n{}\n{}\n",
            first.url(),
            second.url(),
            third.url()
        ),
    )
    .unwrap();
    let result = batch(&file, dir.path(), &["--continue-on-error"]).await;
    assert_eq!(result.status.code(), Some(1));
    assert!(String::from_utf8_lossy(&result.stderr).contains("retry with --only-lines 4"));
    assert_eq!(
        std::fs::read(dir.path().join("first.bin")).unwrap(),
        body(100)
    );
    assert_eq!(
        std::fs::read(dir.path().join("third.bin")).unwrap(),
        body(300)
    );
    assert!(!dir.path().join("second.bin").exists());
    let before = (first.request_count(), third.request_count());
    let invalid = batch(&file, dir.path(), &["--only-lines", "1,4"]).await;
    assert_eq!(invalid.status.code(), Some(2));
    let result = batch(&file, dir.path(), &["--only-lines", "4"]).await;
    assert!(result.status.success(), "{:?}", result);
    assert_eq!(
        std::fs::read(dir.path().join("second.bin")).unwrap(),
        body(200)
    );
    assert_eq!((first.request_count(), third.request_count()), before);
}
