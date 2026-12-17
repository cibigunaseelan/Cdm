import { expect, test } from "@playwright/test";
import { resolve } from "node:path";

test("local media page gets a closed-shadow button that sends only an extension message", async ({ page }) => {
  await page.addInitScript(() => {
    const messages: unknown[] = [];
    Object.assign(window, { __extensionMessages: messages });
    Object.defineProperty(window, "chrome", {
      configurable: false,
      value: {
        runtime: {
          id: "test-extension",
          sendMessage(message: unknown, callback?: (response: unknown) => void) {
            messages.push(message);
            callback?.({ status: "request accepted" });
          },
          onMessage: { addListener() {} },
        },
        storage: { local: { get(_key: string, callback: (result: unknown) => void) { callback({}); } } },
      },
    });
  });
  await page.goto("/");
  await page.addScriptTag({ path: resolve("dist/content.js") });
  const control = page.locator("#cdm-media-control");
  await expect(control).toBeAttached();
  expect(await control.evaluate((element) => element.shadowRoot)).toBeNull();
  const viewport = page.viewportSize();
  await page.mouse.click((viewport?.width ?? 1280) - 80, (viewport?.height ?? 720) - 24);
  await expect.poll(() => page.evaluate(() => (window as Window & { __extensionMessages?: unknown[] }).__extensionMessages?.length ?? 0)).toBe(1);
  const message = await page.evaluate(() => (window as Window & { __extensionMessages?: Array<{ type?: string; candidate?: { url?: string } }> }).__extensionMessages?.[0]);
  expect(message?.type).toBe("ADD_MEDIA");
  expect(message?.candidate?.url).toContain("/media/sample.mp4");
});

test("popup asks to rescan when the active tab changed after discovery", async ({ page }) => {
  await page.addInitScript(() => {
    const fixture = { activeTabId: 7, sent: 0 };
    Object.assign(window, { __popupFixture: fixture });
    Object.defineProperty(window, "chrome", {
      configurable: false,
      value: {
        runtime: {
          id: "test-extension",
          sendMessage(message: { type: string }, callback: (response: unknown) => void) {
            if (message.type === "SCAN_ACTIVE_TAB") {
              callback({
                candidates: [{ url: location.origin + "/media/sample.mp4" }],
                pageUrl: location.href,
                title: "Fixture",
              });
            } else {
              fixture.sent++;
              callback({ status: "Cdm opened the download for review" });
            }
          },
        },
        permissions: { contains(_request: unknown, callback: (granted: boolean) => void) { callback(false); } },
        storage: { local: { get(_key: string, callback: (result: unknown) => void) { callback({}); } } },
        tabs: {
          query(_filter: unknown, callback: (tabs: Array<{ id: number; url: string }>) => void) {
            callback([{ id: fixture.activeTabId, url: location.href }]);
          },
        },
      },
    });
  });
  await page.goto("/");
  await page.setContent('<input id="headers" type="checkbox"><button id="scan">Scan this page</button><p id="status" role="status"></p><ul id="media"></ul>');
  await page.addScriptTag({ path: resolve("dist/popup.js"), type: "module" });
  await page.getByRole("button", { name: "Scan this page" }).click();
  const send = page.getByRole("button", { name: "Send to Cdm" });
  await expect(send).toBeEnabled();
  await page.evaluate(() => {
    (window as Window & { __popupFixture?: { activeTabId: number } }).__popupFixture!.activeTabId = 8;
  });
  await send.click();
  await expect(page.getByRole("status")).toHaveText("Active tab changed. Scan this page again.");
  await expect(send).toBeEnabled();
  expect(await page.evaluate(() => (window as Window & { __popupFixture?: { sent: number } }).__popupFixture?.sent)).toBe(0);
});
