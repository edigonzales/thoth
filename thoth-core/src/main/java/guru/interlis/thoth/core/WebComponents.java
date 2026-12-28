package guru.interlis.thoth.core;

import org.asciidoctor.Asciidoctor;
import org.asciidoctor.jruby.internal.JRubyAsciidoctor;
import org.asciidoctor.jruby.internal.RubyUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Site-owned registration. Content can select elements, never script URLs. */
public final class WebComponents {
    private record Binding(String module, List<String> files, List<String> assets) {}
    private final Map<String, Binding> elements = new HashMap<>();
    private final Map<Path, Path> targets = new HashMap<>();
    private final Set<String> copied = new HashSet<>();
    private final Path output;
    private Path root;

    public static void install(Asciidoctor engine) {
        if (engine instanceof JRubyAsciidoctor ruby) {
            try (var in = WebComponents.class.getResourceAsStream("/web-components.rb")) {
                RubyUtils.loadRubyClass(ruby.getRubyRuntime(), in);
            } catch (IOException e) { throw new IllegalStateException(e); }
        }
    }

    public WebComponents(Path site, Path output) throws IOException {
        this.output = output;
        if (site == null || !Files.exists(site.resolve("web-components.yml"))) return;
        var file = site.resolve("web-components.yml");
        if (Files.isSymbolicLink(file)) throw new IOException("Invalid registration symlink " + file);
        Object data = new Load(LoadSettings.builder().build()).loadFromString(Files.readString(file));
        if (!(data instanceof Map<?,?> config) || !(config.get("elements") instanceof Map<?,?> entries))
            throw new IOException("Missing elements in " + file);
        root = site.resolve(safe(config.get("root"))).toRealPath();
        if (!root.startsWith(site.toRealPath())) throw new IOException("External component root " + root);
        for (var entry : entries.entrySet()) {
            String tag = entry.getKey().toString();
            if (!tag.matches("[a-z][a-z0-9]*-[a-z0-9-]+") || !(entry.getValue() instanceof Map<?,?> spec))
                throw new IOException("Invalid element " + tag);
            String module = safe(spec.get("module"));
            var assets = names(spec.get("assets"));
            var files = names(spec.get("files"));
            for (String asset : assets) {
                Path dir = root.resolve(asset);
                if (!Files.isDirectory(dir) || !dir.toRealPath().startsWith(root))
                    throw new IOException("Invalid asset directory " + dir);
            }
            if (!root.resolve(module).toRealPath().startsWith(root) || !module.endsWith(".js") || assets.stream().noneMatch(a -> module.startsWith(a + "/"))
                || !Files.isRegularFile(root.resolve(module)) || files.stream().anyMatch(a -> !a.matches("src|data-[a-z0-9-]+")))
                throw new IOException("Invalid registration for " + tag + " in " + file);
            elements.put(tag, new Binding(module, files, assets));
        }
    }

    public static boolean isDistribution(Path site, Path changed) {
        Path registration = site.resolve("web-components.yml");
        if (changed.equals(registration)) return true;
        if (!Files.isRegularFile(registration)) return false;
        try {
            var config = new Load(LoadSettings.builder().build()).loadFromString(Files.readString(registration));
            return config instanceof Map<?,?> map && changed.startsWith(site.resolve(safe(map.get("root"))));
        } catch (IOException | RuntimeException invalid) {
            return false;
        }
    }

    private static List<String> names(Object value) throws IOException {
        if (value == null) return List.of();
        if (!(value instanceof List<?> list)) throw new IOException("Expected list");
        List<String> result = new ArrayList<>();
        for (Object item : list) result.add(safe(item));
        return result;
    }

    private static String safe(Object value) throws IOException {
        if (!(value instanceof String s) || !s.matches("[a-zA-Z0-9_-][a-zA-Z0-9_./-]*")
            || s.contains("..") || s.contains("//") || !Path.of(s).normalize().toString().replace('\\','/').equals(s))
            throw new IOException("Invalid component path: " + value);
        return s;
    }

    private void copy(Path base, Path destination, String file) throws IOException {
        Path source = base.resolve(file).toRealPath();
        if (!source.startsWith(base.toRealPath()) || !Files.isRegularFile(source))
            throw new IOException("Invalid component source " + source);
        Path target = destination.resolve(file).toAbsolutePath().normalize();
        Path previous = targets.putIfAbsent(target, source);
        if (previous != null && !previous.equals(source)) throw new IOException("Component collision " + target);
        if (previous == null) {
            for (Path p = target; p != null && p.startsWith(destination.toAbsolutePath().normalize()); p = p.getParent())
                if (Files.isSymbolicLink(p)) throw new IOException("Symlink in output " + p);
            Files.createDirectories(target.getParent());
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public String resolveIncludedFiles(String html) throws IOException {
        if (!html.contains("data-thoth-component")) return html;
        var doc = Jsoup.parseBodyFragment(html);
        doc.outputSettings().prettyPrint(false);
        boolean changed = false;
        for (var element : doc.select("[data-thoth-component]")) {
            var binding = elements.get(element.tagName());
            String prefix = element.attr("data-thoth-component");
            if (binding == null || prefix.isEmpty() || prefix.equals(".")) continue;
            for (var file : binding.files()) {
                if (!file.equals("src") && element.hasAttr(file)) {
                    element.attr(file, safe(prefix) + "/" + safe(element.attr(file)));
                    changed = true;
                }
            }
        }
        return changed ? doc.body().html() : html;
    }

    public String relativeBlogSources(String html, String prefix) {
        if (elements.isEmpty()) return html;
        var doc = Jsoup.parseBodyFragment(html);
        doc.outputSettings().prettyPrint(false);
        boolean changed = false;
        for (var element : doc.select("[src]")) {
            var binding = elements.get(element.tagName());
            if (binding != null && binding.files().contains("src") && element.attr("src").startsWith("/")) {
                element.attr("src", prefix + element.attr("src").substring(1));
                changed = true;
            }
        }
        return changed ? doc.body().html() : html;
    }

    /** Blog content files have already been mapped and copied by its language-aware publisher. */
    public List<String> publish(String html, Path base, Path destination) throws IOException {
        var modules = new TreeSet<String>();
        for (Element element : Jsoup.parseBodyFragment(html).getAllElements()) {
            Binding binding = elements.get(element.tagName());
            if (binding == null) {
                if (element.hasAttr("data-thoth-component")) throw new IOException("Unregistered component " + element.tagName() + " in " + base);
                continue;
            }
            modules.add(binding.module());
            for (String asset : binding.assets()) {
                if (copied.contains(asset)) continue;
                try (var paths = Files.walk(root.resolve(asset))) {
                    for (Path file : paths.toList()) {
                        if (Files.isSymbolicLink(file)) throw new IOException("Component symlink " + file);
                        if (Files.isRegularFile(file)) copy(root, output, root.relativize(file).toString());
                    }
                }
                copied.add(asset);
            }
            for (String attr : binding.files()) {
                if (!element.hasAttr(attr)) continue;
                String name = element.attr(attr);
                if (base != null) {
                    safe(name);
                    if (name.toLowerCase(Locale.ROOT).endsWith(".html")) throw new IOException("Reserved output " + name);
                    copy(base, destination, name);
                } else {
                    String local = safe(name.startsWith("/") ? name.substring(1) : name);
                    if (!destination.resolve(local).toRealPath().startsWith(destination.toRealPath()) || !Files.isRegularFile(destination.resolve(local))) throw new IOException("Missing resource " + name);
                }
            }
        }
        return List.copyOf(modules);
    }
}
