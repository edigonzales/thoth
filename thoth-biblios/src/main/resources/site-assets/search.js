(() => {
  const german = /^de([-_]|$)/i.test(document.documentElement.lang);
  const SEARCH_SCOPE_GLOBAL = "global";
  const SEARCH_SCOPE_ACTIVE = "active";
  const HIGHLIGHT_EXCLUDED_TAGS = new Set([
    "SCRIPT",
    "STYLE",
    "PRE",
    "CODE",
    "NOSCRIPT",
    "TEXTAREA",
    "INPUT",
    "SELECT",
    "OPTION",
    "BUTTON",
    "MARK"
  ]);

  function readSiteRootHref() {
    const fromBody = document.body && document.body.dataset
      ? document.body.dataset.siteRootHref
      : "";
    const normalized = (fromBody || "").trim();
    return normalized || "./";
  }

  function normalizeSearchScope(rawScope) {
    return rawScope === SEARCH_SCOPE_ACTIVE ? SEARCH_SCOPE_ACTIVE : SEARCH_SCOPE_GLOBAL;
  }

  function readCurrentDocContext() {
    if (!document.body || !document.body.dataset) {
      return { component: "", version: "" };
    }
    return {
      component: (document.body.dataset.currentComponentId || "").trim(),
      version: (document.body.dataset.currentVersion || "").trim()
    };
  }

  function parseSearchState() {
    const params = new URLSearchParams(window.location.search);
    const query = (params.get("q") || "").trim();
    const scope = normalizeSearchScope((params.get("scope") || "").trim());
    const component = (params.get("component") || "").trim();
    const version = (params.get("version") || "").trim();

    if (scope === SEARCH_SCOPE_ACTIVE && (!component || !version)) {
      return {
        query,
        scope: SEARCH_SCOPE_GLOBAL,
        component: "",
        version: ""
      };
    }

    return { query, scope, component, version };
  }

  function resolveScopeContext(searchState, currentContext) {
    if (currentContext.component && currentContext.version) {
      return currentContext;
    }
    if (searchState.component && searchState.version) {
      return {
        component: searchState.component,
        version: searchState.version
      };
    }
    return { component: "", version: "" };
  }

  function syncSearchFormState(searchState) {
    const queryInput = document.getElementById("search-input");
    if (queryInput) {
      queryInput.value = searchState.query;
    }

    const scopeInput = document.getElementById("search-scope-input");
    const componentInput = document.getElementById("search-component-input");
    const versionInput = document.getElementById("search-version-input");
    const activeOption = scopeInput?.querySelector('option[value="active"]');
    if (!activeOption || !componentInput || !versionInput) {
      return;
    }

    const context = resolveScopeContext(searchState, readCurrentDocContext());
    const hasContext = !!(context.component && context.version);
    activeOption.disabled = !hasContext;
    const matchesContext = hasContext &&
      searchState.component === context.component && searchState.version === context.version;
    scopeInput.value = matchesContext ? searchState.scope : SEARCH_SCOPE_GLOBAL;

    // Keep the edition available when switching back from a global search.
    componentInput.value = context.component;
    versionInput.value = context.version;
  }

  function renderMessage(container, message) {
    container.innerHTML = "";
    const p = document.createElement("p");
    p.className = "search-empty";
    p.textContent = message;
    container.appendChild(p);
  }

  function tokenizeQuery(query) {
    const seen = new Set();
    const tokens = [];
    for (const rawToken of (query || "").split(/\s+/)) {
      const token = rawToken.trim();
      if (!/[\p{L}\p{N}]/u.test(token)) {
        continue;
      }
      const normalized = token.toLowerCase();
      if (seen.has(normalized)) {
        continue;
      }
      seen.add(normalized);
      tokens.push(token);
    }
    return tokens.sort((a, b) => b.length - a.length);
  }

  function escapeRegExp(value) {
    return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  function buildTokenRegex(tokens) {
    if (!tokens || tokens.length === 0) {
      return null;
    }
    const escaped = tokens.map((token) => escapeRegExp(token)).filter(Boolean);
    if (escaped.length === 0) {
      return null;
    }
    return new RegExp("(" + escaped.join("|") + ")", "gi");
  }

  function appendHighlightedText(container, text, regex, className) {
    if (!text) {
      return;
    }
    regex.lastIndex = 0;
    let lastIndex = 0;
    let match;
    while ((match = regex.exec(text)) !== null) {
      const start = match.index;
      const end = start + match[0].length;

      if (start > lastIndex) {
        container.appendChild(document.createTextNode(text.slice(lastIndex, start)));
      }

      const mark = document.createElement("mark");
      mark.className = className;
      mark.textContent = text.slice(start, end);
      container.appendChild(mark);

      lastIndex = end;
      if (regex.lastIndex === start) {
        regex.lastIndex += 1;
      }
    }

    if (lastIndex < text.length) {
      container.appendChild(document.createTextNode(text.slice(lastIndex)));
    }
  }

  function buildResultHref(route, searchState) {
    const safeRoute = route || "";
    if (!safeRoute) {
      return "#";
    }

    const hashIndex = safeRoute.indexOf("#");
    const baseRoute = hashIndex >= 0 ? safeRoute.slice(0, hashIndex) : safeRoute;
    const hashPart = hashIndex >= 0 ? safeRoute.slice(hashIndex) : "";
    const resolvedBaseRoute = resolveRouteHref(baseRoute);

    const params = [];
    if (searchState.query) {
      params.push("q=" + encodeURIComponent(searchState.query));
    }
    const scope = normalizeSearchScope((searchState.scope || "").trim());
    params.push("scope=" + encodeURIComponent(scope));
    if (scope === SEARCH_SCOPE_ACTIVE && searchState.component && searchState.version) {
      params.push("component=" + encodeURIComponent(searchState.component));
      params.push("version=" + encodeURIComponent(searchState.version));
    }

    const joiner = resolvedBaseRoute.includes("?") ? "&" : "?";
    return resolvedBaseRoute + joiner + params.join("&") + hashPart;
  }

  function resolveRouteHref(route) {
    const safeRoute = (route || "").trim();
    if (!safeRoute || safeRoute === "#") {
      return safeRoute || "#";
    }
    if (!safeRoute.startsWith("/")) {
      return safeRoute;
    }
    const siteRootHref = readSiteRootHref();
    if (safeRoute === "/") {
      return siteRootHref;
    }
    return siteRootHref + safeRoute.replace(/^\/+/, "");
  }

  function findFirstTokenIndex(content, tokens) {
    const normalized = content.toLowerCase();
    let index = -1;
    for (const token of tokens) {
      const next = normalized.indexOf(token.toLowerCase());
      if (next < 0) {
        continue;
      }
      if (index < 0 || next < index) {
        index = next;
      }
    }
    return index;
  }

  function createSnippet(doc, tokens) {
    const content = (doc.content || "").replace(/\s+/g, " ").trim();
    if (!content) {
      return "";
    }

    const hitAt = findFirstTokenIndex(content, tokens);
    if (hitAt < 0) {
      return content.length > 220 ? content.slice(0, 220) + "..." : content;
    }

    const longestTokenLength = tokens.length > 0 ? tokens[0].length : 0;
    const start = Math.max(0, hitAt - 80);
    const end = Math.min(content.length, hitAt + longestTokenLength + 120);
    let snippet = content.slice(start, end);
    if (start > 0) {
      snippet = "..." + snippet;
    }
    if (end < content.length) {
      snippet += "...";
    }
    return snippet;
  }

  function describeResultContext(doc) {
    const sectionPath = (doc.sectionPath || "").trim();
    const pageTitle = (doc.pageTitle || "").trim();
    if (sectionPath) {
      return sectionPath;
    }
    return pageTitle || "Page";
  }

  // Group only ranked, authorised hits. Map insertion order keeps the best hit first.
  function chapterKey(doc) {
    // Branch names can contain slashes, e.g. release/5.5.1.
    const prefix = "/" + doc.component + "/" + doc.version + "/";
    if (doc.kind !== "chapter" || !doc.route.startsWith(prefix) || !doc.route.includes("#")) {
      return doc.route;
    }
    return JSON.stringify([doc.component, doc.route.slice(prefix.length), doc.title,
      doc.pageTitle, doc.sectionPath, doc.content, doc.inlineCode]);
  }

  function groupChapters(results) {
    const groups = new Map();
    for (const doc of results) {
      const key = chapterKey(doc);
      if (!groups.has(key)) groups.set(key, []);
      groups.get(key).push(doc);
    }
    return groups.values();
  }

  function createResultElement(editions, searchState, queryTokens, queryRegex) {
    const doc = editions[0];
    const article = document.createElement("article");
    article.className = "search-result";

    const heading = document.createElement("h2");
    heading.className = "search-result-title";

    const link = document.createElement("a");
    link.href = buildResultHref(doc.route, searchState);
    link.textContent = doc.title || doc.route || "Untitled";
    heading.appendChild(link);

    const meta = document.createElement("p");
    meta.className = "search-result-meta";
    const component = doc.component || "unknown";
    meta.textContent = component + " · ";
    if (editions.length === 1) {
      meta.append(doc.displayVersion || doc.version || "unknown");
    } else {
      for (const edition of editions) {
        const version = document.createElement("a");
        version.className = "version-tag";
        version.href = buildResultHref(edition.route, searchState);
        version.textContent = edition.displayVersion || edition.version;
        version.setAttribute("aria-label", doc.title + " · " + version.textContent);
        meta.appendChild(version);
      }
    }
    meta.append(" · " + describeResultContext(doc));

    const snippet = createSnippet(doc, queryTokens);
    const teaser = document.createElement("p");
    teaser.className = "search-result-snippet";
    if (snippet && queryRegex) {
      appendHighlightedText(teaser, snippet, queryRegex, "search-highlight");
    } else {
      teaser.textContent = snippet;
    }

    article.appendChild(heading);
    article.appendChild(meta);
    if (snippet) {
      article.appendChild(teaser);
    }

    return article;
  }

  function renderResults(container, searchState, results) {
    container.innerHTML = "";
    const query = searchState.query;

    if (results.length === 0) {
      renderMessage(container, german ? `Keine Ergebnisse für „${query}“.` : `No results for "${query}".`);
      return;
    }

    const queryTokens = tokenizeQuery(query);
    const queryRegex = buildTokenRegex(queryTokens);

    const list = document.createElement("div");
    list.className = "search-results-list";
    const groups = searchState.scope === SEARCH_SCOPE_ACTIVE ? results.map(doc => [doc]) : groupChapters(results);
    for (const editions of groups) {
      list.appendChild(createResultElement(editions, searchState, queryTokens, queryRegex));
    }
    container.appendChild(list);
  }

  function filterDocumentsByScope(documents, searchState) {
    if (searchState.scope !== SEARCH_SCOPE_ACTIVE) {
      return documents;
    }
    if (!searchState.component || !searchState.version) {
      return documents;
    }
    return documents.filter((doc) => {
      const component = (doc.component || "").trim();
      const version = (doc.version || "").trim();
      return component === searchState.component && version === searchState.version;
    });
  }

  function createSearch(documents) {
    return window.ThothSearch.create(documents, {
      ref: "route",
      groupKey: chapterKey,
      fields: { title: 8, sectionPath: 6, pageTitle: 4, component: 2, displayVersion: 2, content: 1, inlineCode: 1 },
      english: document.body.dataset.searchLanguageMode === "english_default"
    });
  }

  async function initSearchPage(container) {
    const isStatic = container.dataset.staticIndex === "true";
    const label = document.getElementById("search-query");
    if (!parseSearchState().query) return;

    let documents;
    try {
      documents = isStatic && window.__BIBLIOS_SEARCH_INDEX__;
      if (!documents) {
        const response = await fetch(document.body.dataset.searchIndexUrl,
          isStatic ? {} : { cache: "no-store", credentials: "same-origin" });
        if (!response.ok) throw new Error("Search index unavailable");
        documents = await response.json();
      }
      if (!Array.isArray(documents)) throw new Error("Invalid search index");
    } catch {
      renderMessage(container, german ? "Suchindex konnte nicht geladen werden." : "Search index could not be loaded.");
      return;
    }

    let search;
    let previousScope;
    function update() {
      const state = parseSearchState();
      syncSearchFormState(state);
      const active = state.scope === SEARCH_SCOPE_ACTIVE;
      const edition = active ? (german ? " (diese Ausgabe)" : " (this edition)") : "";
      if (!state.query) {
        label.textContent = german ? "Suchbegriff eingeben." : "Enter a search term.";
        container.replaceChildren();
        return;
      }
      label.textContent = (german ? `Ergebnisse für „${state.query}“` : `Results for "${state.query}"`) + edition;
      try {
        const key = active ? JSON.stringify([state.component, state.version]) : SEARCH_SCOPE_GLOBAL;
        if (previousScope !== key) {
          search = createSearch(filterDocumentsByScope(documents, state));
          previousScope = key;
        }
        renderResults(container, state, search(state.query));
      } catch (error) {
        console.error(error);
        renderMessage(container, german ? "Suche konnte nicht ausgeführt werden." : "Search could not be performed.");
      }
    }

    window.ThothSearch.bindForm(container, update, isStatic);
    update();
  }

  function shouldSkipHighlightNode(textNode) {
    if (!textNode || !textNode.parentElement) {
      return true;
    }

    let current = textNode.parentElement;
    while (current) {
      if (HIGHLIGHT_EXCLUDED_TAGS.has(current.tagName)) {
        return true;
      }
      if (current.tagName === "A" && current.classList.contains("anchor")) {
        return true;
      }
      current = current.parentElement;
    }

    return false;
  }

  function initDocumentHighlights(query) {
    const root = document.querySelector(".doc-content");
    if (!root || !query) {
      return;
    }

    const tokens = tokenizeQuery(query);
    const regex = buildTokenRegex(tokens);
    if (!regex) {
      return;
    }

    const walker = document.createTreeWalker(
      root,
      NodeFilter.SHOW_TEXT,
      {
        acceptNode(node) {
          if (!node || !node.nodeValue || !node.nodeValue.trim()) {
            return NodeFilter.FILTER_REJECT;
          }
          if (shouldSkipHighlightNode(node)) {
            return NodeFilter.FILTER_REJECT;
          }
          return NodeFilter.FILTER_ACCEPT;
        }
      }
    );

    const textNodes = [];
    let next;
    while ((next = walker.nextNode())) {
      textNodes.push(next);
    }

    for (const textNode of textNodes) {
      const text = textNode.nodeValue;
      regex.lastIndex = 0;
      if (!regex.test(text)) {
        continue;
      }

      const fragment = document.createDocumentFragment();
      appendHighlightedText(fragment, text, regex, "search-highlight");
      textNode.parentNode.replaceChild(fragment, textNode);
    }
  }

  const state = parseSearchState();
  syncSearchFormState(state);
  const container = document.getElementById("search-results");
  if (container) initSearchPage(container);
  initDocumentHighlights(state.query);
})();
