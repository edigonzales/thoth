// Aus einem vertrauenswürdigen lokalen Thoth-Build lesen. Keine Browser- oder Netzwerkzugriffe.
// node titeltest.cjs /pfad/zur/biblios-site /pfad/zum/blog > titel.csv
'use strict'
const fs = require('node:fs')
const path = require('node:path')
const vm = require('node:vm')
const [, , docsDir, blogDir] = process.argv
if (!docsDir || !blogDir) throw Error('Bitte beide Ausgabeordner angeben (Biblios, Blog).')

function csv(...values) {
  console.log(values.map(v => '"' + String(v).replaceAll('"', '""') + '"').join(','))
}

function test(dir, docs) {
  const assets = path.resolve(dir, docs ? 'site-assets' : 'assets')
  const data = JSON.parse(fs.readFileSync(path.join(docs ? dir : assets, 'search-index.json'), 'utf8'))
  const lunr = require(path.join(assets, 'lunr.min.js'))
  const source = fs.readFileSync(path.join(assets, 'search.js'), 'utf8')
  // Nur für die Messung die interne Funktion zugänglich machen. DOM-Start unterdrücken.
  const env = { window: { location: { search: '' } }, URLSearchParams, document: {
    readyState: 'loading', addEventListener() {}, getElementById: () => null, querySelector: () => null,
    body: { dataset: { multilingual: 'true' } }, documentElement: { lang: 'de' } } }
  const core = path.join(assets, 'search-core.js')
  const current = fs.existsSync(core)
  if (current) vm.runInNewContext(fs.readFileSync(core, 'utf8'), env)
  const entry = current ? 'createSearch' : 'lunrSearch'
  vm.runInNewContext(source.replace(/\}\)\(\);\s*$/, 'window.run = ' + entry + '; })();'), env)
  if (!env.window.run) throw Error('Aufbau von search.js hat sich geändert.')
  // Für den alten Stand den identischen Index je Korpus nur einmal bauen.
  let index
  env.window.lunr = Object.assign(init => index ??= lunr(init), lunr)
  const search = current ? env.window.run(data) : q => env.window.run(q, data, 'multilingual_safe')
  const ref = row => docs ? row.route : row.url
  const counts = new Map()
  for (const row of data) {
    const t = row.title.trim()
    counts.set(t, (counts.get(t) || 0) + 1)
  }
  for (const row of data) {
    const t = row.title.trim()
    if (counts.get(t) !== 1) continue
    const hits = search(t)
    const rank = results => results.findIndex(item => item === ref(row)) + 1 || ''
    // Zwei isolierte Diagnosevarianten am selben Index, keine Produktionslogik.
    const noDash = search(t.replace(/\s+-\s+/g, ' '))
    const plain = index.query(q => {
      for (const token of lunr.tokenizer(t)) {
        const word = lunr.trimmer(token).toString()
        if (word) q.term(word, { usePipeline: false })
      }
    })
    csv(docs ? 'Biblios' : 'Blog DE', t, ref(row), hits.length, rank(hits.map(ref)),
        hits[0]?.title || '', rank(noDash.map(ref)), rank(plain.map(hit => hit.ref)))
  }
}

csv('Modul','Titel und Eingabe','Ziel','Trefferzahl','Rang aktuell','Erster Treffer',
    'Rang ohne freistehenden Bindestrich','Rang mit einzelnen Suchbegriffen')
test(docsDir, true)
test(blogDir, false)
