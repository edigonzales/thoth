package guru.interlis.thoth.core;

import java.util.List;


public final class InterlisLabHtmlSupport {
    private InterlisLabHtmlSupport() {
    }

    public static boolean hasInterlisLab(String html) {
        if (html == null || html.isBlank()) {
            return false;
        }
        return org.jsoup.Jsoup.parseBodyFragment(html).selectFirst("interlis-lab") != null;
    }

    public static final List<String> ASSETS = List.of(
        "interlis-lab.js", "edit.js", "compiler.js", "compiler-client.js", "worker.js",
        "interlis-compiler.wasm", "interlis-compiler.wasm-runtime.js",
        "LICENSE", "UNICODE-LICENSE.txt", "licenses/ANTLR-BSD-3-Clause.txt", "licenses/LICENSE", "licenses/NOTICE");
}
