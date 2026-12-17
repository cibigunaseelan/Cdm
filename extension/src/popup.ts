import { defaultRules, normalizeCandidates, sanitizeRules, type MediaCandidate } from "./rules";
import browser from "webextension-polyfill";

const status = document.querySelector<HTMLParagraphElement>("#status");
const list = document.querySelector<HTMLUListElement>("#media");
const headerPermission = document.querySelector<HTMLInputElement>("#headers");
const minimumInput = document.querySelector<HTMLInputElement>("#minimum");
const extensionsInput = document.querySelector<HTMLInputElement>("#extensions");
const excludedInput = document.querySelector<HTMLInputElement>("#excluded");
const scanButton = document.querySelector<HTMLButtonElement>("#scan");
const filterControl = document.querySelector<HTMLLabelElement>("#filter-control");
const filterInput = document.querySelector<HTMLInputElement>("#filter-results");
const resultCount = document.querySelector<HTMLParagraphElement>("#result-count");
let resultRows: Array<{ row: HTMLLIElement; searchText: string }> = [];

function updateResultFilter(): void {
  const query = filterInput?.value.trim().toLowerCase() ?? "";
  let visible = 0;
  for (const { row, searchText } of resultRows) {
    row.hidden = !searchText.includes(query);
    if (!row.hidden) visible++;
  }
  if (resultCount) resultCount.textContent = query
    ? visible ? `${visible} of ${resultRows.length} results` : "No results match your filter."
    : "";
}

function filename(pathname: string): string {
  const name = pathname.split("/").filter(Boolean).at(-1);
  if (!name) return "Media file";
  try { return decodeURIComponent(name); } catch { return name; }
}


function setStatus(message: string): void { if (status) status.textContent = message; }

async function scan(): Promise<void> {
  const runtime = browser.runtime as unknown as { getBrowserInfo?: () => Promise<unknown> };
  if (runtime.getBrowserInfo) {
    const privacyPermissions = browser.permissions as unknown as {
      contains: (details: { data_collection_permissions: string[] }) => Promise<boolean>;
      request: (details: { data_collection_permissions: string[] }) => Promise<boolean>;
    };
    const collection = ["websiteActivity", "websiteContent"];
    const alreadyGranted = await privacyPermissions.contains({ data_collection_permissions: collection });
    if (!alreadyGranted && !(await privacyPermissions.request({ data_collection_permissions: collection }))) {
      setStatus("Page inspection permission was not granted.");
      return;
    }
  }
  const [tab] = await browser.tabs.query({ active: true, currentWindow: true });
  if (!tab?.id || !tab.url) { setStatus("Open a normal web page to scan media."); return; }
  const result = await browser.runtime.sendMessage({ type: "SCAN_ACTIVE_TAB", tabId: tab.id }) as { candidates?: MediaCandidate[]; pageUrl?: string; title?: string; error?: string };
  if (!result?.pageUrl || result.error) { setStatus(result?.error ?? "Could not scan this page."); return; }
  const { rules } = await browser.storage.local.get("rules");
  const candidates = normalizeCandidates(result.candidates ?? [], result.pageUrl, sanitizeRules(rules));
  setStatus(candidates.length
    ? `${candidates.length} media ${candidates.length === 1 ? "item" : "items"} found.`
    : result.candidates?.length
      ? "No detected media matched your scan settings."
      : "No media detected. If the page has a player, start playback and scan again.");
  if (filterControl) filterControl.hidden = candidates.length === 0;
  const scannedTabId = tab.id;
  for (const candidate of candidates) {
    const li = document.createElement("li");
    const source = new URL(candidate.url);
    const name = filename(source.pathname);
    const label = document.createElement("div");
    const title = document.createElement("div");
    title.className = "media-name";
    title.textContent = name;
    const site = document.createElement("div");
    site.className = "media-site";
    site.textContent = source.hostname;
    label.append(title, site);
    resultRows.push({ row: li, searchText: `${name} ${source.hostname}`.toLowerCase() });
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "Send to Cdm";
    button.addEventListener("click", async () => {
      button.disabled = true;
      try {
        const [activeTab] = await browser.tabs.query({ active: true, currentWindow: true });
        if (activeTab?.id !== scannedTabId) {
          setStatus("Active tab changed. Scan this page again.");
          return;
        }
        const response = await browser.runtime.sendMessage({ type: "ADD_MEDIA", candidate, pageUrl: result.pageUrl, title: result.title ?? "", tabId: scannedTabId }) as { status?: string } | undefined;
        setStatus(response?.status ?? "Cdm did not respond. Try again.");
      } catch {
        setStatus("Could not reach Cdm. Try again.");
      } finally {
        button.disabled = false;
      }
    });
    li.append(label, button);
    list?.append(li);
  }
}

async function initHeaderCapture(): Promise<void> {
  if (!headerPermission) return;
  headerPermission.checked = await browser.permissions.contains({ origins: ["http://*/*", "https://*/*"] });
  headerPermission.addEventListener("change", async () => {
    if (headerPermission.checked) {
      const granted = await browser.permissions.request({ origins: ["http://*/*", "https://*/*"] });
      headerPermission.checked = granted;
      setStatus(granted ? "Header capture enabled for sites you visit." : "Browser permission was not granted.");
    } else {
      await browser.permissions.remove({ origins: ["http://*/*", "https://*/*"] });
      headerPermission.checked = false;
      setStatus("Header capture disabled.");
    }
  });
}

async function initRules(): Promise<void> {
  const stored = await browser.storage.local.get("rules");
  const rules = sanitizeRules(stored.rules);
  if (minimumInput) minimumInput.value = String(Math.round(rules.minimumBytes / 1_048_576));
  if (extensionsInput) extensionsInput.value = rules.allowedExtensions.join(", ");
  if (excludedInput) excludedInput.value = rules.excludedHosts.join(", ");
  document.querySelector<HTMLButtonElement>("#save-rules")?.addEventListener("click", async () => {
    const parsedExtensions = (extensionsInput?.value ?? "").split(",").map((item) => item.trim().toLowerCase()).filter(Boolean);
    const parsedExcluded = (excludedInput?.value ?? "").split(",").map((item) => item.trim().toLowerCase()).filter(Boolean);
    const rules = sanitizeRules({
      minimumBytes: Number(minimumInput?.value ?? 1) * 1_048_576,
      allowedExtensions: parsedExtensions.length ? parsedExtensions : defaultRules.allowedExtensions,
      excludedHosts: parsedExcluded,
    });
    await browser.storage.local.set({ rules });
    setStatus("Media rules saved.");
  });
}

void initHeaderCapture();
void initRules();
filterInput?.addEventListener("input", updateResultFilter);
scanButton?.addEventListener("click", async () => {
  if (scanButton.disabled) return;
  scanButton.disabled = true;
  scanButton.textContent = "Scanning…";
  list?.setAttribute("aria-busy", "true");
  list?.replaceChildren();
  resultRows = [];
  if (filterControl) filterControl.hidden = true;
  if (filterInput) filterInput.value = "";
  updateResultFilter();
  setStatus("Checking this tab for media…");
  try { await scan(); }
  catch { setStatus("Could not scan this page."); }
  finally {
    list?.setAttribute("aria-busy", "false");
    scanButton.disabled = false;
    scanButton.textContent = "Scan this page";
  }
});
