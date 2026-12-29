// Shared by the static Blog and Biblios sites and the access-filtered Biblios portal.
window.ThothSearch = (() => {
  // A search box accepts text, not Lunr operators. Use the same words on both sides.
  function words(text, preserveCase = false) {
    const normalized = String(text ?? "").normalize("NFC");
    return (preserveCase ? normalized : normalized.toLowerCase())
      .match(/[\p{L}\p{N}_][\p{L}\p{M}\p{N}_]*(?:\.[\p{L}\p{N}_]+)*(?:\+\+|#)?/gu) || [];
  }

  function containsPhrase(text, phrase) {
    return (" " + text + " ").includes(" " + phrase + " ");
  }

  function create(documents, { ref, fields, english, groupKey }) {
    const rows = new Map();
    for (const doc of documents) {
      if (doc[ref] && !rows.has(doc[ref])) rows.set(doc[ref], doc);
    }
    const lunr = window.lunr;
    const index = lunr && lunr(function () {
      this.ref(ref);
      for (const [name, boost] of Object.entries(fields)) this.field(name, { boost });
      this.tokenizer = text => words(text).map(word => new lunr.Token(word));
      this.pipeline.remove(lunr.trimmer);
      if (!english) {
        this.pipeline.remove(lunr.stopWordFilter);
        this.pipeline.remove(lunr.stemmer);
        this.searchPipeline.remove(lunr.stemmer);
      }
      for (const doc of rows.values()) this.add(doc);
    });

    function addTitlePrefixes(results, term) {
      const hits = index.query(q => q.term(term, {
        fields: ["title"], wildcard: lunr.Query.wildcard.TRAILING, usePipeline: false
      }));
      const prefixes = hits.map(hit => rows.get(hit.ref));
      if (!results.length) return prefixes;
      const existing = new Set(results);
      if (prefixes.every(doc => existing.has(doc))) return results;

      // Keep the first result and the leading block through the last exact title/code hit.
      const last = results.findLastIndex(doc =>
        words(doc.title).includes(term) || words(doc.inlineCode).includes(term));
      const at = Math.max(1, last + 1);
      const single = [];
      const other = [];
      for (const doc of prefixes) {
        const title = doc.title.replace(/^\d+(?:\.\d+)*\.?\s+/, "");
        (words(title).length === 1 ? single : other).push(doc);
      }
      // The same row can match both body and title. Keep its earliest position.
      return [...new Set([...results.slice(0, at), ...single, ...other, ...results.slice(at)])];
    }

    // A lowercase word can also denote a keyword. Count visible results, not editions.
    function promoteKeyword(results, keyword) {
      const seen = new Set();
      let third, candidate;
      for (const [index, doc] of results.entries()) {
        const key = groupKey ? groupKey(doc) : doc;
        if (seen.has(key)) continue;
        seen.add(key);
        if (seen.size === 3) third = index;
        if (candidate === undefined && seen.size > 10) return;
        if (!words(doc.inlineCode, true).includes(keyword)) continue;
        if (seen.size <= 3) return;
        if (candidate !== undefined) {
          // A second independent example confirms the technical spelling.
          const [match] = results.splice(candidate, 1);
          results.splice(third, 0, match);
          return;
        }
        candidate = index;
      }
    }

    // Called only without a phrase match, so both lists are in Lunr score order.
    function bestPartial(ranked, complete, terms) {
      const best = ranked.find(hit => hit.count === terms.length - 1);
      if (!best || best.score <= complete[0].score) return [];
      const title = words(best.doc.title);
      const required = complete.length === 1 ? 1 : 2;
      if (terms.filter(term => title.includes(term)).length < required) return [];

      // Include only visible editions of the same chapter in this one result.
      if (!groupKey) return [best.doc];
      const key = groupKey(best.doc);
      return ranked.filter(hit => hit.count === best.count && hit.doc.title === best.doc.title &&
        groupKey(hit.doc) === key).map(hit => hit.doc);
    }

    return query => {
      const tokens = words(query);
      if (!tokens.length) return [];
      const phrase = tokens.join(" ");
      if (!index) {
        return [...rows.values()].filter(doc =>
          Object.keys(fields).some(key => containsPhrase(words(doc[key]).join(" "), phrase)));
      }
      const terms = [...new Set(tokens)];
      const hits = index.query(q => q.term(terms));
      // Capitalisation affects the order, never the set of matches.
      const original = words(query, true).join(" ");
      const matchesCase = text => containsPhrase(words(text, true).join(" "), original);
      const ranked = hits.map(hit => {
        const doc = rows.get(hit.ref);
        const title = words(doc.title).join(" ");
        let match = 0;
        if (title === phrase) match = 3;
        else if (original !== phrase && (matchesCase(doc.title) || matchesCase(doc.inlineCode))) match = 2;
        else if (containsPhrase(title, phrase)) match = 1;
        return { doc, match, score: hit.score, count: Object.keys(hit.matchData.metadata).length };
      });
      // Preserve Lunr's relevance order within a tier. Keep partial matches if no
      // document contains every term (for example a longer natural-language question).
      const complete = ranked.filter(hit => hit.count === terms.length);
      let results = (complete.length ? complete : ranked)
        .sort((a, b) => b.match - a.match || b.count - a.count)
        .map(hit => hit.doc);
      if (terms.length > 1 && complete.length && !complete[0].match) {
        results.splice(1, 0, ...bestPartial(ranked, complete, terms));
      }
      if (/^\p{L}{5,}$/u.test(phrase)) results = addTitlePrefixes(results, phrase);
      if (/^\p{Ll}+$/u.test(query.trim().normalize("NFC"))) {
        promoteKeyword(results, phrase.toUpperCase());
      }
      return results;
    };
  }

  // Personalised results must be re-authorised on every navigation, including
  // a return from the browser's back/forward cache after logout.
  function bindForm(container, update, isStatic) {
    if (!isStatic) {
      window.addEventListener("pagehide", () => container.replaceChildren());
      window.addEventListener("pageshow", event => {
        if (event.persisted) location.reload();
      });
      return;
    }
    const form = document.getElementById("search-input")?.form;
    if (!form || location.protocol === "file:") return;
    form.addEventListener("submit", event => {
      event.preventDefault();
      const url = new URL(form.action);
      url.search = new URLSearchParams(new FormData(form));
      history.pushState(null, "", url);
      update();
      window.scrollTo(0, 0);
    });
    window.addEventListener("popstate", update);
  }

  return { create, bindForm };
})();
