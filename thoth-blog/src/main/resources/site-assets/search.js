(() => {
  const messages = document.body.dataset;
  function text(key, query = "") {
    return (messages[key] || "").replace("{query}", () => query);
  }

  function initLanguageSwitcher() {
    const select = document.getElementById("language-switch");
    if (!select) return;
    select.addEventListener("change", () => {
      const target = new URL(select.value, window.location.href);
      const query = new URLSearchParams(window.location.search).get("q");
      if (target.pathname.endsWith("/search.html") && query) target.searchParams.set("q", query);
      window.location.href = target.href;
    });
  }

  function ensureSearchInputSync(query) {
    const input = document.getElementById("search-input");
    if (input) {
      input.value = query;
    }
  }

  function parseQuery() {
    const params = new URLSearchParams(window.location.search);
    return (params.get("q") || "").trim();
  }

  function createResultElement(post) {
    const item = document.createElement("li");

    const title = document.createElement("a");
    title.className = "post-title";
    title.href = post.url;
    title.textContent = post.title;
    if (post.language) title.lang = post.language;

    const date = document.createElement("div");
    date.className = "post-date";
    date.textContent = post.date;

    item.appendChild(title);
    item.appendChild(date);
    if (post.language && post.language !== document.documentElement.lang) {
      const notice = document.createElement("span");
      notice.className = "language-notice";
      notice.textContent = `${text("onlyAvailable")} ${post.languageName || post.language}`;
      item.appendChild(notice);
    }
    return item;
  }

  function renderMessage(container, message) {
    container.innerHTML = "";
    const p = document.createElement("p");
    p.className = "teaser";
    p.textContent = message;
    container.appendChild(p);
  }

  function renderResults(container, query, results) {
    container.innerHTML = "";

    if (results.length === 0) {
      renderMessage(container, text("noResults", query));
      return;
    }

    const list = document.createElement("ul");
    for (const post of results) {
      list.appendChild(createResultElement(post));
    }
    container.appendChild(list);
  }

  function createSearch(documents) {
    return window.ThothSearch.create(documents, {
      ref: "url",
      fields: { title: 4, tags: 2, teaser: 1, body: 1, inlineCode: 1 },
      english: messages.multilingual !== "true" && /^en(-|$)/i.test(document.documentElement.lang)
    });
  }

  async function initSearchPage(container) {
    const label = document.getElementById("search-query");
    const showQuery = query => {
      ensureSearchInputSync(query);
      label.textContent = query ? text("resultsFor", query) : text("enterQuery");
    };
    const query = parseQuery();
    showQuery(query);
    if (!query) {
      renderMessage(container, text("enterSearchTerm"));
      return;
    }

    let documents;
    let isStatic;
    try {
      const response = await fetch(messages.searchIndexUrl || "/assets/search-index.json");
      // A blog behind a login proxy can mark its index as private.
      isStatic = !/private|no-store/i.test(response.headers.get("cache-control") || "");
      if (!response.ok) throw new Error("Search index unavailable");
      documents = await response.json();
      if (!Array.isArray(documents)) throw new Error("Invalid search index");
    } catch {
      renderMessage(container, text("searchFailed"));
      return;
    }

    let search;
    function update() {
      const query = parseQuery();
      showQuery(query);
      try {
        search ??= createSearch(documents);
        if (query) renderResults(container, query, search(query));
        else renderMessage(container, text("enterSearchTerm"));
      } catch (error) {
        console.error(error);
        renderMessage(container, text("searchError"));
      }
    }
    window.ThothSearch.bindForm(container, update, isStatic);
    update();
  }

  initLanguageSwitcher();
  const container = document.getElementById("search-results");
  if (container) initSearchPage(container);
})();
