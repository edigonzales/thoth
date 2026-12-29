// Evaluate only after reviewing the ratings against the current result links.
const fs = require("node:fs");
const path = require("node:path");
const assert = require("node:assert/strict");

function rows(file) {
  return fs.readFileSync(path.join(process.argv[2] || __dirname, file + ".tsv"), "utf8")
    .trimEnd().split(/\r?\n/).slice(1).map(line => line.split("\t"));
}
const tasks = rows("aufgaben");
const results = new Map(rows("messung").map(row => [row[0], row]));
const ratings = new Map(rows("bewertung").map(row => [row[0], row]));
assert.equal(results.size, tasks.length);
assert.equal(ratings.size, tasks.filter(t => t[2] === "Themensuche").length);

for (const limited of [false, true]) {
  for (const mod of ["Biblios", "Blog"]) {
    const lookups = [], topics = [];
    for (const [id, moduleName, kind, q, , target] of tasks) {
      if (moduleName !== mod) continue;
      const r = results.get(id);
      assert.equal(r[1], mod);
      assert.equal(r[2], q);
      const count = Number(r[limited ? 12 : 3]);
      if (kind === "Nachschlagen") {
        assert(target);
        const rank = Number(r[limited ? 13 : 4]);
        assert(Number.isInteger(rank) && rank >= 0 && rank <= count);
        lookups.push(rank);
      } else {
        const rating = ratings.get(id);
        assert.equal(rating[1], q);
        const scores = limited ? rating.slice(6, 9) : rating.slice(2, 5);
        for (let i = 0; i < 3; i++) {
          assert(i < count ? ["0", "1", "2"].includes(scores[i]) : scores[i] === "–", id);
        }
        topics.push(scores.filter(s => s !== "–").map(Number));
      }
    }
    const positions = topics.flat();
    console.log(mod, limited ? "eingeschränkt" : "voll",
      "\n  Nachschlagen", lookups.length, "Rang 1", lookups.filter(n => n === 1).length,
      "Top 3", lookups.filter(n => n > 0 && n <= 3).length,
      "\n  Themen", topics.length, "direkt auf Rang 1", topics.filter(t => t[0] === 2).length,
      "direkt in Top 3", topics.filter(t => t.includes(2)).length,
      "\n  Sichtbare Plätze", positions.length, "davon direkt, ergänzend, ohne Nutzen",
      [2, 1, 0].map(s => positions.filter(n => n === s).length));
  }
}
