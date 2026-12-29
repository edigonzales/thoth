// Run from the repository root with node --test thoth-core/src/test/js/search.test.cjs
const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const root = path.resolve(__dirname, "../../../..");
const source = fs.readFileSync(path.join(root, "thoth-core/src/main/resources/site-assets/search-core.js"), "utf8");

for (const moduleName of ["thoth-biblios", "thoth-blog"]) {
  const lunr = require(path.join(root, moduleName, "src/main/resources/site-assets/lunr.min.js"));
  const window = { lunr };
  vm.runInNewContext(source, { window });
  const build = (docs, english = false) => window.ThothSearch.create(docs, {
    ref: "url", fields: { title: 4, text: 1, inlineCode: 1 }, english
  });
  const search = build([
    { url: "other", title: "INTERLIS #6", text: "61 MCP C REB" },
    { url: "series", title: "INTERLIS #61 - Model Context Protocol (MCP)", text: "C++" },
    { url: "option", title: "Überblick: ÖREB", text: "--disableValidation" }
  ]);
  const ids = q => Array.from(search(q), doc => doc.url);

  test(moduleName + " uses case only to rank title and inline matches", () => {
    const find = build([
      { url: "full", title: "XmlReader" },
      { url: "part", title: "Using xmlreader" },
      { url: "code", title: "Reference", inlineCode: "XMLReader" },
      { url: "body", title: "Example", text: "XMLReader" }
    ]);
    const order = query => Array.from(find(query), doc => doc.url);
    assert.deepEqual(order("XMLReader"), ["full", "code", "part", "body"]);
    assert.deepEqual(order("xmlreader").slice(0, 2), ["full", "part"]);
    assert.deepEqual(order("xmlreader").sort(), order("XMLReader").sort());
    assert.deepEqual(order("XMLREADER"), order("xmlreader"));
  });

  test(moduleName + " matches the whole case-sensitive phrase and normalises accents", () => {
    const find = build([
      { url: "folded", title: "Öreb api guide" },
      { url: "exact", title: "New ÖREB API guide" },
      { url: "partial", title: "Details", inlineCode: "ÖREB APIs API" }
    ]);
    assert.equal(find("O\u0308REB API")[0].url, "exact");
    assert.equal(find("öreb api")[0].url, "folded");
    assert.equal(find("ÖREB APIs")[0].url, "partial");
  });

  test(moduleName + " ranks an inline explanation above repeated listing matches", () => {
    const adapter = fs.readFileSync(path.join(root, moduleName, "src/main/resources/site-assets/search.js"), "utf8");
    const document = { body: { dataset: {} }, documentElement: { lang: "de" }, getElementById: () => null, querySelector: () => null };
    const env = { window: { ...window, location: { search: "" } }, document, URLSearchParams };
    // Expose the actual field configuration only in the test context.
    vm.runInNewContext(adapter.replace(/\}\)\(\);\s*$/, "window.build = createSearch; })();"), env);
    const field = moduleName === "thoth-blog" ? "body" : "content";
    const listing = { route: "/a", url: "/a", title: "Example", [field]: "alpha alpha alpha beta" };
    const explanation = { route: "/b", url: "/b", title: "Reference", [field]: "The keyword alpha means something" };
    assert.equal(env.window.build([listing, explanation])("alpha")[0], listing);
    const ranked = env.window.build([listing, { ...explanation, inlineCode: "alpha" }]);
    assert.deepEqual(Array.from(ranked("alpha"), row => row.title), ["Reference", "Example"]);
    assert.equal(ranked("beta")[0], listing);
  });

  test(moduleName + " treats pasted titles and command lines as text", () => {
    assert.equal(ids("INTERLIS #61 - Model Context Protocol (MCP)")[0], "series");
    assert.equal(ids("#61")[0], "series");
    assert.deepEqual(ids("Überblick: ÖREB"), ["option"]);
    assert.deepEqual(ids("--disableValidation"), ["option"]);
    assert.deepEqual(ids("xyzqpr"), []);
    assert.deepEqual(ids(" - : * + ? # "), []);
  });

  test(moduleName + " keeps Unicode, combining marks and technical tokens distinct", () => {
    assert.deepEqual(ids("O\u0308REB"), ["option"]);
    assert.deepEqual(ids("REB"), ["other"]);
    assert.deepEqual(ids("C++"), ["series"]);
    assert.deepEqual(ids("C"), ["other"]);
  });

  test(moduleName + " prefers coverage, keeps partial results and deduplicates URLs", () => {
    assert.deepEqual(ids("MCP context"), ["series"]);
    assert.equal(ids("MCP xyzqpr").length, 2);
    const row = { url: "one", title: "One" };
    assert.equal(build([row, row])("one").length, 1);
    assert.equal(build([])("one").length, 0);
  });

  test(moduleName + " adds at most one stronger title match missing one distinct word", () => {
    const full = { url: "full", title: "Sichten", text: "Kreisbogen und andere Segmente definieren" };
    const partial = { url: "partial", title: "Kreisbogen" };
    const other = { url: "other", title: "Beispiel mit Kreisbogen und weiteren Elementen" };
    const find = build([partial, full, other]);
    for (const q of ["Kreisbogen definieren", "Kreisbogen Kreisbogen definieren"]) {
      assert.deepEqual(Array.from(find(q), row => row.url), ["full", "partial"]);
    }
    assert.deepEqual(Array.from(build([full])("Kreisbogen definieren")), [full]);
    const exact = { ...full, inlineCode: "Kreisbogen definieren" };
    assert.deepEqual(Array.from(build([partial, exact])("Kreisbogen definieren")), [exact]);
    const named = { ...full, title: "Kreisbogen definieren" };
    assert.deepEqual(Array.from(build([partial, named])("Kreisbogen definieren")), [named]);
    const stronger = { ...full, title: "Kreisbogen und andere Elemente definieren" };
    assert.deepEqual(Array.from(build([stronger, partial])("Kreisbogen definieren")), [stronger]);
    const weak = { url: "weak", title: "Beispiel", text: "Kreisbogen" };
    assert.deepEqual(Array.from(build([full, weak])("Kreisbogen definieren")), [full]);
  });

  test(moduleName + " requires two title words with several complete results", () => {
    const full = [
      { url: "1", title: "Guide", text: "INTERLIS in QGIS validieren" },
      { url: "2", title: "Hilfe", text: "QGIS Daten mit INTERLIS validieren" }
    ];
    const q = "INTERLIS QGIS validieren";
    const order = Array.from(build(full)(q));
    const partial = { url: "3", title: "QGIS INTERLIS" };
    assert.deepEqual(Array.from(build([...full, partial])(q)), [order[0], partial, order[1]]);
    for (const doc of [
      { ...partial, title: "QGIS", text: "INTERLIS" },
      { ...partial, title: "QGIS QGIS" },
      { ...partial, title: "QGIS QGIS", text: "INTERLIS" }
    ]) {
      assert.deepEqual(Array.from(build([...full, doc])(q)), order);
    }
  });

  test(moduleName + " promotes only a corroborated uppercase keyword from ranks 4 to 10", () => {
    const titles = Array.from({ length: 10 }, (_, i) => ({ url: String(i), title: "Topic" }));
    const first = { url: "rule", title: "Rule", inlineCode: "TOPIC" };
    const second = { url: "example", title: "Example", inlineCode: "TOPIC" };
    const order = (n, code, q = "topic") =>
      Array.from(build([...titles.slice(0, n), ...code])(q), row => row.url);
    assert.deepEqual(order(3, [first, second]), ["0", "1", "rule", "2", "example"]);
    assert.deepEqual(order(9, [first, second]).slice(0, 3), ["0", "1", "rule"]);
    assert.deepEqual(order(10, [first, second]).slice(0, 3), ["0", "1", "2"]);
    assert.deepEqual(order(1, [first, second]), ["0", "rule", "example"]);
    assert.deepEqual(order(3, [first, first]), ["0", "1", "2", "rule"]);
    for (const inlineCode of ["Topic", "TOPICS", "topic", ""]) {
      assert.deepEqual(order(3, [first, { ...second, inlineCode, text: "TOPIC" }]).slice(0, 3),
        ["0", "1", "2"]);
    }
    for (const q of ["Topic", "topic topic", "--topic", "topic missing"]) {
      assert.deepEqual(order(3, [first, second], q).slice(0, 3), ["0", "1", "2"]);
    }
    assert.deepEqual(order(3, [first, second], "TOPIC").slice(0, 3), ["0", "1", "2"]);
  });

  test(moduleName + " uses only the current index to confirm a lowercase keyword", () => {
    const posts = ["One", "Two", "Three"].map(url => ({ url, title: "Bag " + url }));
    const visible = [...posts, { url: "guide", title: "Guide", inlineCode: "BAG" }];
    const restricted = { url: "private", title: "Example", inlineCode: "BAG OF" };
    const third = docs => build(docs)("bag")[2].url;
    assert.equal(third([...visible, restricted]), "guide");
    assert.equal(third(visible), "Three");
  });

  test(moduleName + " expands only single title word prefixes of at least five letters", () => {
    const find = build([
      { url: "chapter", title: "3.8.12. Linienzüge" },
      { url: "body", title: "Notes", text: "Linienzüge" },
      { url: "code", title: "Examples", inlineCode: "Linienzüge" },
      { url: "suffix", title: "Polylinien" },
      { url: "ids", title: "Model2Data Model_Name" }
    ]);
    const matches = q => Array.from(find(q), doc => doc.url);
    assert.deepEqual(matches("Linie"), ["chapter"]);
    assert.deepEqual(matches("LINIENZU\u0308"), ["chapter"]);
    for (const q of ["Lini", "Linie Linie", "Linie xyz", "Model2", "Model_"]) {
      assert.deepEqual(matches(q), []);
    }
  });

  test(moduleName + " preserves direct hits, skips duplicates and protects the first result", () => {
    const prefix = { url: "extra", title: "Schemaimport" };
    const body = { url: "body", title: "Guide", text: "Schema" };
    const find = build([
      body, prefix, { url: "title", title: "Schema" },
      { url: "code", title: "Schemaexport", inlineCode: "Schema" }
    ]);
    assert.deepEqual(Array.from(find("Schema"), doc => doc.url), ["title", "code", "extra", "body"]);
    assert.deepEqual(Array.from(build([body, prefix])("schema"), doc => doc.url), ["body", "extra"]);
    assert.deepEqual(Array.from(build([body])("schema"), doc => doc.url), ["body"]);
  });

  test(moduleName + " gives overlapping hits their title rank only when prefixes add results", () => {
    const title = { url: "title", title: "Struktur" };
    const code = { url: "code", title: "Kapitel", inlineCode: "Struktur" };
    const body = { url: "body", title: "Guide", text: "Struktur Struktur Struktur" };
    const both = { url: "both", title: "3.6.4. Strukturattribute", text: "Eine Struktur mit vielen Attributen." };
    const added = { url: "new", title: "Neue Strukturen" };
    const order = docs => Array.from(build(docs)("Struktur"), doc => doc.url);
    assert.deepEqual(order([title, body, both]), ["title", "body", "both"]);
    assert.deepEqual(order([title, body, both, added, code]), ["title", "code", "both", "new", "body"]);
    assert.deepEqual(order([body, both, added]), ["body", "both", "new"]);
    // With only prefix hits, even a numbered single-word title keeps its Lunr rank.
    assert.deepEqual(order([added, { url: "one", title: "2.3.4.5. Strukturelemente" }]), ["new", "one"]);
  });

  test(moduleName + " limits English stemming and stop words to English mode", () => {
    const docs = [{ url: "one", title: "The guide", text: "documents" }];
    assert.equal(build([{ url: "two", title: "The documents" }])("document").length, 1);
    assert.equal(build(docs)("the").length, 1);
    assert.equal(build(docs)("document").length, 0);
    assert.equal(build(docs, true)("the").length, 0);
    assert.equal(build(docs, true)("document").length, 1);
  });
}

function bibliosSearch() {
  const adapter = fs.readFileSync(path.join(root, "thoth-biblios/src/main/resources/site-assets/search.js"), "utf8");
  const lunr = require(path.join(root, "thoth-biblios/src/main/resources/site-assets/lunr.min.js"));
  const window = { lunr, location: { search: "" } };
  const document = { body: { dataset: {} }, documentElement: { lang: "de" }, getElementById: () => null, querySelector: () => null };
  const env = { window, document, URLSearchParams };
  vm.runInNewContext(source, env);
  vm.runInNewContext(adapter.replace(/\}\)\(\);\s*$/, "window.build = createSearch; window.group = groupChapters; })();"), env);
  return window;
}

test("Biblios groups only identical ranked chapters across visible editions", () => {
  const window = bibliosSearch();
  const chapter = {
    kind: "chapter", component: "guide", version: "main", route: "/guide/main/start/#intro",
    title: "Intro", sectionPath: "Guide > Intro", content: "Use the API", inlineCode: "API"
  };
  const older = { ...chapter, version: "release/1", route: "/guide/release/1/start/#intro" };
  const other = { ...chapter, component: "other", route: "/other/main/start/#intro" };
  const group = rows => Array.from(window.group(rows), editions => Array.from(editions));
  assert.deepEqual(group([older, other, chapter]), [[older, chapter], [other]]);
  assert.deepEqual(group([chapter]), [[chapter]]);
  for (const change of [
    { kind: "page" }, { route: "/guide/release/1/other/#intro" }, { route: "/guide/release/1/start/#next" },
    { title: "Introduction" }, { sectionPath: "Other > Intro" }, { content: "See the API" }, { inlineCode: "" }
  ]) {
    assert.equal(group([chapter, { ...older, ...change }]).length, 2);
  }
});

test("Biblios adds one partial chapter with only its authorised edition links", () => {
  const window = bibliosSearch();
  const full = { route: "/general/", title: "Guide", content: "Kreisbogen in diesem Modell definieren" };
  const chapter = { route: "/guide/main/#arc", component: "guide", version: "main",
    kind: "chapter", title: "Kreisbogen", content: "ARCS" };
  const archive = { ...chapter, route: "/guide/old/#arc", version: "old" };
  const groups = rows => Array.from(window.group(window.build(rows)("Kreisbogen definieren")),
    editions => Array.from(editions, row => row.route));
  assert.deepEqual(groups([full, chapter, archive]), [[full.route], [chapter.route, archive.route]]);
  assert.deepEqual(groups([full, chapter]), [[full.route], [chapter.route]]);
  assert.deepEqual(groups([full]), [[full.route]]);
});

test("Biblios counts distinct authorised chapters for keyword promotion and rank", () => {
  const window = bibliosSearch();
  const chapter = (id, title, inlineCode = "", version = "main") => ({
    kind: "chapter", component: "guide", version, route: "/guide/" + version + "/#" + id,
    title, inlineCode
  });
  const rows = [chapter("a", "Bag"), chapter("a", "Bag", "", "archive"),
    chapter("b", "Bag"), chapter("c", "Bag"), chapter("d", "Details", "BAG"),
    chapter("d", "Details", "BAG", "archive")];
  const groups = docs => Array.from(window.group(window.build(docs)("bag")),
    editions => Array.from(editions, row => row.route.split("#")[1]).join(""));
  assert.deepEqual(groups(rows), ["aa", "b", "c", "dd"]);
  assert.deepEqual(groups([...rows, chapter("e", "Example", "BAG")]), ["aa", "b", "dd", "c", "e"]);
});

test("private searches leave form navigation to the server and recheck restored pages", () => {
  const listeners = {};
  const window = { addEventListener: (name, listener) => { listeners[name] = listener; } };
  let clears = 0, reloads = 0;
  const location = { reload: () => reloads++ };
  vm.runInNewContext(source, { window, location });
  window.ThothSearch.bindForm({ replaceChildren: () => clears++ }, () => assert.fail(), false);
  listeners.pageshow({ persisted: false });
  assert.equal(reloads, 0);
  listeners.pagehide();
  assert.equal(clears, 1);
  listeners.pageshow({ persisted: true });
  assert.equal(reloads, 1);
  assert.equal(listeners.popstate, undefined);
});
