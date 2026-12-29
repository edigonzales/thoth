// node messen.cjs <Biblios site> <Blog site> [test directory] > messung.tsv
// Use trusted local builds. All requests stay inside Playwright.
const fs = require("node:fs");
const path = require("node:path");
const assert = require("node:assert/strict");
const { chromium } = require("playwright");

const tasks = fs.readFileSync(path.join(process.argv[4] || __dirname, "aufgaben.tsv"), "utf8")
  .trimEnd().split(/\r?\n/).slice(1).map(line => line.split("\t"));
const origin = "https://audit.invalid";

async function measure(browser, folder, moduleName) {
  const docs = moduleName === "Biblios";
  const route = docs ? "/search/" : "/search.html";
  const root = path.resolve(folder);
  const read = name => fs.readFileSync(path.join(root, name), "utf8");
  const html = read(docs ? "search/index.html" : "search.html");
  const privateHtml = docs ? html.replace(/<script [^>]*src="[^"]*search-index\.js"[^>]*><\/script>/, "")
    .replace('data-static-index="true"', 'data-static-index="false"')
    .replace(/data-search-index-url="[^"]+"/, 'data-search-index-url="/api/search-index"') : html;
  const indexPath = docs ? "/api/search-index" : "/assets/search-index.json";
  const all = JSON.parse(read(docs ? "search-index.json" : indexPath));
  // Artificial access boundary in a copy of public data, no production identities.
  const limited = all.filter(r => docs ? r.component !== "refhb" : !/^INTERLIS leicht gemacht/i.test(r.title));
  assert(limited.length && limited.length < all.length);
  const href = r => decodeURIComponent(docs ? r.route : r.url);
  const allowed = new Set(limited.map(href));
  const titles = new Map(all.map(r => [href(r), r.title]));
  const page = await browser.newPage();
  const errors = [];
  page.on("pageerror", e => errors.push(e.message));
  let mode, requests = 0;
  await page.route("**/*", request => {
    const url = new URL(request.request().url());
    const file = url.pathname;
    if (url.origin !== origin) return request.abort();
    if (file === route) return request.fulfill({ contentType: "text/html; charset=utf-8",
      body: mode === "static" ? html : privateHtml });
    if (file === indexPath) {
      requests++;
      return request.fulfill({ json: mode === "limited" ? limited : all,
        headers: { "Cache-Control": mode === "static" ? "public" : "private, no-store" } });
    }
    if (file === "/search-index.js" && mode !== "static") errors.push(file);
    if (/\/(lunr\.min|search|search-core|search-index)\.js$/.test(file)) {
      return request.fulfill({ path: path.join(root, file) });
    }
    return request.abort();
  });

  async function search(q, view) {
    mode = view;
    const before = requests;
    await page.goto(origin + route + "?q=" + encodeURIComponent(q));
    await page.waitForSelector("#search-results > *", { state: "attached" });
    if (mode !== "static") assert.equal(requests, before + 1);
    const hits = await page.evaluate(docs => {
      const links = docs ? ".search-result" : "li";
      return Array.from(document.querySelectorAll("#search-results " + links), row =>
        [...new Set(Array.from(row.querySelectorAll("a"), a => decodeURIComponent(a.pathname + a.hash)))]);
    }, docs);
    assert.deepEqual(errors, []);
    assert(hits.length || await page.locator("#search-results p").innerText()
      .then(s => /keine (treffer|ergebnisse|suchergebnisse)|no results/i.test(s)), q);
    for (const group of hits) {
      assert(group.length);
      for (const url of group) assert(mode === "limited" ? allowed.has(url) : titles.has(url), url);
    }
    return hits;
  }

  for (const [id, mod, , q, , target] of tasks.filter(t => t[1] === moduleName)) {
    if (target) assert(titles.has(target), target);
    const hits = await search(q, "static");
    assert.deepEqual(await search(q, "member"), hits, id);
    const after = await search(q, "limited");
    const rank = list => target ? list.findIndex(g => g.includes(target)) + 1 : "";
    const top = list => [0, 1, 2].flatMap(i => [titles.get(list[i]?.[0]), list[i]?.join(" | ")]);
    if (target && !allowed.has(target)) assert.equal(rank(after), 0, id);
    console.log([id, mod, q, hits.length, rank(hits), ...top(hits),
      hits.flat().filter(x => !allowed.has(x)).length, after.length, rank(after), ...top(after)].join("\t"));
  }
  await page.close();
}

(async () => {
  const browser = await chromium.launch();
  try {
    console.error("Chromium", browser.version());
    console.log(["ID","Modul","Anfrage","Treffer","Zielrang","Titel 1","Links 1","Titel 2","Links 2",
      "Titel 3","Links 3","Geschützte Links","Treffer ohne Recht","Zielrang ohne Recht",
      "Titel 1 ohne Recht","Links 1 ohne Recht","Titel 2 ohne Recht","Links 2 ohne Recht",
      "Titel 3 ohne Recht","Links 3 ohne Recht"].join("\t"));
    await measure(browser, process.argv[2], "Biblios");
    await measure(browser, process.argv[3], "Blog");
  } finally {
    await browser.close();
  }
})().catch(e => { console.error(e); process.exitCode = 1; });
