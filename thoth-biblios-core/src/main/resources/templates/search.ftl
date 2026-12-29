<#-- search.ftl - Dedicated search page -->
<#import "layout.ftl" as layout>
<#assign german = (locale!"en")?trim?lower_case?replace("_", "-")?keep_before("-") == "de">
<#assign title = german?then("Suche", "Search")>
<@layout.layout searchPage=true siteTitle=siteTitle siteLogo=(siteLogo)!"" pageTitle=title basePath=(basePath)!"." siteRootHref=(siteRootHref)!"./" searchPageHref=(searchPageHref)!"./search/" searchIndexUrl=(searchIndexUrl)!"./search-index.json" searchIndexScriptHref=(searchIndexScriptHref)!"" locale=(locale)!"en"
    docSwitcher=(docSwitcher)![] currentComponentId=""
    searchLanguageMode=(searchLanguageMode)!"multilingual_safe"
    syntaxHighlightingEnabled=(syntaxHighlightingEnabled)!true
    prismCustomComponentUrls=(prismCustomComponentUrls)![]>
    <section class="search-page">
        <h1>${title}</h1>
        <p id="search-query" class="search-status">${german?then("Suchbegriff eingeben.", "Enter a search term.")}</p>
        <div id="search-results" class="search-results" aria-live="polite"
             data-static-index="${((searchIndexScriptHref)!"")?has_content?c}"></div>
    </section>
</@layout.layout>
