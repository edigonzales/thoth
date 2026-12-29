package guru.interlis.thoth.blog;

import guru.interlis.thoth.core.LanguageSupport;
import org.asciidoctor.Asciidoctor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class SiteGenerator implements AutoCloseable {
    private static final String CONTENT_DIR_NAME = "blog";
    private static final String TEMPLATES_DIR_NAME = "templates";
    private static final String ASSET_OVERRIDES_DIR_NAME = "assets";
    private static final String THOTH_IGNORE_FILE_NAME = ".thothignore";
    private static final String OUTPUT_MANIFEST = ".thoth-blog-pages";
    private static final DateTimeFormatter FEED_DATE_FORMATTER =
        DateTimeFormatter.RFC_1123_DATE_TIME.withLocale(Locale.ENGLISH);
    private static final int INDEX_THUMBNAIL_MAX_WIDTH = 360;
    private static final int INDEX_THUMBNAIL_MAX_HEIGHT = 240;
    private static final Set<String> THUMBNAIL_EXTENSIONS = Set.of("png", "jpg", "jpeg");
    private static final Set<String> DEFAULT_EXCLUDED_DIRECTORIES = Set.of(
        ".git",
        ".hg",
        ".svn",
        ".idea",
        ".vscode",
        "node_modules",
        "build",
        "target",
        ".gradle"
    );

    private static final List<String> BUNDLED_ASSETS = bundledAssets();

    private static List<String> bundledAssets() {
        List<String> result = new java.util.ArrayList<>();
        result.addAll(List.of(
        "site-assets/zurich.css::assets/zurich.css",
        "site-assets/styles-light.css::assets/styles-light.css",
        "site-assets/styles-dark.css::assets/styles-dark.css",
        "site-assets/theme.js::assets/theme.js",
        "site-assets/code-copy.js::assets/code-copy.js",
        "site-assets/image-lightbox.js::assets/image-lightbox.js",
        "site-assets/home-hero.jpg::assets/home-hero.jpg",
        "site-assets/search-core.js::assets/search-core.js",
        "site-assets/search.js::assets/search.js",
        "site-assets/lunr.min.js::assets/lunr.min.js",
        "site-assets/prism/prism.css::assets/prism/prism.css",
        "site-assets/prism/prism.js::assets/prism/prism.js",
        "site-assets/prism/components/prism-markup.min.js::assets/prism/components/prism-markup.min.js",
        "site-assets/prism/components/prism-clike.min.js::assets/prism/components/prism-clike.min.js",
        "site-assets/prism/components/prism-groovy.min.js::assets/prism/components/prism-groovy.min.js",
        "site-assets/prism/components/prism-gradle.min.js::assets/prism/components/prism-gradle.min.js",
        "site-assets/prism/components/prism-javascript.min.js::assets/prism/components/prism-javascript.min.js",
        "site-assets/prism/components/prism-css.min.js::assets/prism/components/prism-css.min.js",
        "site-assets/prism/components/prism-ini.min.js::assets/prism/components/prism-ini.min.js",
        "site-assets/prism/components/prism-interlis.js::assets/prism/components/prism-interlis.js",
        "site-assets/prism/components/prism-ilimap.js::assets/prism/components/prism-ilimap.js",
        "site-assets/prism/components/prism-java.min.js::assets/prism/components/prism-java.min.js",
        "site-assets/prism/components/prism-typescript.min.js::assets/prism/components/prism-typescript.min.js",
        "site-assets/prism/components/prism-json.min.js::assets/prism/components/prism-json.min.js",
        "site-assets/prism/components/prism-bash.min.js::assets/prism/components/prism-bash.min.js",
        "site-assets/prism/components/prism-sql.min.js::assets/prism/components/prism-sql.min.js",
        "site-assets/prism/components/prism-python.min.js::assets/prism/components/prism-python.min.js",
        "site-assets/prism/components/prism-yaml.min.js::assets/prism/components/prism-yaml.min.js",
        "site-assets/prism/components/prism-kotlin.min.js::assets/prism/components/prism-kotlin.min.js",
        "site-assets/prism/components/prism-go.min.js::assets/prism/components/prism-go.min.js",
        "site-assets/prism/components/prism-c.min.js::assets/prism/components/prism-c.min.js",
        "site-assets/prism/components/prism-cpp.min.js::assets/prism/components/prism-cpp.min.js",
        "site-assets/prism/plugins/line-highlight/prism-line-highlight.min.css::assets/prism/plugins/line-highlight/prism-line-highlight.min.css",
        "site-assets/prism/plugins/line-highlight/prism-line-highlight.min.js::assets/prism/plugins/line-highlight/prism-line-highlight.min.js",
        "site-assets/prism/plugins/line-numbers/prism-line-numbers.min.css::assets/prism/plugins/line-numbers/prism-line-numbers.min.css",
        "site-assets/prism/plugins/line-numbers/prism-line-numbers.min.js::assets/prism/plugins/line-numbers/prism-line-numbers.min.js",
        "site-assets/fonts/JetBrainsMono/JetBrainsMono-Regular.woff2::assets/fonts/JetBrainsMono/JetBrainsMono-Regular.woff2",
        "site-assets/fonts/JetBrainsMono/JetBrainsMono-Bold.woff2::assets/fonts/JetBrainsMono/JetBrainsMono-Bold.woff2",
        "site-assets/fonts/JetBrainsMono/JetBrainsMono-Italic.woff2::assets/fonts/JetBrainsMono/JetBrainsMono-Italic.woff2"
    ));
        return List.copyOf(result);
    }
    private static final Map<String, String> BUNDLED_ASSET_RESOURCE_BY_OUTPUT = BUNDLED_ASSETS.stream()
        .map(descriptor -> descriptor.split("::", 2))
        .collect(Collectors.toUnmodifiableMap(parts -> parts[1], parts -> parts[0]));

    private guru.interlis.thoth.core.WebComponents components;
    private final Path inputRoot;
    private final Path contentRoot;
    private final Path templateOverrideRoot;
    private final Path assetOverrideRoot;
    private final Path outputRoot;
    private TemplateService templateService;
    private final Asciidoctor asciidoctor;
    private final PostParser postParser;
    private final Map<Path, Post> posts;
    private final Set<Path> generatedPages = new HashSet<>();
    private PostCatalog catalog;
    private final List<PathMatcher> ignoreMatchers;

    private SiteConfig config;

    public SiteGenerator(Path inputRoot, Path outputRoot) throws IOException {
        this.inputRoot = inputRoot.toAbsolutePath().normalize();
        this.contentRoot = this.inputRoot.resolve(CONTENT_DIR_NAME);
        this.templateOverrideRoot = this.inputRoot.resolve(TEMPLATES_DIR_NAME);
        this.assetOverrideRoot = this.inputRoot.resolve(ASSET_OVERRIDES_DIR_NAME);
        this.outputRoot = outputRoot.toAbsolutePath().normalize();
        requireContentRoot();
        this.config = SiteConfig.load(this.inputRoot);
        this.templateService = new TemplateService(templateOverrideRoot);
        this.asciidoctor = Asciidoctor.Factory.create();
        this.postParser = new PostParser(asciidoctor);
        this.posts = new ConcurrentHashMap<>();
        this.ignoreMatchers = loadIgnoreMatchers();
    }

    public SiteConfig config() {
        return config;
    }

    public void buildAll(boolean cleanOutput) throws IOException {
        if (cleanOutput && Files.exists(outputRoot)) {
            deleteRecursively(outputRoot);
        }

        Files.createDirectories(outputRoot);
        components = new guru.interlis.thoth.core.WebComponents(inputRoot, outputRoot.resolve("assets/components"));
        reloadConfig();
        reloadTemplateService();
        loadAllPosts();
        validatePublication();
        copyAllNonAdocAssets();
        writeBundledAssets();
        copyAllAssetOverrides();
        renderPublication();
    }

    public void handleInputEvent(Path changedFile, String eventType) {
        try {
            Path absolutePath = changedFile.toAbsolutePath().normalize();
            if (!absolutePath.startsWith(inputRoot)) {
                return;
            }

            Path relativePath = inputRoot.relativize(absolutePath);
            if (Files.exists(absolutePath) && Files.isDirectory(absolutePath)) {
                return;
            }

            if (guru.interlis.thoth.core.WebComponents.isDistribution(inputRoot, absolutePath)) {
                buildAll(false);
                return;
            }
            if (SiteConfig.FILE_NAME.equals(relativePath.toString())) {
                if (!"DELETE".equals(eventType)) {
                    buildAll(false);
                }
                return;
            }

            Path contentRelativePath = toNestedRelativePath(relativePath, CONTENT_DIR_NAME);
            if (contentRelativePath != null) {
                if (shouldIgnoreAsset(toInputContentRelativePath(contentRelativePath))) {
                    return;
                }

                boolean isAdoc = contentRelativePath.toString().endsWith(".adoc");
                if ("DELETE".equals(eventType)) {
                    handleContentDelete(contentRelativePath, isAdoc);
                    return;
                }

                if (isAdoc) {
                    renderPublication(updateSinglePost(contentRelativePath));
                } else {
                    copySingleContentAsset(contentRelativePath);
                }
                return;
            }

            Path templateRelativePath = toNestedRelativePath(relativePath, TEMPLATES_DIR_NAME);
            if (templateRelativePath != null) {
                if (!"DELETE".equals(eventType) && shouldIgnoreAsset(relativePath)) {
                    return;
                }
                reloadTemplateService();
                renderPublication();
                return;
            }

            Path assetOverrideRelativePath = toNestedRelativePath(relativePath, ASSET_OVERRIDES_DIR_NAME);
            if (assetOverrideRelativePath != null) {
                if (!"DELETE".equals(eventType) && shouldIgnoreAsset(relativePath)) {
                    return;
                }

                if ("DELETE".equals(eventType)) {
                    deleteSingleAssetOverride(assetOverrideRelativePath);
                } else {
                    validatePublication();
                    copySingleAssetOverride(assetOverrideRelativePath);
                }
            }
        } catch (Exception ex) {
            System.err.println("[warn] Failed handling file event for " + changedFile + ": " + ex.getMessage());
        }
    }

    public int resolveServePort(Integer commandLinePort) {
        return commandLinePort != null ? commandLinePort : config.devPort();
    }

    private void handleContentDelete(Path relativePath, boolean isAdoc) throws IOException {
        if (isAdoc) {
            Post removed = posts.remove(relativePath);
            System.out.println("[remove] " + toUnixPath(relativePath));
            renderPublication(removed == null ? Set.of() : Set.of(removed.contentId()));
            return;
        }

        Path target = outputRoot.resolve(config.languageSupport().outputPath(relativePath));
        Files.deleteIfExists(target);
        System.out.println("[delete] " + toUnixPath(relativePath));
    }

    private void requireContentRoot() {
        if (!Files.isDirectory(contentRoot)) {
            throw new IllegalArgumentException("Missing required content directory: " + contentRoot);
        }
    }

    private void reloadConfig() throws IOException {
        this.config = SiteConfig.load(inputRoot);
    }

    private void reloadTemplateService() {
        this.templateService = new TemplateService(templateOverrideRoot);
    }

    private void loadAllPosts() throws IOException {
        posts.clear();

        try (var stream = Files.walk(contentRoot)) {
            stream
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".adoc"))
                .filter(path -> !shouldIgnoreAsset(toInputContentRelativePath(contentRoot.relativize(path))))
                .forEach(path -> {
                    try {
                        Post post = postParser.parse(path, contentRoot, config.languageSupport());
                        posts.put(post.sourceRelativePath(), post);
                    } catch (Exception ex) {
                        throw new IllegalStateException("Failed to parse post " + path, ex);
                    }
                });
        }
    }

    private void copyAllNonAdocAssets() throws IOException {
        Files.walkFileTree(contentRoot, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                if (contentRoot.equals(dir)) {
                    return FileVisitResult.CONTINUE;
                }

                Path relativePath = contentRoot.relativize(dir);
                if (shouldIgnoreDirectory(toInputContentRelativePath(relativePath))) {
                    return FileVisitResult.SKIP_SUBTREE;
                }

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                Path relativePath = contentRoot.relativize(file);
                if (relativePath.toString().endsWith(".adoc")
                    || shouldIgnoreAsset(toInputContentRelativePath(relativePath))) {
                    return FileVisitResult.CONTINUE;
                }

                try {
                    copyFile(file, outputRoot.resolve(config.languageSupport().outputPath(relativePath)));
                    System.out.println("[copy] " + toUnixPath(relativePath));
                } catch (IOException ex) {
                    throw new IllegalStateException("Failed copying asset " + file, ex);
                }

                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void copySingleContentAsset(Path relativePath) throws IOException {
        Path source = contentRoot.resolve(relativePath);
        if (!Files.exists(source)) {
            return;
        }

        if (shouldIgnoreAsset(toInputContentRelativePath(relativePath))) {
            return;
        }

        validatePublication();
        copyFile(source, outputRoot.resolve(config.languageSupport().outputPath(relativePath)));
        System.out.println("[copy] " + toUnixPath(relativePath));
    }

    private void copyAllAssetOverrides() throws IOException {
        if (!Files.isDirectory(assetOverrideRoot)) {
            return;
        }

        Files.walkFileTree(assetOverrideRoot, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                if (assetOverrideRoot.equals(dir)) {
                    return FileVisitResult.CONTINUE;
                }

                Path relativePath = assetOverrideRoot.relativize(dir);
                if (shouldIgnoreDirectory(Path.of(ASSET_OVERRIDES_DIR_NAME).resolve(relativePath))) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                Path relativePath = assetOverrideRoot.relativize(file);
                if (shouldIgnoreAsset(Path.of(ASSET_OVERRIDES_DIR_NAME).resolve(relativePath))) {
                    return FileVisitResult.CONTINUE;
                }

                try {
                    copySingleAssetOverride(relativePath);
                } catch (IOException ex) {
                    throw new IllegalStateException("Failed copying asset override " + file, ex);
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void copySingleAssetOverride(Path relativePath) throws IOException {
        Path source = assetOverrideRoot.resolve(relativePath);
        if (!Files.exists(source)) {
            return;
        }

        Path outputRelativePath = Path.of("assets").resolve(relativePath);
        copyFile(source, outputRoot.resolve(outputRelativePath));
        System.out.println("[copy] " + toUnixPath(outputRelativePath));
    }

    private void deleteSingleAssetOverride(Path relativePath) throws IOException {
        Path outputRelativePath = Path.of("assets").resolve(relativePath);
        String bundledResource = BUNDLED_ASSET_RESOURCE_BY_OUTPUT.get(toUnixPath(outputRelativePath));
        if (bundledResource != null) {
            writeBundledAsset(bundledResource, outputRoot.resolve(outputRelativePath));
            System.out.println("[copy] " + toUnixPath(outputRelativePath));
            return;
        }

        Files.deleteIfExists(outputRoot.resolve(outputRelativePath));
        System.out.println("[delete] " + toUnixPath(outputRelativePath));
    }

    private boolean shouldIgnoreAsset(Path relativePath) {
        Path fileName = relativePath.getFileName();
        if (fileName == null) {
            return false;
        }

        String fileNameValue = fileName.toString();
        if (".DS_Store".equals(fileNameValue) || THOTH_IGNORE_FILE_NAME.equals(fileNameValue)) {
            return true;
        }

        if (isInDefaultExcludedDirectory(relativePath)) {
            return true;
        }

        return matchesIgnorePatterns(relativePath);
    }

    private boolean shouldIgnoreDirectory(Path relativePath) {
        if (isInDefaultExcludedDirectory(relativePath)) {
            return true;
        }

        if (matchesIgnorePatterns(relativePath)) {
            return true;
        }

        Path directoryProbe = relativePath.resolve("probe");
        return matchesIgnorePatterns(directoryProbe);
    }

    private boolean isInDefaultExcludedDirectory(Path relativePath) {
        for (Path part : relativePath) {
            if (DEFAULT_EXCLUDED_DIRECTORIES.contains(part.toString())) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesIgnorePatterns(Path relativePath) {
        if (ignoreMatchers.isEmpty()) {
            return false;
        }

        Path normalizedPath = Path.of(toUnixPath(relativePath));
        for (PathMatcher matcher : ignoreMatchers) {
            if (matcher.matches(normalizedPath)) {
                return true;
            }
        }

        return false;
    }

    private List<PathMatcher> loadIgnoreMatchers() {
        Path ignoreFile = inputRoot.resolve(THOTH_IGNORE_FILE_NAME);
        if (!Files.exists(ignoreFile) || Files.isDirectory(ignoreFile)) {
            return List.of();
        }

        List<PathMatcher> matchers = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(ignoreFile, StandardCharsets.UTF_8);
            for (String line : lines) {
                String pattern = line.trim();
                if (pattern.isEmpty() || pattern.startsWith("#")) {
                    continue;
                }

                String normalizedPattern = pattern.startsWith("/") ? pattern.substring(1) : pattern;
                if (normalizedPattern.endsWith("/")) {
                    normalizedPattern = normalizedPattern + "**";
                }

                try {
                    matchers.add(Path.of(".").getFileSystem().getPathMatcher("glob:" + normalizedPattern));
                } catch (IllegalArgumentException ex) {
                    System.err.println("[warn] Ignoring invalid .thothignore pattern '" + pattern + "': " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.err.println("[warn] Failed reading " + THOTH_IGNORE_FILE_NAME + ": " + ex.getMessage());
            return List.of();
        }

        return List.copyOf(matchers);
    }

    private void writeBundledAssets() throws IOException {
        for (String descriptor : BUNDLED_ASSETS) {
            String[] parts = descriptor.split("::", 2);
            writeBundledAsset(parts[0], outputRoot.resolve(parts[1]));
        }
    }

    private void writeBundledAsset(String resourcePath, Path targetPath) throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Missing bundled asset: " + resourcePath);
            }
            Files.createDirectories(targetPath.getParent());
            Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void renderAllPosts(Set<String> affectedContentIds) throws IOException {
        for (Post post : posts.values()) {
            if (post.published()) {
                if (affectedContentIds == null || affectedContentIds.contains(post.contentId())
                    || !Files.exists(outputRoot.resolve(post.outputRelativePath()))) {
                    renderPost(post);
                } else {
                    generatedPages.add(post.outputRelativePath());
                }
            } else {
                Files.deleteIfExists(outputRoot.resolve(post.outputRelativePath()));
            }
        }
    }

    private Set<String> updateSinglePost(Path relativePath) throws IOException {
        Path source = contentRoot.resolve(relativePath);
        if (!Files.exists(source)) {
            return Set.of();
        }

        Post post = postParser.parse(source, contentRoot, config.languageSupport());
        Post previous = posts.put(relativePath, post);
        try {
            validatePublication();
        } catch (RuntimeException | IOException e) {
            if (previous == null) posts.remove(relativePath);
            else posts.put(relativePath, previous);
            throw e;
        }
        Set<String> affected = new HashSet<>();
        affected.add(post.contentId());
        if (previous != null) affected.add(previous.contentId());
        return affected;
    }

    private Path toNestedRelativePath(Path inputRelativePath, String topLevelDirectory) {
        if (inputRelativePath.getNameCount() < 2) {
            return null;
        }

        if (!topLevelDirectory.equals(inputRelativePath.getName(0).toString())) {
            return null;
        }

        return inputRelativePath.subpath(1, inputRelativePath.getNameCount());
    }

    private Path toInputContentRelativePath(Path contentRelativePath) {
        return Path.of(CONTENT_DIR_NAME).resolve(contentRelativePath);
    }

    private void renderPost(Post post) throws IOException {
        Map<String, Object> model = baseModel(post.title(), post.language(), "", post);
        Map<String, Object> postModel = new LinkedHashMap<>();
        postModel.put("title", post.title());
        postModel.put("author", post.author());
        postModel.put("date", formatDate(post.date(), post.language()));
        postModel.put("status", post.status());
        String prefix = "../".repeat(post.outputRelativePath().getNameCount() - 1);
        postModel.put("html", components.relativeBlogSources(post.htmlContent(), prefix));
        postModel.put("tags", tagsForTemplate(post.tags(), post.language()));
        postModel.put("url", post.url());
        postModel.put("componentModules", components.publish(post.htmlContent(), null, outputRoot).stream()
            .map(m -> prefix + "assets/components/" + m).toList());
        model.put("post", postModel);
        renderPage("post.ftl", model, post.outputRelativePath());
        System.out.println("[render] " + toUnixPath(post.sourceRelativePath()) + " -> " + toUnixPath(post.outputRelativePath()));
    }

    private void renderAggregatedPages() throws IOException {
        if (!config.indexThumbnailsEnabled()) cleanupIndexThumbnails();
        for (String language : config.languages()) {
            List<Post> visible = catalog.visiblePosts(language);
            renderIndexPage(visible, language);
            renderArchivePage(visible, language);
            renderSearchPage(language);
            renderTagPages(visible, language);
            renderFeed(catalog.publishedPosts(language), language);
            writeSearchIndex(visible, language);
        }
    }

    private Path localizedOutput(String language, String path) {
        return Path.of(config.route(language, path).substring(1));
    }

    private void renderPage(String template, Map<String, Object> model, Path relativePath) throws IOException {
        templateService.renderToFile(template, model, outputRoot.resolve(relativePath));
        generatedPages.add(relativePath);
    }

    /** Persist ownership of pages so non-clean builds can retract removed translations and drafts. */
    private void renderPublication() throws IOException {
        renderPublication(null);
    }

    private void renderPublication(Set<String> affectedContentIds) throws IOException {
        validatePublication();
        Set<Path> previous = new HashSet<>(generatedPages);
        Path manifest = outputRoot.resolve(OUTPUT_MANIFEST);
        if (Files.exists(manifest)) {
            for (String line : Files.readAllLines(manifest, StandardCharsets.UTF_8)) {
                Path path = Path.of(line).normalize();
                if (!line.isBlank() && !path.isAbsolute() && !path.startsWith("..") && !path.toString().isEmpty()) {
                    previous.add(path);
                }
            }
        }
        generatedPages.clear();
        renderAllPosts(affectedContentIds);
        renderAggregatedPages();
        for (Path stale : previous) {
            if (!generatedPages.contains(stale)) Files.deleteIfExists(outputRoot.resolve(stale));
        }
        Files.write(manifest, generatedPages.stream().map(this::toUnixPath).sorted().toList(), StandardCharsets.UTF_8);
    }

    private void validatePublication() throws IOException {
        catalog = new PostCatalog(posts.values(), config.defaultLanguage());
        Map<Path, String> outputs = new LinkedHashMap<>();
        reserveOutput(outputs, Path.of(OUTPUT_MANIFEST), "output manifest");
        for (String descriptor : BUNDLED_ASSETS) {
            reserveOutput(outputs, Path.of(descriptor.split("::", 2)[1]), "theme asset");
        }
        for (String language : config.languages()) {
            for (String path : List.of("index.html", "archive.html", "search.html", "feed.xml", "assets/search-index.json")) {
                reserveOutput(outputs, localizedOutput(language, path), "site page (" + language + ")");
            }
            Set<String> tags = catalog.visiblePosts(language).stream().flatMap(p -> p.tags().stream())
                .map(TagRef::slug).collect(Collectors.toSet());
            for (String tag : tags) {
                reserveOutput(outputs, localizedOutput(language, "tags/" + tag + "/index.html"), "tag page");
            }
        }
        for (Post post : posts.values()) {
            reserveOutput(outputs, post.outputRelativePath(), post.sourceRelativePath().toString());
        }
        try (var stream = Files.walk(contentRoot)) {
            for (Path file : stream.filter(Files::isRegularFile).toList()) {
                Path relative = contentRoot.relativize(file);
                if (!relative.toString().endsWith(".adoc") && !shouldIgnoreAsset(toInputContentRelativePath(relative))) {
                    reserveOutput(outputs, config.languageSupport().outputPath(relative), relative.toString());
                }
            }
        }
        if (Files.isDirectory(assetOverrideRoot)) {
            try (var stream = Files.walk(assetOverrideRoot)) {
                for (Path file : stream.filter(Files::isRegularFile).toList()) {
                    Path relative = assetOverrideRoot.relativize(file);
                    Path output = Path.of("assets").resolve(relative);
                    if (!shouldIgnoreAsset(output) && !BUNDLED_ASSET_RESOURCE_BY_OUTPUT.containsKey(toUnixPath(output))) {
                        reserveOutput(outputs, output, "asset override " + relative);
                    }
                }
            }
        }
    }

    private void reserveOutput(Map<Path, String> outputs, Path path, String owner) {
        for (var entry : outputs.entrySet()) {
            if (path.startsWith(entry.getKey()) || entry.getKey().startsWith(path)) {
                throw new IllegalArgumentException("Output path collision at " + path + ": " + entry.getValue() + " and " + owner);
            }
        }
        outputs.put(path, owner);
    }

    private void renderIndexPage(List<Post> sortedPosts, String language) throws IOException {
        Map<String, Object> model = baseModel(config.title(language), language, "index.html", null);
        model.put("posts", summariesForTemplate(sortedPosts, true, language));
        renderPage("index.ftl", model, localizedOutput(language, "index.html"));
    }

    private void renderArchivePage(List<Post> sortedPosts, String language) throws IOException {
        Map<String, Object> model = baseModel(UiText.forLanguage(language).get("archiveTitle"), language, "archive.html", null);
        model.put("groups", archiveGroupsForTemplate(sortedPosts, language));
        renderPage("archive.ftl", model, localizedOutput(language, "archive.html"));
    }

    private void renderSearchPage(String language) throws IOException {
        Map<String, Object> model = baseModel(UiText.forLanguage(language).get("search"), language, "search.html", null);
        renderPage("search.ftl", model, localizedOutput(language, "search.html"));
    }

    private void renderTagPages(List<Post> sortedPosts, String language) throws IOException {
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, List<Post>> bySlug = new LinkedHashMap<>();
        for (Post post : sortedPosts) {
            for (TagRef tag : post.tags()) {
                names.putIfAbsent(tag.slug(), tag.name());
                bySlug.computeIfAbsent(tag.slug(), ignored -> new ArrayList<>()).add(post);
            }
        }
        for (var entry : bySlug.entrySet()) {
            String path = "tags/" + entry.getKey() + "/index.html";
            Map<String, Object> model = baseModel(UiText.forLanguage(language).get("tag") + ": " + names.get(entry.getKey()), language, path, null);
            model.put("tagName", names.get(entry.getKey()));
            model.put("posts", summariesForTemplate(entry.getValue(), false, language));
            renderPage("tag.ftl", model, localizedOutput(language, path));
        }
    }

    private void renderFeed(List<Post> sortedPosts, String language) throws IOException {
        Map<String, Object> model = new HashMap<>();
        model.put("siteTitle", config.title(language));
        model.put("siteDescription", config.description(language));
        model.put("siteLanguage", language.equals(config.defaultLanguage()) ? config.language() : language);
        model.put("siteLink", language.equals(config.defaultLanguage()) ? config.baseUrl()
            : config.absoluteUrl(config.route(language, "")));
        model.put("feedSelf", config.absoluteUrl(config.route(language, "feed.xml")));
        ZonedDateTime now = ZonedDateTime.now(config.zoneId());
        String nowFormatted = FEED_DATE_FORMATTER.format(now);
        model.put("pubDate", nowFormatted);
        model.put("lastBuildDate", nowFormatted);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Post post : sortedPosts) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", post.title());
            item.put("link", config.absoluteUrl(post.url()));
            item.put("pubDate", FEED_DATE_FORMATTER.format(post.date().atStartOfDay(config.zoneId())));
            item.put("guid", post.guid());
            item.put("description", cdataSafe(feedDescription(post)));
            items.add(item);
        }
        model.put("items", items);
        renderPage("feed.ftl", model, localizedOutput(language, "feed.xml"));
    }

    private void writeSearchIndex(List<Post> sortedPosts, String language) throws IOException {
        Path relative = localizedOutput(language, "assets/search-index.json");
        Path searchIndexPath = outputRoot.resolve(relative);
        Files.createDirectories(searchIndexPath.getParent());
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < sortedPosts.size(); i++) {
            Post post = sortedPosts.get(i);
            if (i > 0) json.append(",\n");
            json.append("  {")
                .append(jsonField("contentId", post.contentId())).append(",")
                .append(jsonField("language", post.language())).append(",")
                .append(jsonField("languageName", LanguageSupport.displayName(post.language()))).append(",")
                .append(jsonField("title", post.title())).append(",")
                .append(jsonField("date", post.date().toString())).append(",")
                .append(jsonField("tags", post.tagsAsText())).append(",")
                .append(jsonField("url", post.url())).append(",")
                .append(jsonField("inlineCode", post.inlineCode())).append(",")
                .append(jsonField("body", post.plainText())).append(",")
                .append(jsonField("teaser", post.teaser())).append("}");
        }
        json.append("\n]\n");
        Files.writeString(searchIndexPath, json.toString(), StandardCharsets.UTF_8);
        generatedPages.add(relative);
    }

    private List<Map<String, Object>> summariesForTemplate(List<Post> postsToConvert, boolean includeTeaserAndCover, String language) {
        List<Map<String, Object>> summaries = new ArrayList<>();
        for (Post post : postsToConvert) {
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("title", post.title());
            summary.put("date", formatDate(post.date(), language));
            summary.put("author", post.author());
            summary.put("wordCount", wordCount(post.plainText()));
            summary.put("url", post.url());
            summary.put("language", post.language());
            summary.put("languageName", LanguageSupport.displayName(post.language()));
            summary.put("fallback", !post.language().equals(language));
            summary.put("tags", tagsForTemplate(post.tags(), language));
            if (includeTeaserAndCover) {
                summary.put("teaser", post.teaser());
                if (config.indexThumbnailsEnabled()) summary.put("coverImage", resolveIndexCoverImage(post.coverImage()));
            }
            summaries.add(summary);
        }
        return summaries;
    }

    private int wordCount(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    private List<Map<String, Object>> archiveGroupsForTemplate(List<Post> sortedPosts, String language) {
        DateTimeFormatter headingFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag(language));
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd", Locale.forLanguageTag(language));
        Map<YearMonth, List<Map<String, String>>> postsByMonth = new LinkedHashMap<>();

        for (Post post : sortedPosts) {
            List<Map<String, String>> entries = postsByMonth.computeIfAbsent(YearMonth.from(post.date()), ignored -> new ArrayList<>());

            Map<String, String> entry = new LinkedHashMap<>();
            entry.put("day", dayFormatter.format(post.date()));
            entry.put("title", post.title());
            entry.put("url", post.url());
            entry.put("language", post.language());
            entry.put("languageName", LanguageSupport.displayName(post.language()));
            entry.put("fallback", Boolean.toString(!post.language().equals(language)));
            entries.add(entry);
        }

        List<Map<String, Object>> groups = new ArrayList<>();
        for (Map.Entry<YearMonth, List<Map<String, String>>> monthEntry : postsByMonth.entrySet()) {
            Map<String, Object> group = new LinkedHashMap<>();
            group.put("heading", headingFormatter.format(monthEntry.getKey().atDay(1)));
            group.put("posts", monthEntry.getValue());
            groups.add(group);
        }
        return groups;
    }

    private void cleanupIndexThumbnails() throws IOException {
        Path thumbnailsRoot = outputRoot.resolve("assets").resolve("thumbnails");
        if (Files.exists(thumbnailsRoot)) {
            deleteRecursively(thumbnailsRoot);
        }
    }

    private String resolveIndexCoverImage(String coverImage) {
        if (coverImage == null || coverImage.isBlank()) {
            return coverImage;
        }

        String normalizedCover = coverImage.trim();
        if (!normalizedCover.startsWith("/") || normalizedCover.startsWith("//")) {
            return normalizedCover;
        }

        String relativeCoverPath = normalizedCover.substring(1);
        Path source = outputRoot.resolve(relativeCoverPath).normalize();
        if (!source.startsWith(outputRoot) || !Files.exists(source) || Files.isDirectory(source)) {
            return normalizedCover;
        }

        String extension = extensionOf(source.getFileName().toString());
        if (!THUMBNAIL_EXTENSIONS.contains(extension)) {
            return normalizedCover;
        }

        Path sourceRelativePath = outputRoot.relativize(source);
        String fileName = source.getFileName().toString();
        String fileNameWithoutExtension = fileName.substring(0, fileName.length() - extension.length() - 1);
        String outputExtension = "jpeg".equals(extension) ? "jpg" : extension;
        String thumbnailFileName = fileNameWithoutExtension + "-thumb." + outputExtension;

        Path thumbnailsRoot = Path.of("assets", "thumbnails");
        Path thumbnailRelativePath = thumbnailsRoot.resolve(sourceRelativePath).getParent().resolve(thumbnailFileName);
        Path thumbnailAbsolutePath = outputRoot.resolve(thumbnailRelativePath).normalize();
        if (!thumbnailAbsolutePath.startsWith(outputRoot)) {
            return normalizedCover;
        }

        try {
            boolean created = createThumbnail(source, thumbnailAbsolutePath, outputExtension);
            if (created) {
                return "/" + toUnixPath(thumbnailRelativePath);
            }
            return normalizedCover;
        } catch (IOException ex) {
            System.err.println("[warn] Failed creating thumbnail for " + normalizedCover + ": " + ex.getMessage());
            return normalizedCover;
        }
    }

    private boolean createThumbnail(Path source, Path target, String format) throws IOException {
        BufferedImage original = ImageIO.read(source.toFile());
        if (original == null) {
            return false;
        }

        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();
        if (originalWidth <= 0 || originalHeight <= 0) {
            return false;
        }

        double scale = Math.min(
            1.0d,
            Math.min((double) INDEX_THUMBNAIL_MAX_WIDTH / originalWidth, (double) INDEX_THUMBNAIL_MAX_HEIGHT / originalHeight)
        );

        int thumbnailWidth = Math.max(1, (int) Math.round(originalWidth * scale));
        int thumbnailHeight = Math.max(1, (int) Math.round(originalHeight * scale));

        int imageType = "png".equals(format) ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage thumbnail = resizeProgressively(original, thumbnailWidth, thumbnailHeight, imageType);

        Files.createDirectories(target.getParent());
        if (!ImageIO.write(thumbnail, format, target.toFile())) {
            throw new IOException("Image format not supported for thumbnail generation: " + format);
        }
        return true;
    }

    private BufferedImage resizeProgressively(BufferedImage source, int targetWidth, int targetHeight, int imageType) {
        BufferedImage current = source;
        int currentWidth = source.getWidth();
        int currentHeight = source.getHeight();

        while (currentWidth > targetWidth || currentHeight > targetHeight) {
            int nextWidth = currentWidth;
            int nextHeight = currentHeight;

            if (nextWidth > targetWidth) {
                nextWidth = Math.max(targetWidth, currentWidth / 2);
            }
            if (nextHeight > targetHeight) {
                nextHeight = Math.max(targetHeight, currentHeight / 2);
            }

            BufferedImage next = resizeTo(current, nextWidth, nextHeight, imageType);
            if (current != source) {
                current.flush();
            }

            current = next;
            currentWidth = nextWidth;
            currentHeight = nextHeight;
        }

        if (currentWidth != targetWidth || currentHeight != targetHeight || current.getType() != imageType) {
            BufferedImage finalImage = resizeTo(current, targetWidth, targetHeight, imageType);
            if (current != source) {
                current.flush();
            }
            current = finalImage;
        }

        return current;
    }

    private BufferedImage resizeTo(BufferedImage source, int width, int height, int imageType) {
        BufferedImage resized = new BufferedImage(width, height, imageType);
        Graphics2D graphics = resized.createGraphics();
        applyHighQualityHints(graphics);
        graphics.drawImage(source, 0, 0, width, height, null);
        graphics.dispose();
        return resized;
    }

    private void applyHighQualityHints(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_DITHERING, RenderingHints.VALUE_DITHER_ENABLE);
    }

    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private List<Map<String, String>> tagsForTemplate(Collection<TagRef> tags, String language) {
        List<Map<String, String>> result = new ArrayList<>();
        for (TagRef tag : tags) {
            Map<String, String> entry = new LinkedHashMap<>();
            entry.put("name", tag.name());
            entry.put("slug", tag.slug());
            entry.put("url", config.route(language, "tags/" + tag.slug() + "/index.html"));
            result.add(entry);
        }
        return result;
    }

    private Map<String, Object> baseModel(String pageTitle, String language, String pagePath, Post post) {
        Map<String, Object> model = new HashMap<>();
        Map<String, Object> site = new HashMap<>();
        String[] brandParts = splitBrandTitle(config.title(language));
        site.put("title", config.title(language));
        site.put("description", config.description(language));
        site.put("baseUrl", config.baseUrl());
        site.put("language", language);
        site.put("brandMain", brandParts[0]);
        site.put("brandDomain", brandParts[1]);
        model.put("site", site);
        model.put("pageTitle", pageTitle);
        model.put("searchQuery", "");
        model.put("locale", language);
        model.put("messages", UiText.forLanguage(language));
        model.put("siteRootUrl", config.route(language, "index.html"));
        model.put("archiveUrl", config.route(language, "archive.html"));
        model.put("feedUrl", config.route(language, "feed.xml"));
        model.put("searchPageUrl", config.route(language, "search.html"));
        model.put("searchIndexUrl", config.route(language, "assets/search-index.json"));
        model.put("canonicalUrl", config.absoluteUrl(post != null ? post.url() : config.route(language, pagePath)));
        List<Map<String, Object>> switcher = new ArrayList<>();
        List<Map<String, String>> alternates = new ArrayList<>();
        for (String targetLanguage : config.languages()) {
            Post target = post != null ? catalog.publishedVariant(post.contentId(), targetLanguage) : null;
            boolean available = post != null ? target != null : aggregateAvailable(targetLanguage, pagePath);
            String targetUrl = post != null && available ? target.url()
                : config.route(targetLanguage, available ? pagePath : "index.html");
            Map<String, Object> option = new LinkedHashMap<>();
            option.put("language", targetLanguage);
            option.put("label", LanguageSupport.displayName(targetLanguage));
            option.put("url", targetUrl);
            option.put("available", available);
            option.put("selected", language.equals(targetLanguage));
            switcher.add(option);
            if (available) alternates.add(Map.of("language", targetLanguage, "url", config.absoluteUrl(targetUrl)));
        }
        model.put("languageSwitcher", config.languages().size() > 1 ? switcher : List.of());
        model.put("alternates", alternates);
        return model;
    }

    private boolean aggregateAvailable(String language, String path) {
        if (!path.startsWith("tags/")) return true;
        String slug = path.substring(5, path.length() - "/index.html".length());
        return catalog.visiblePosts(language).stream().flatMap(p -> p.tags().stream()).anyMatch(tag -> tag.slug().equals(slug));
    }

    private String[] splitBrandTitle(String title) {
        int firstDot = title.indexOf('.');
        if (firstDot <= 0 || firstDot >= title.length() - 1) {
            return new String[] {title, ""};
        }
        return new String[] {
            title.substring(0, firstDot),
            title.substring(firstDot)
        };
    }

    private String formatDate(LocalDate date, String language) {
        return config.htmlDateFormatter(language).format(date);
    }

    private String feedDescription(Post post) {
        String html = post.htmlContent();
        if (html != null && !html.isBlank()) {
            return absolutizeFeedHtml(html);
        }

        String content = post.plainText();
        if (content == null || content.isBlank()) {
            content = post.teaser();
        }
        return content == null ? "" : content;
    }

    private String absolutizeFeedHtml(String html) {
        Document document = Jsoup.parseBodyFragment(html);

        for (Element element : document.select("[href]")) {
            element.attr("href", absolutizeFeedUrl(element.attr("href")));
        }

        for (Element element : document.select("[src]")) {
            element.attr("src", absolutizeFeedUrl(element.attr("src")));
        }

        return document.body().html();
    }

    private String absolutizeFeedUrl(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }

        String normalized = value.trim();
        if (normalized.startsWith("#") || normalized.startsWith("?")) {
            return normalized;
        }

        if (isAbsoluteOrSpecialUrl(normalized)) {
            return normalized;
        }

        if (normalized.startsWith("/")) {
            return config.absoluteUrl(normalized);
        }

        return config.absoluteUrl("/" + normalized);
    }

    private boolean isAbsoluteOrSpecialUrl(String value) {
        return value.startsWith("http://")
            || value.startsWith("https://")
            || value.startsWith("//")
            || value.startsWith("mailto:")
            || value.startsWith("tel:")
            || value.startsWith("data:");
    }

    private String cdataSafe(String text) {
        return text.replace("]]>", "]]]]><![CDATA[>");
    }

    private String jsonField(String key, String value) {
        return "\"" + escapeJson(key) + "\":\"" + escapeJson(value == null ? "" : value) + "\"";
    }

    private String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) ch));
                    } else {
                        escaped.append(ch);
                    }
                }
            }
        }
        return escaped.toString();
    }

    private void copyFile(Path source, Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
    }

    private void deleteRecursively(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }

        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.deleteIfExists(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.deleteIfExists(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private String toUnixPath(Path path) {
        return path.toString().replace(path.getFileSystem().getSeparator(), "/");
    }

    @Override
    public void close() {
        asciidoctor.shutdown();
    }
}
