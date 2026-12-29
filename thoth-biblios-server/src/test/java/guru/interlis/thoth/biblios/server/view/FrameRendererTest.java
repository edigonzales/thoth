package guru.interlis.thoth.biblios.server.view;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FrameRendererTest {

    private final FrameRenderer renderer =
        new FrameRenderer(new FreeMarkerServerConfiguration().freeMarkerConfiguration());

    @Test
    void localizesHeaderForGermanSites() {
        String html = renderer.render("search.ftl", Map.of(
            "siteTitle", "Portal", "locale", "de-CH", "showLogout", true
        ));

        assertTrue(html.contains("<h1>Suche</h1>"));
        assertTrue(html.contains("placeholder=\"Suchen …\""));
        assertTrue(html.contains("aria-label=\"Suchbereich\""));
        assertTrue(html.contains(">Alle Dokumente</option>"));
        assertTrue(html.contains(">Diese Ausgabe</option>"));
        assertTrue(html.contains(">Abmelden</button>"));
    }

    @Test
    void usesEnglishHeaderForOtherLanguages() {
        String html = renderer.render("search.ftl", Map.of(
            "siteTitle", "Portal", "locale", "fr", "showLogin", true
        ));

        assertTrue(html.contains("placeholder=\"Search …\""));
        assertTrue(html.contains("aria-label=\"Search scope\""));
        assertTrue(html.contains(">Sign in</a>"));
    }

    @Test
    void rendersClasspathTemplate() {
        String html = renderer.render("search.ftl", Map.of(
            "siteTitle", "Test Portal",
            "basePath", "",
            "siteRootHref", "/",
            "searchIndexUrl", "/api/search-index"
        ));

        assertTrue(html.contains("<title>Search - Test Portal</title>"), html);
        assertTrue(html.contains("id=\"search-results\""), html);
        assertFalse(html.contains("class=\"login-link\""), "Static models must not render a login element");
    }
}
