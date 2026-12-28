package guru.interlis.thoth.core;

import java.nio.file.*;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class WebComponentsTest {
    @Test void registrationAndResourceBoundaries(@TempDir Path site) throws IOException {
        var dir = Files.createDirectories(site.resolve("dist/toggle"));
        Files.writeString(dir.resolve("start.js"), "customElements.define('book-toggle',class extends HTMLElement {})");
        Files.writeString(site.resolve("web-components.yml"), """
            root: dist
            elements:
              book-toggle: {module: toggle/start.js, assets: [toggle], files: [src]}
            """);
        var page = Files.createDirectories(site.resolve("source"));
        Files.writeString(page.resolve("input.json"), "{}");
        var out = site.resolve("page");
        var registry = new WebComponents(site, site.resolve("assets"));
        String html = "<book-toggle src='input.json'></book-toggle>";
        assertEquals(List.of("toggle/start.js"), registry.publish(html.repeat(2), page, out));
        assertEquals("{}", Files.readString(out.resolve("input.json")));
        assertTrue(WebComponents.isDistribution(site, dir.resolve("start.js")));
        assertThrows(IOException.class, () -> registry.publish("<bad-name data-thoth-component></bad-name>", page, out));
        for (String path : List.of("../secret", "/tmp/input", "missing", "https://example.org", "index.html"))
            assertThrows(IOException.class, () -> registry.publish(html.replace("input.json", path), page, out));
        Files.writeString(site.resolve("input.json"), "other");
        assertThrows(IOException.class, () -> registry.publish(html, site, out));
        Files.createSymbolicLink(page.resolve("link"), site.resolve("input.json"));
        assertThrows(IOException.class, () -> registry.publish(html.replace("input.json", "link"), page, out));
    }
}
