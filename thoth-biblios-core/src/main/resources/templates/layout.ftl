<#macro layout siteTitle siteLogo="" pageTitle="" basePath="." siteRootHref="./" searchPageHref="./search/" searchIndexUrl="./search-index.json" searchIndexScriptHref="" searchPage=false locale="en" docSwitcher=[] versionSwitcher=[] currentComponentId="" currentVersionStr="" currentVersion={} currentPagePath="" navigation={} breadcrumbs=[] prevPage={} nextPage={} searchQuery="" searchLanguageMode="multilingual_safe" syntaxHighlightingEnabled=true prismCustomComponentUrls=[] componentModules=[] singlePageMode=false chapterBreadcrumbEnabled=false initialChapterId="">
<!DOCTYPE html>
<html lang="${locale}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><#if pageTitle?has_content>${pageTitle} - </#if>${siteTitle}</title>
    <link rel="stylesheet" href="${basePath}/site-assets/jetbrainsmono.css">
    <link rel="stylesheet" href="${basePath}/site-assets/merriweather.css">
    <link rel="stylesheet" href="${basePath}/site-assets/source-sans-3.css">
    <link rel="stylesheet" href="${basePath}/site-assets/notoserif.css">
    <link rel="stylesheet" href="${basePath}/site-assets/open-sans.css">
    <link rel="stylesheet" href="${basePath}/site-assets/literata.css">
    <link rel="stylesheet" href="${basePath}/site-assets/atkinson-hyperlegible-next.css">
    <link rel="stylesheet" href="${basePath}/site-assets/ibm-plex-sans.css">
    <link rel="stylesheet" href="${basePath}/site-assets/styles.css">
    <#if syntaxHighlightingEnabled>
    <link rel="stylesheet" href="${basePath}/site-assets/prism/prism.css">
    <link rel="stylesheet" href="${basePath}/site-assets/prism-overrides.css">
    <link rel="stylesheet" href="${basePath}/site-assets/prism/plugins/line-highlight/prism-line-highlight.min.css">
    <link rel="stylesheet" href="${basePath}/site-assets/prism/plugins/line-numbers/prism-line-numbers.min.css">
    <link rel="stylesheet" href="${basePath}/site-assets/prism/plugins/toolbar/prism-toolbar.min.css">
    </#if>
    <#if searchPage>
    <script src="${basePath}/site-assets/lunr.min.js" defer></script>
    <script src="${basePath}/site-assets/search-core.js" defer></script>
        <#if searchIndexScriptHref?has_content>
    <script src="${searchIndexScriptHref}" defer></script>
        </#if>
    </#if>
    <script src="${basePath}/site-assets/navigation.js" defer></script>
    <script src="${basePath}/site-assets/search.js" defer></script>
    <#list componentModules as module>
    <script type="module" src="${module}"></script>
    </#list>
    <#if syntaxHighlightingEnabled>
    <script src="${basePath}/site-assets/prism/prism.js" defer></script>
    <script src="${basePath}/site-assets/prism-conum-bridge.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-markup.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-clike.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-groovy.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-gradle.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-javascript.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-css.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-ini.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-interlis.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-ilimap.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-java.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-typescript.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-json.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-bash.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-sql.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-python.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-yaml.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-kotlin.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-go.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-c.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/components/prism-cpp.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/plugins/line-highlight/prism-line-highlight.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/plugins/line-numbers/prism-line-numbers.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/plugins/toolbar/prism-toolbar.min.js" defer></script>
    <script src="${basePath}/site-assets/prism/plugins/copy-to-clipboard/prism-copy-to-clipboard.min.js" defer></script>
    <#if prismCustomComponentUrls?has_content>
        <#list prismCustomComponentUrls as customComponentUrl>
    <script src="${customComponentUrl}" defer></script>
        </#list>
    </#if>
    </#if>
</head>
<body data-search-language-mode="${searchLanguageMode}" data-single-page-mode="${singlePageMode?string('true', 'false')}" data-initial-chapter-id="${initialChapterId}" data-current-component-id="${(currentComponentId)!""}" data-current-version="${(currentVersionStr)!""}" data-site-root-href="${siteRootHref}" data-search-index-url="${searchIndexUrl}">
    <header class="site-header">
        <div class="header-content">
            <#local german = locale?trim?lower_case?replace("_", "-")?keep_before("-") == "de">
            <div class="header-main">
                <a href="${siteRootHref}" class="site-title">
                    <#if siteLogo?has_content>
                        <img src="${siteLogo}" alt="" class="brand-logo" width="30" height="30">
                    </#if>
                    <span class="site-title-text">${siteTitle}</span>
                </a>
                <#if docSwitcher?has_content || versionSwitcher?has_content>
                <nav class="doc-switcher" aria-label="${german?then('Dokumentation und Version', 'Documentation and version')}">
                    <#if docSwitcher?has_content>
                        <select id="doc-switch" aria-label="${german?then('Dokumentation', 'Documentation')}" onchange="window.location.href=this.value">
                            <option value="" disabled <#if !currentComponentId?has_content>selected</#if>>${german?then("Dokumentation wählen", "Select documentation")}</option>
                            <#local selectedDocSeen = false>
                            <#list docSwitcher as entry>
                                <#if entry.documents??>
                                    <optgroup label="${entry.title?html}">
                                    <#local documents = entry.documents>
                                <#else>
                                    <#local documents = [entry]>
                                </#if>
                                <#list documents as doc>
                                    <#local selectDoc = !selectedDocSeen && currentComponentId?has_content && currentComponentId == doc.id>
                                    <option value="${basePath}/${doc.id}/${doc.defaultVersion}/"<#if selectDoc> selected</#if>>${doc.displayName?html}</option>
                                    <#if selectDoc><#local selectedDocSeen = true></#if>
                                </#list>
                                <#if entry.documents??></optgroup></#if>
                            </#list>
                        </select>
                    </#if>
                    <#if versionSwitcher?has_content>
                        <select id="version-switch" aria-label="Version" onchange="window.location.href=this.value">
                            <option disabled>Version</option>
                            <#list versionSwitcher as ver>
                                <option value="${basePath}${ver.route}"
                                    <#if currentVersionStr == ver.version>selected</#if>>
                                    ${ver.displayVersion}
                                </option>
                            </#list>
                        </select>
                    </#if>
                </nav>
                </#if>
                <#if (showLogin!false)>
                <a class="login-link" href="${(loginUrl!'/login')?html}">${german?then("Anmelden", "Sign in")}</a>
                </#if>
                <#if (showLogout!false)>
                <form class="logout-form" action="${logoutUrl!'/logout'}" method="post">
                    <input type="hidden" name="${csrfParameterName!'_csrf'}" value="${csrfToken!''}">
                    <button type="submit" class="logout-button">${german?then("Abmelden", "Sign out")}</button>
                </form>
                </#if>
            </div>
            <#local hasActiveSearchContext = currentComponentId?has_content && currentVersionStr?has_content>
            <form class="search-form" action="${searchPageHref}" method="get" role="search">
                <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                    <circle cx="10.5" cy="10.5" r="7.5"/>
                    <path d="M16 16l5 5"/>
                </svg>
                <input id="search-input" type="search" name="q" value="${searchQuery}"
                       aria-label="${german?then('Dokumentation durchsuchen', 'Search documentation')}"
                       placeholder="${german?then('Suchen …', 'Search …')}">
                <select id="search-scope-input" name="scope" aria-label="${german?then('Suchbereich', 'Search scope')}">
                    <option value="global">${german?then("Alle Dokumente", "All documents")}</option>
                    <option value="active"<#if !hasActiveSearchContext> disabled</#if>>${german?then("Diese Ausgabe", "This edition")}</option>
                </select>
                <input id="search-component-input" type="hidden" name="component" value="${currentComponentId}">
                <input id="search-version-input" type="hidden" name="version" value="${currentVersionStr}">
            </form>
        </div>
    </header>

    <div class="layout">
        <#if navigation?has_content && navigation.items?has_content>
        <aside class="sidebar">
            <nav class="sidebar-nav">
                <#include "sidebar-nav.ftl">
            </nav>
        </aside>
        </#if>

        <main class="content">
            <#if breadcrumbs?has_content && breadcrumbs?size gt 1>
            <nav class="breadcrumbs" data-chapter-breadcrumb="${chapterBreadcrumbEnabled?string('enabled', 'disabled')}">
                <#if chapterBreadcrumbEnabled>
                    <#assign rootCrumb = breadcrumbs[0]>
                    <#if rootCrumb.route?has_content>
                        <a href="${basePath}${rootCrumb.route}" id="chapter-breadcrumb-root">${(rootCrumb.plainTitle)!rootCrumb.title?html}</a>
                    <#else>
                        <span class="current" id="chapter-breadcrumb-root">${(rootCrumb.plainTitle)!rootCrumb.title?html}</span>
                    </#if>
                    <span class="separator">/</span>
                    <span id="chapter-breadcrumb-trail">
                        <span class="current" id="chapter-breadcrumb-current">${(breadcrumbs[breadcrumbs?size - 1].plainTitle)!breadcrumbs[breadcrumbs?size - 1].title?html}</span>
                    </span>
                <#else>
                    <#list breadcrumbs as crumb>
                        <#if crumb_index gt 0><span class="separator">/</span></#if>
                        <#if crumb.route?has_content>
                            <a href="${basePath}${crumb.route}">${(crumb.plainTitle)!crumb.title?html}</a>
                        <#else>
                            <span class="current">${(crumb.plainTitle)!crumb.title?html}</span>
                        </#if>
                    </#list>
                </#if>
            </nav>
            </#if>

            <#nested>

            <#if !singlePageMode && (prevPage?has_content || nextPage?has_content)>
            <nav class="prev-next">
                <#if prevPage?has_content>
                    <a href="${basePath}${prevPage.route}" class="prev">${prevPage.title}</a>
                </#if>
                <#if nextPage?has_content>
                    <a href="${basePath}${nextPage.route}" class="next">${nextPage.title}</a>
                </#if>
            </nav>
            </#if>
        </main>
    </div>

    <footer class="site-footer">
        <p>Generated by <a href="https://github.com/stefan/thoth">Thoth Biblios</a></p>
    </footer>
</body>
</html>
</#macro>
