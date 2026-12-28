package guru.interlis.thoth.biblios;

import guru.interlis.thoth.biblios.catalog.CatalogBuilder;
import guru.interlis.thoth.biblios.catalog.SiteCatalog;
import guru.interlis.thoth.biblios.config.BibliosConfig;
import guru.interlis.thoth.biblios.fixture.BibliosConfigBuilder;
import guru.interlis.thoth.biblios.fixture.SiteAssertions;
import guru.interlis.thoth.biblios.fixture.TestRepoBuilder;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BibliosSiteGeneratorPortableHtmlTest {

    @Test
    void generatesPortableRelativeSiteChromeAndSearchArtifacts(@TempDir Path tempDir) throws Exception {
        Path repoDir = tempDir.resolve("repo");
        new TestRepoBuilder(repoDir).withBasicDocs();

        Path outputDir = tempDir.resolve("site");
        generateSite(tempDir, repoDir, outputDir);

        SiteAssertions site = new SiteAssertions(outputDir);
        site.assertFileExists("search-index.json");
        site.assertFileExists("search-index.js");
        site.assertSiteAssets();

        Document globalIndex = Jsoup.parse(Files.readString(outputDir.resolve("index.html")));
        assertEquals("./site-assets/styles.css", attr(globalIndex, "link[href$=styles.css]", "href"));
        assertEquals("./", attr(globalIndex, "a.site-title", "href"));
        assertEquals("./search/", attr(globalIndex, "form.search-form", "action"));

        Document guidePage = Jsoup.parse(Files.readString(outputDir.resolve("docs/main/guide/index.html")));
        assertEquals("../../../site-assets/styles.css", attr(guidePage, "link[href$=styles.css]", "href"));
        assertEquals("../../../search/", attr(guidePage, "form.search-form", "action"));
        assertEquals("../../../docs/main/", attr(guidePage, "#doc-switch option[value][selected]", "value"));

        Document searchPage = Jsoup.parse(Files.readString(outputDir.resolve("search/index.html")));
        assertEquals("../search-index.js", attr(searchPage, "script[src$='search-index.js']", "src"));
        assertEquals("../search-index.json", searchPage.body().attr("data-search-index-url"));

        String searchJs = Files.readString(outputDir.resolve("site-assets/search.js"));
        assertFalse(searchJs.contains("\"/search-index.json\""));

        String searchIndexJs = Files.readString(outputDir.resolve("search-index.js"));
        assertTrue(searchIndexJs.contains("window.__BIBLIOS_SEARCH_INDEX__"));
    }

    @Test
    void rewritesInternalContentLinksToPortableBibliosRoutes(@TempDir Path tempDir) throws Exception {
        Path repoDir = tempDir.resolve("repo");
        new TestRepoBuilder(repoDir).withBasicDocsAndCrossReferences();

        Path outputDir = tempDir.resolve("site");
        generateSite(tempDir, repoDir, outputDir);

        Document indexPage = Jsoup.parse(Files.readString(outputDir.resolve("docs/main/index.html")));
        Map<String, String> indexLinks = linksByText(indexPage.select(".doc-content a[href]"));
        assertEquals("guide/", indexLinks.get("Guide via xref"));
        assertEquals("guide/", indexLinks.get("Guide via html"));
        assertEquals("guide/", indexLinks.get("Guide via absolute route"));
        assertEquals("guide/#configuration", indexLinks.get("Guide section"));

        String indexHtml = Files.readString(outputDir.resolve("docs/main/index.html"));
        assertFalse(indexHtml.contains("guide.html"));
        assertFalse(indexHtml.contains("guide.adoc"));
        assertFalse(indexHtml.contains("href=\"/docs/main/guide/\""));

        Document guidePage = Jsoup.parse(Files.readString(outputDir.resolve("docs/main/guide/index.html")));
        Map<String, String> guideLinks = linksByText(guidePage.select(".doc-content a[href]"));
        assertEquals("../config/", guideLinks.get("Config sibling"));
    }

    @Test
    void rendersBookToggleMacroWithPortableAssetUrls(@TempDir Path tempDir) throws Exception {
        Path repoDir = tempDir.resolve("repo");
        new TestRepoBuilder(repoDir).withBookToggleInGuide();

        Path outputDir = tempDir.resolve("site");
        generateSite(tempDir, repoDir, outputDir);

        SiteAssertions site = new SiteAssertions(outputDir);
        site.assertFileExists("site-assets/components/toggle/register.js");
        site.assertFileExists("site-assets/components/toggle/example.txt");
        site.assertFileExists("docs/main/guide/partials/nested/simple.json");

        Document guidePage = Jsoup.parse(Files.readString(outputDir.resolve("docs/main/guide/index.html")));
        assertEquals(
            "../../../site-assets/components/toggle/register.js",
            attr(guidePage, "script[src$='register.js']", "src")
        );
        Element lab = guidePage.selectFirst("book-toggle");
        assertTrue(lab != null);
        assertEquals("partials/nested/simple.json", lab.attr("src"));
        assertFalse(lab.hasAttr("runner"));

        String indexHtml = Files.readString(outputDir.resolve("docs/main/index.html"));
        assertFalse(indexHtml.contains("site-assets/components/toggle/register.js"));
    }

    @Test
    void rendersGermanBookToggleMacroWithoutRawFallback(@TempDir Path tempDir) throws Exception {
        Path repoDir = tempDir.resolve("repo");
        new TestRepoBuilder(repoDir).withGermanBookToggleInGuide();

        Path outputDir = tempDir.resolve("site");
        Path relativeWorkRoot = Path.of("build/tmp/portable-html-" + tempDir.getFileName());
        generateSite(tempDir, repoDir, outputDir, "de", relativeWorkRoot);

        SiteAssertions site = new SiteAssertions(outputDir);
        site.assertFileExists("docs/main/guide/labs/erste-klasse.json");
        site.assertFileExists("site-assets/components/toggle/register.js");
        site.assertFileExists("site-assets/components/toggle/example.txt");

        String guideHtml = Files.readString(outputDir.resolve("docs/main/guide/index.html"));
        assertFalse(guideHtml.contains("web-component::"));

        Document guidePage = Jsoup.parse(guideHtml);
        Element lab = guidePage.selectFirst("book-toggle");
        assertTrue(lab != null);
        assertEquals("labs/erste-klasse.json", lab.attr("src"));
        assertFalse(lab.hasAttr("runner"));
        assertEquals(
            "../../../site-assets/components/toggle/register.js",
            attr(guidePage, "script[src$='register.js']", "src")
        );
    }

    @Test
    void rendersConfiguredStartPageOutsideNavigation(@TempDir Path tempDir) throws Exception {
        Path repoDir = tempDir.resolve("repo");
        new TestRepoBuilder(repoDir).withStartPageOutsideNavigation();

        Path outputDir = tempDir.resolve("site");
        generateSite(tempDir, repoDir, outputDir);

        assertTrue(Files.exists(outputDir.resolve("docs/main/index.html")));
        assertTrue(Files.exists(outputDir.resolve("docs/main/guide/index.html")));

        String guideHtml = Files.readString(outputDir.resolve("docs/main/guide/index.html"));
        assertFalse(guideHtml.contains("class=\"prev\""));
    }

    private void generateSite(Path tempDir, Path repoDir, Path outputDir) throws Exception {
        generateSite(tempDir, repoDir, outputDir, "en");
    }

    private void generateSite(Path tempDir, Path repoDir, Path outputDir, String language) throws Exception {
        generateSite(tempDir, repoDir, outputDir, language, tempDir.resolve("work"));
    }

    private void generateSite(Path tempDir, Path repoDir, Path outputDir, String language, Path workRoot) throws Exception {
        Path configFile = tempDir.resolve("biblios.yml");
        BibliosConfig config = new BibliosConfigBuilder()
            .withOutputDir(outputDir)
            .withSiteLanguage(language)
            .withSingleSourceGitRepo(repoDir, "docs", "Documentation", "docs", "main", "main")
            .writeTo(configFile);

        SiteCatalog catalog;
        try (CatalogBuilder builder = new CatalogBuilder(config, workRoot, false)) {
            catalog = builder.build();
        }

        Files.createDirectories(tempDir.resolve("components/toggle"));
        Files.writeString(tempDir.resolve("web-components.yml"), "root: components\nelements:\n  book-toggle: {module: toggle/register.js, assets: [toggle], files: [src]}\n");
        Files.writeString(tempDir.resolve("components/toggle/register.js"), "// test");
        Files.writeString(tempDir.resolve("components/toggle/example.txt"), "test");
        try (BibliosSiteGenerator generator = new BibliosSiteGenerator(config, catalog, outputDir, tempDir)) {
            generator.generate();
        }
        // Serve creates a fresh generator on each content change.
        try (var incremental = new BibliosSiteGenerator(config, catalog, outputDir, configFile)) {
            incremental.regenerateComponent(catalog.components().get(0));
        }
    }

    private String attr(Document document, String cssQuery, String attribute) {
        Element element = document.selectFirst(cssQuery);
        return element != null ? element.attr(attribute) : "";
    }

    private Map<String, String> linksByText(Iterable<Element> links) {
        Map<String, String> result = new LinkedHashMap<>();
        for (Element link : links) {
            result.put(link.text().trim(), link.attr("href"));
        }
        return result;
    }
}
