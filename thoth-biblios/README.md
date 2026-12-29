# Thoth Biblios

Multi-repo documentation site generator with versioning support.

## Overview

**Thoth Biblios** builds a complete documentation portal from multiple Git repositories. Each repository can publish multiple versions (based on Git branches), and Biblios combines them into a unified, searchable site with navigation, breadcrumbs, and version switching.

Think of it as a lightweight, JVM-native alternative to Antora: you point it at Git repos, define your navigation in `nav.yml`, and Biblios generates a full HTML documentation portal plus optional PDF and DOCX artifacts per component version.

Commands below assume the repository root as the working directory. Replace
`<version>` in JAR filenames with the version produced by your Gradle build.

## Quick Start

### Prerequisites

- Java 17 or later to run the generator
- Java 17 JDK for building this module; Java 25 additionally for full repository/server builds
- Git repositories are accessed through bundled JGit; a separate Git CLI is useful for authoring but is not required by the generator

### Build

```bash
./gradlew :thoth-biblios:build
```

The executable JAR is generated as:
```
thoth-biblios/build/libs/thoth-biblios-<version>-all.jar
```

### Your First Build

1. Create a `biblios.yml` configuration file:

```yaml
site:
  title: My Docs Portal
  url: https://docs.example.org
  default_language: en

output:
  dir: build/site
  clean: true

content:
  sources:
    - id: mydocs
      display_name: My Documentation
      card_background_color: "#e8f1ff"
      url: file:///path/to/your/docs-repo
      branches:
        - name: main
          display_version: Latest
      start_path: docs
      default_version: main
      navigation:
        file: nav.yml

pdf:
  enabled: true
  attributes:
    pdf-theme: default
```

2. Run the build (HTML only by default):

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml
```

Optional: enable PDF output explicitly.

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml \
  --format pdf
```

Optional: restrict PDF generation to selected versions.

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml \
  --format pdf \
  --pdf-version main \
  --pdf-version mydocs/v1.x
```

Optional: enable DOCX output (set `docx.enabled: true` in the configuration and supply explicit `--docx-version` filters).

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml \
  --format docx \
  --docx-version main \
  --docx-version mydocs/v1.x
```

Optional: generate multiple artifact types without HTML.

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml \
  --format pdf,docx \
  --pdf-version main \
  --docx-version main
```

3. The site is generated in `build/site/`. Open `build/site/index.html` in your browser.

### Access-protected documentation

A documentation source can reference an access policy. The policy rules live in a
separate `access.yml` next to `biblios.yml` (or at `--access-config <path>`):

```yaml
# biblios.yml
content:
  sources:
    - id: agi-betrieb
      access_policy: agi-betrieb
      # ... existing source configuration
```

```yaml
# access.yml
default: deny
policies:
  public:
    mode: public
  agi-betrieb:
    mode: restricted
    allow:
      groups:
        - provider: entra-kanton
          id: "<group object id>"
      users:
        - provider: entra-kanton
          id: "<user object id>"
```

A regular `build` refuses to export access-protected sources. Use
`--public-export` to generate a consistent public-only site, or `--package <dir>`
to write only a private publication package containing all sources for
`thoth-biblios-server`:

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml \
  --package build/package
```

The package contains pre-rendered page fragments, all servable files, the search
data and a manifest that maps every path to its documentation. The server enforces
the policies and assembles navigation, switchers and search per user.

Package builds do not create or modify `output.dir`. Rendering uses a temporary
private directory that is removed after success or failure. The package directory
is recreated on each build and must not overlap `output.dir`. `--clean` is not
needed for packages. `--package` requires HTML (the default); optional artifacts
can be included using `--format html,pdf,docx` with the usual enablement and filters.

`--package` cannot be combined with `--output` or `--public-export`. To publish both
a private portal package and a public static site, run two separate builds:

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml --package build/package
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar build \
  --config biblios.yml --public-export --output build/public-site --clean
```

Upgrade note: package builds previously also generated a static site and rejected
protected sources. They now include protected sources in the package only. Remove
`--output`/`--public-export` from existing package commands and use a separate
static build where needed.

With no implicit `access.yml`, static builds retain the default-public behavior;
an explicitly supplied `--access-config` must exist. Unknown named policies always
fail validation. The portal server requires a valid access file even for public
packages. See [the server reference](../thoth-biblios-server/README.md).

### Development Server

For local preview with auto-rebuild on file changes:

```bash
java -jar thoth-biblios/build/libs/thoth-biblios-<version>-all.jar serve \
  --config biblios.yml \
  --port 8080
```

The `serve` command:
- Performs an initial build
- Starts a local HTTP server on the specified port
- Watches the `biblios.yml` config file for changes
- Watches config-relative `assets/` and `templates/`
- Watches local content only with `--use-local-working-tree`; does not watch the Git cache
- Fetches once at startup; restart to pick up remote changes
- Refuses protected sources; use the authenticated portal for protected previews

## Configuration: `biblios.yml`

The `biblios.yml` file is the central configuration for Biblios. It defines your site metadata, output settings, and content sources.

### Full Example

```yaml
site:
  title: Interlis Docs
  url: https://docs.example.org
  logo: https://example.org/assets/interlis-logo.svg
  default_language: de

output:
  dir: build/site
  clean: true

ui:
  theme: default
  show_version_badge: false
  show_edit_link: false
  show_source_link: false
  syntax_highlighting: prism
  prism_custom_components:
    - ./highlighting/prism-customdsl.js
  version_switch_mode: start_page
  search_language_mode: multilingual_safe
  sidebar_toc_depth: 2
  content_toc: off
  content_section_numbers: on
  content_section_number_depth: 6
  edit_url_pattern: "https://github.com/org/repo/edit/{branch}/{path}"
  source_url_pattern: "https://github.com/org/repo/blob/{branch}/{path}"

content:
  sources:
    - id: cadastral
      display_name: Kataster
      url: https://github.com/example/cadastral-docs.git
      branches:
        - name: main
          display_version: Latest
        - name: v1.x
          display_version: Version 1.x
        - name: v2.x
          display_version: Version 2.x
      start_path: docs
      default_version: main
      navigation:
        file: nav.yml
      start_page: index.adoc

    - id: api
      display_name: API Handbook
      url: https://github.com/example/api-docs.git
      branches:
        - name: main
          display_version: Current
        - name: v3.x
          display_version: 3.x
      start_path: handbook
      default_version: main
      navigation:
        file: nav.yml
      start_page: index.adoc
```

### Configuration Reference

#### `site` – Global Site Metadata

| Key | Required | Description |
|-----|----------|-------------|
| `title` | Yes | Title of the documentation portal (shown on start page and in headers) |
| `url` | No | Base URL of the published site (for reference, not yet used in routing) |
| `logo` | No | Logo shown before the site title in the header (`36x36`). Supports URL or local file path. Relative local paths are resolved relative to `biblios.yml`. |
| `default_language` | No | Language code (e.g., `en`, `de`). The header uses German for `de` and regional variants such as `de-CH`, and English otherwise. Default: `en` |

If `site.logo` points to a local file that does not exist, the build fails with a configuration error.

#### `output` – Output Settings

| Key | Required | Description |
|-----|----------|-------------|
| `dir` | Yes | Static output directory, relative to `biblios.yml` unless absolute. Required in config even for package builds, which leave it untouched. |
| `clean` | No | Delete output directory before building. Default: `false` |

#### `ui` – User Interface Settings

| Key | Required | Description |
|-----|----------|-------------|
| `theme` | No | Theme name. Currently only `default` is supported. |
| `show_version_badge` | No | Show version badges on pages. Default: `false` |
| `show_edit_link` | No | Show edit links on pages. Default: `false` |
| `show_source_link` | No | Show source links on pages. Default: `false` |
| `syntax_highlighting` | No | Syntax highlighting mode for code blocks. Allowed: `prism`, `off`. Default: `prism` |
| `prism_custom_components` | No | List of local `.js` files with custom Prism languages. Relative paths resolve from `biblios.yml`. |
| `edit_url_pattern` | No | URL pattern for edit links. Supports `{repo_url}`, `{branch}`, `{path}` placeholders. |
| `source_url_pattern` | No | URL pattern for source links. Supports `{repo_url}`, `{branch}`, `{path}` placeholders. |
| `version_switch_mode` | No | Version switch behavior. `start_page` (default) always jumps to version root. `equivalent_page` tries same source page in target version, otherwise version root. |
| `search_language_mode` | No | Lunr language/ranking mode. `multilingual_safe` (default) removes stemmer/stop-word filters for mixed-language docs. `english_default` keeps Lunr defaults. |
| `sidebar_toc_depth` | No | Sidebar heading depth for generated heading-based TOC entries in `render_mode: single_page`. Allowed: `1..6`. Default: `2` |
| `content_toc` | No | Render AsciiDoc in-content TOC. Allowed values: `off`, `on`. Default: `off` |
| `content_section_numbers` | No | Render section/chapter numbers in HTML content. Allowed values: `on`, `off`. Default: `on` |
| `content_section_number_depth` | No | Maximum numbered section depth in HTML content. Allowed values: `1..6`. Default: `6` |

`sidebar_toc_depth` is applied to the generated heading tree in `single_page` mode.  
In `split` mode, sidebar structure comes from `nav.yml`.

#### `pdf` – PDF Output Settings

When `pdf.enabled: true`, Biblios can write one PDF per published component version into the corresponding version output directory.  
PDF generation is only executed when the CLI build includes `--format pdf` (for example `--format pdf` or `--format html,pdf`).

| Key | Required | Description |
|-----|----------|-------------|
| `enabled` | No | Generate PDF artifacts in addition to HTML. Default: `false` |
| `requires` | No | One local `.rb` file path or a YAML list of local `.rb` file paths to load into the JRuby runtime before PDF generation. Intended for custom Rouge lexers or other Ruby-side PDF helpers. Paths are resolved relative to `biblios.yml`. |
| `attributes` | No | Mapping of PDF-relevant Asciidoctor attributes passed to the PDF backend. Supports PDF theme/font options such as `pdf-theme`, `pdf-themesdir`, `pdf-fontsdir`, plus other PDF attributes like `optimize`, `compress`, `scripts`, `pdf-page-size`, etc. |

Path handling inside `pdf.attributes`:

- `pdf-theme`: accepts built-in theme names such as `default` or a local `.yml`/`.yaml` file path. Local paths are resolved relative to `biblios.yml`.
- `pdf-themesdir`: accepts a local directory path, resolved relative to `biblios.yml`.
- `pdf-fontsdir`: accepts either a string or a YAML list. Local directories are resolved relative to `biblios.yml`. `GEM_FONTS_DIR` and `uri:classloader:` entries are preserved.
- Presence attributes such as `toc`, `sectnums`, and `title-page` can be expressed as YAML booleans. `true` sets the attribute, `false` unsets it.
- Selected text attributes such as `chapter-signifier` also support `false` to explicitly unset the attribute (equivalent to `chapter-signifier!` in AsciiDoc).
- Empty strings such as `toc: ""` or `chapter-signifier: ""` are not valid in `biblios.yml`; use boolean semantics instead.

Custom Rouge lexers for PDF:

- Set `pdf.attributes.source-highlighter: rouge` to activate Rouge during PDF conversion.
- Biblios ships with a built-in INTERLIS Rouge lexer, so `interlis` and `ili` are available without any extra Ruby file.
- Use `pdf.requires` only for additional custom Ruby code such as your own extra Rouge lexers before the PDF is rendered.
- `rouge-style` only selects the color theme for Rouge tokens. For example, `rouge-style: github` applies a GitHub-like color palette; it does not change the lexer or the font.
- `pdf.requires` does not automatically enable Rouge. If `source-highlighter` is unset, the Ruby file is still loaded, but syntax highlighting stays off.

Example:

```yaml
pdf:
  enabled: true
  attributes:
    source-highlighter: rouge
    rouge-style: github
    pdf-theme: ./themes/default-theme.yml
    toc: true
    sectnums: true
    chapter-signifier: false
```

With the built-in INTERLIS Rouge lexer, use the lexer tag or alias in your AsciiDoc source:

```adoc
[source,interlis]
----
MODEL Demo;
END Demo.
----
```

Admonitions in PDF can also be customized through `pdf.attributes`. This is useful if you want localized captions such as `Tipp` instead of `Tip`, or if you want a custom PDF theme for admonition styling:

```yaml
pdf:
  enabled: true
  attributes:
    pdf-theme: ./themes/default-theme.yml
    tip-caption: TIPP
    note-caption: Hinweis
```

Biblios also applies German PDF admonition captions as soft defaults when `site.default_language: de`. These defaults can still be overridden in the document itself or explicitly in `pdf.attributes`.

A ready-made sample theme is available at [examples/themes/admonitions-htmlish-theme.yml](examples/themes/admonitions-htmlish-theme.yml). It pushes PDF admonitions closer to the Biblios HTML look by using a card-like block, stronger label typography, and per-type icon colors.

Example:

```yaml
site:
  default_language: de

pdf:
  enabled: true
  attributes:
    pdf-theme: ./themes/admonitions-htmlish-theme.yml
    icons: font
    icon-set: fas
    tip-caption: TIPP
```

If you copy the sample theme into your docs repository, remember that `pdf-theme` is resolved relative to `biblios.yml`.

Current limitation: plain Asciidoctor PDF theming can style labels and icons per admonition type, but not the whole admonition block background/border per type. If you want `NOTE`, `TIP`, and `WARNING` to each get their own full card color in PDF, that requires an extended PDF converter rather than just a theme file.

#### `docx` – DOCX Output Settings

When `docx.enabled: true`, Biblios can write one DOCX per published component version into the corresponding version output directory.  
DOCX generation is only executed when the CLI build includes `--format docx` and one or more `--docx-version` filters.

| Key | Required | Description |
|-----|----------|-------------|
| `enabled` | No | Enable DOCX support. Default: `false` |
| `reference_doc` | No | Path to a `.docx` template with Word styles/page layout. Resolved relative to `biblios.yml`. |
| `features.title_page` | No | Add generated title page. Default: `false` |
| `features.toc` | No | Add Word TOC field. Default: `true` |
| `features.change_log` | No | Add placeholder section for changelog. Default: `false` |

For DOCX output, a titled image gets a numbered Word caption. To share one
caption across images, code or tables, use a titled open block with the
`figure` role and put the cross-reference ID on the group.

```asciidoc
.Comparison
[#comparison.figure]
--
image::before.svg[Before]

image::after.svg[After]
--

See <<comparison>>.
```

Local SVGs use their intrinsic width unless overridden and include a PNG
fallback. SVGs with clipping paths use only the PNG because some Office
readers ignore clipping and show hidden geometry. External
resources are disabled when generating previews. Keep linked files alongside
the exported document if readers need to follow relative file links.

A reference document can override these paragraph styles by Word style ID.

| AsciiDoc | Word style ID |
|---|---|
| `[discrete]` heading | `DiscreteHeading` |
| Paragraph with role `keypoint` or directly inside a `keypoint` block | `Keypoint` |
| Paragraph with role `small` inside a `keypoint` block | `KeypointSmall` |
| Other paragraph with role `small` | `Small` |
| Code callout explanation | `CodeCallout` |
| Figure caption | `Caption` |
| Cover version and optional author | `CoverVersion`, `CoverAuthor` |
| Contents heading and cached two-level entries | `ContentsTitle`, `TOC1`, `TOC2` |
| Figure image and code | `FigureImage`, `FigureCode` |
| Panel pair and optional full-width first panel | `FigurePanel`, `FigureLead` |
| Table cells | `TableHeader`, `TableBody` |
| Admonition text and warning headings | `AdmonitionBody`, `WarningTitle` |

The optional table styles are `DataTable`, `AdmonitionTable` and `WarningTable`.
A template with `FigurePanel` lays out groups of paragraphs containing one
inline image each in pairs. With an odd count, `FigureLead` controls the first
panel. Defining both TOC styles enables linked chapter and section titles
before the first field update. Page numbers are calculated by the editor.

#### `content.groups` – Documentation Groups

Optionally group the home-page cards and documentation dropdown using source IDs:

```yaml
content:
  groups:
    - title: Grundlagen
      sources: [glossar, datenintegration]
    - title: Entwicklung
      sources: [glossar, lokaler-stack, jenkins-dev]
  sources:
    # Existing source definitions with matching IDs
```

Groups and their documents follow the order above. Each home-page group has a
heading, a horizontal separator and its own responsive card grid. The dropdown
uses non-selectable group headings. A document can appear in multiple groups;
its URLs, generated content, search entries and exports are not duplicated.

Unassigned documents appear last under **Weitere**, in source order.
If `groups` is absent or `[]`, both the cards and dropdown remain ungrouped,
without headings, separators or **Weitere**.

Titles must be non-blank plain text. Unknown source IDs, empty groups, and
duplicate IDs within one group are configuration errors. Groups with no
available documents are omitted from the generated UI.

#### `content.sources` – Content Sources

Each entry defines a Git repository as a documentation source.

| Key | Required | Description |
|-----|----------|-------------|
| `id` | Yes | Single nonempty path segment used in URLs, excluding `.`, `..`, `/` and `\`. `site-assets` is reserved in every letter case. |
| `access_policy` | No | Policy name from `access.yml`; if omitted, the file's default applies. Unknown named policies fail the build. |
| `display_name` | Yes | Human-readable name shown in the UI and switchers |
| `card_background_color` | No | CSS background color for this source's card on the global start page. Supports hex, RGB/RGBA, HSL/HSLA, and CSS color names. The default theme is used when omitted. |
| `url` | Yes | Git repository URL. Supports `https://`, `ssh://`, and `file://` protocols |
| `branches` | Yes | List of branches to publish as versions (see below) |
| `start_path` | No | Documentation root relative to the repository. Default: `.` |
| `default_version` | No | Preferred version in links and selectors. Defaults to the first available version; an unavailable value warns and falls back to that version. `/<id>/` remains a landing page. |
| `navigation.file` | No | Navigation file path relative to `start_path`. In `split`, referenced pages determine the build list; missing/invalid nav or a nav tree without page references falls back to recursive `.adoc` discovery. Ignored in `single_page`. |
| `start_page` | No | Start page filename relative to `start_path`. Default: `index.adoc`. In `split`, this becomes the version root route and is auto-added if the file exists but is missing from nav. In `single_page`, it does not choose the rendered source document. |
| `revnumber` | No | Controls Asciidoctor `revnumber` attribute. `true` uses `branches[].display_version`, string uses explicit value, `false`/unset sets nothing. |
| `render_mode` | No | Rendering mode. Allowed values: `split`, `single_page`. Default: `split` |
| `master_file` | Conditionally | Required when `render_mode: single_page`. Path to the AsciiDoc master file under `start_path` |
| `sidebar_toc_numbers` | No | Show chapter numbers in the single-page sidebar TOC. Allowed values: `off`, `on`. Default: `off`. Ignored when `ui.content_section_numbers: off`. |
| `pdf.enabled` | No | Override global PDF enablement for this source only. |
| `pdf.master_file` | No | Optional PDF-specific master file under `start_path`. Useful for `split` sources that need a dedicated PDF assembly document. |
| `pdf.requires` | No | Source-specific Ruby `.rb` files to load before PDF generation. These are appended to global `pdf.requires`, not replaced. |
| `pdf.attributes` | No | Source-specific PDF attribute overrides merged on top of global `pdf.attributes`. |
| `docx.enabled` | No | Override global DOCX enablement for this source only. |
| `docx.master_file` | No | Optional DOCX-specific master file under `start_path`. |
| `docx.reference_doc` | No | Source-specific `.docx` template override. |
| `docx.features.*` | No | Source-specific feature overrides (`title_page`, `toc`, `change_log`). |

For the practical interaction between `render_mode`, `nav.yml`, `start_page`, `master_file`, numbering, title lines, and `doctype`, see [docs/authoring-modes-and-navigation.md](docs/authoring-modes-and-navigation.md). A German translation is available at [docs/authoring-modes-and-navigation.de.md](docs/authoring-modes-and-navigation.de.md).

The optional `site.default_component` and `site.default_version` fields are parsed
but currently do not change routing; use source-level `default_version`.

For `render_mode: single_page`, chapter entries with `[unnumbered]` are hidden from the sidebar TOC by default.  
If you want an unnumbered chapter to be shown (for example appendices like `Anhang A - ...`), add role `[.appendix]` to that section:

```adoc
[unnumbered]
[.appendix]
== Anhang A - foo bar
```

#### `branches` – Published Versions

Each branch entry maps a Git branch to a published documentation version.

| Key | Required | Description |
|-----|----------|-------------|
| `name` | Yes | Git branch name (exact names only). Examples: `main`, `v1.x`, `v2.0` |
| `display_version` | No | Human-readable label shown in the version switcher. Defaults to the branch name |

## Syntax Highlighting

Biblios uses Prism by default (`ui.syntax_highlighting: prism`) and supports the bundled languages:

- `interlis`, `xml`/`html`/`svg` (via Prism `markup`), `java`, `javascript`, `typescript`, `css`, `ini`, `json`, `bash`, `sql`, `python`, `yaml`, `kotlin`, `go`, `c`, `cpp`, `groovy`, `gradle`

Example in AsciiDoc:

```adoc
[source,interlis]
----
MODEL Demo;
END Demo.
----
```

Add your own Prism language component:

```yaml
ui:
  syntax_highlighting: prism
  prism_custom_components:
    - ./highlighting/prism-customdsl.js
```

Custom component files must exist and end with `.js`.

## Navigation: `nav.yml`

Each documentation version must have a `nav.yml` file in its `start_path`. This file defines the sidebar navigation, breadcrumbs, and page ordering.

### Example

```yaml
items:
  - title: Introduction
    page: index.adoc
  - title: Getting Started
    page: installation.adoc
  - title: User Guide
    children:
      - title: Basic Usage
        page: usage.adoc
      - title: Configuration
        page: config.adoc
      - title: Advanced Topics
        children:
          - title: API Reference
            page: api.adoc
          - title: Internals
            page: internals.adoc
  - title: FAQ
    page: faq.adoc
```

### Structure

| Key | Required | Description |
|-----|----------|-------------|
| `items` | Yes | Top-level list of navigation entries |
| `title` | Yes | Display text for this navigation entry |
| `page` | Conditionally | Path to the `.adoc` file (relative to `start_path`). Required if no `children` |
| `children` | Conditionally | Nested sub-entries. Required if no `page` |

### Rules

- Each entry must have **either** `page` **or** `children` (or both)
- `page` paths are relative to the `start_path` in `biblios.yml`
- Nesting depth is unlimited
- Only `.adoc` files referenced in `nav.yml` are included in the navigation sidebar
- In current `split` builds with a valid `nav.yml` containing page references, Biblios builds the pages referenced in nav, plus `start_page` if it exists and is missing from nav

For a behavior-focused explanation of `nav.yml`, `split` fallback discovery, `single_page`, numbering, title lines, and `doctype`, see [docs/authoring-modes-and-navigation.md](docs/authoring-modes-and-navigation.md). A German translation is available at [docs/authoring-modes-and-navigation.de.md](docs/authoring-modes-and-navigation.de.md).

## URL Schema

Biblios uses a consistent URL schema:

```
/<component>/<version>/<page-path>/
```

### Examples

```
/mydocs/main/                     # Start page of mydocs, main version
/mydocs/main/guide/               # guide.adoc in mydocs main
/mydocs/v1.x/guide/               # guide.adoc in mydocs v1.x
/api/current/authentication/      # authentication.adoc in api, current version
```

### Component Landing Pages

Each component also has a landing page at `/<component>/index.html` that shows an overview of the documentation with all available versions.

### URL Characteristics

- URLs always end with `/` (directory-style, serves `index.html`)
- The version is always visible in the URL
- No redirects from `/<component>/` to `/<component>/<default-version>/`
- URLs are stable and cache-friendly

## Git Sources and Branch Versioning

### How It Works

1. On the first build, Biblios **clones** each configured Git repository into a local cache (`.thoth/cache/repos/<source-id>/`)
2. On subsequent builds, Biblios **fetches** updates instead of re-cloning
3. Biblios **checks out** each configured branch sequentially in the same cached repository working directory
4. The documentation is read and rendered from that checkout; no isolated Git worktree is created for each version

### Local Git Cache

The cache is stored at:
```
.thoth/cache/repos/<source-id>/
```

Benefits of caching:
- Subsequent builds are faster (fetch instead of clone)
- The cache is reused across sequential builds; do not run concurrent builds against the same mutable cache
- `serve` uses cached content except for local working-tree overrides, and does not watch the cache directly
- Override the cache root with the JVM property `-Dthoth.work.dir=/path/to/cache` before `-jar`

To clear the cache:
```bash
rm -rf .thoth/cache
```

### Branch Resolution

- Exact branch names are matched first (e.g., `main`, `v1.x`)
- If a branch does not exist, a warning is logged and the version is skipped
- Branch patterns (e.g., `release/*`) are not supported — use exact names

### Local Repositories

For testing or local documentation, you can use `file://` URLs:

```yaml
url: file:///home/user/my-docs-repo
```

The local repository must be a valid Git repository with at least one commit.

## `display_version`

The `display_version` field allows you to show a human-readable label instead of the raw branch name in the version switcher.

### Example

```yaml
branches:
  - name: main
    display_version: Latest
  - name: v1.x
    display_version: Version 1.x (Legacy)
  - name: v2.0
    display_version: 2.0 Stable
```

In the UI, users see "Latest", "Version 1.x (Legacy)", and "2.0 Stable" instead of `main`, `v1.x`, and `v2.0`.

If `display_version` is not specified, the branch name is used as-is.

## `revnumber`

`content.sources[].revnumber` sets the Asciidoctor `revnumber` attribute for all rendered outputs (HTML, PDF, DOCX) of that source.

### Behavior

- `true` → use the current branch `display_version`
- string → use the given string as-is
- `false` or not set → do not set `revnumber`

When a document already defines `:revnumber:`, the Biblios config value wins (config override).

## Content Assets

The HTML generator copies local relative images referenced by rendered pages and
content files referenced by registered web components. Generated PDF/DOCX files
are placed under their component/version. Merely putting an arbitrary attachment
in a source repository, or linking to it with `link:`, does not copy that file.
Publication packages contain the files produced by these generation steps, with
source ownership recorded in the manifest.

## HTML Customization

Biblios supports config-relative HTML overrides next to `biblios.yml`. Template overrides affect static HTML frames; they are not packaged as server templates. Asset overrides are also included in publication packages.

```text
project/
  biblios.yml
  assets/      # optional: copied to output/site-assets/
  templates/   # optional: FreeMarker template overrides
```

### Asset Overrides

Bundled assets are copied first, then `assets/` is copied recursively over them. Files in `assets/` therefore override bundled files with the same output path.

Examples:

| Input file | Output file | Effect |
|------------|-------------|--------|
| `assets/styles.css` | `site-assets/styles.css` | Replaces the default Biblios stylesheet |
| `assets/fonts/MyFont/MyFont.woff2` | `site-assets/fonts/MyFont/MyFont.woff2` | Adds a webfont file |
| `assets/custom.css` | `site-assets/custom.css` | Copies an extra stylesheet; it must still be linked from a template |

Common build and editor directories inside `assets/` are skipped (`.git`, `.hg`, `.svn`, `.idea`, `.vscode`, `node_modules`, `build`, `target`, `.gradle`), as is `.DS_Store`.

If `site.logo` is configured, that explicit logo is copied after asset overrides and wins over any `assets/site-logo.*` file.

### Web components

See [registration and publishing](../README.md#web-components). Custom layouts
should render a module script for each entry in `componentModules` on the page.

### Replacing the Default CSS

The simplest customization is replacing the default stylesheet:

```text
project/
  biblios.yml
  assets/
    styles.css
```

The generated HTML already links `site-assets/styles.css`, so no template override is needed.

### Custom Fonts

Example custom font in `assets/styles.css`:

```css
@font-face {
  font-family: "MyFont";
  src: url("./fonts/MyFont/MyFont.woff2") format("woff2");
}

:root {
  --font-body: "MyFont", sans-serif;
}
```

Font URLs in `styles.css` are relative to `site-assets/`, because the stylesheet is emitted as `site-assets/styles.css`.

The bundled Biblios stylesheet exposes font-related CSS variables such as `--font-body`, `--font-navbar`, `--font-sidebar-toc`, `--font-chapter-headings`, `--font-index-page`, `--font-breadcrumb`, and `--font-conum`.

### Template Overrides

`templates/` overrides bundled FreeMarker templates selectively; missing templates fall back to bundled defaults. Copy only the template you need to change.

Available bundled templates:

| Template | Purpose |
|----------|---------|
| `layout.ftl` | Shared HTML shell, `<head>`, stylesheet/script links, header, search form, sidebar layout |
| `index.ftl` | Global start page |
| `component.ftl` | Component landing page |
| `page.ftl` | Documentation content page |
| `search.ftl` | Search page |
| `sidebar-nav.ftl` | Recursive sidebar navigation rendering |

In a source checkout, the originals are under:

```text
thoth-biblios-core/src/main/resources/templates/
```

In a packaged JAR, they are classpath resources under `templates/`. You can inspect or extract them with:

```bash
jar tf thoth-biblios-<version>-all.jar | grep '^templates/'
jar xf thoth-biblios-<version>-all.jar templates/layout.ftl
```

Then copy the file into your project:

```text
project/
  biblios.yml
  templates/
    layout.ftl
```

Template overrides are full replacements, not partial patches. If you override `layout.ftl`, keep the `layout` macro signature compatible with the bundled version, because `index.ftl`, `component.ftl`, `page.ftl`, and `search.ftl` import and call it.

### Loading an Extra Stylesheet

To load an additional stylesheet without replacing `styles.css`, add the asset and override `layout.ftl`:

```text
project/
  biblios.yml
  assets/
    custom.css
  templates/
    layout.ftl
```

In `templates/layout.ftl`, add the extra `<link>` after the default stylesheet links:

```ftl
<link rel="stylesheet" href="${basePath}/site-assets/styles.css">
<link rel="stylesheet" href="${basePath}/site-assets/custom.css">
```

Use `${basePath}` for local site assets so links work from nested pages such as `/<component>/<version>/guide/`.

### Development Server

`thoth-biblios serve` watches `biblios.yml` plus config-relative `assets/` and `templates/`. Changes in `assets/` or `templates/` trigger a clean HTML rebuild without fetching Git content again.

### Compatibility Note

The template model is currently an implementation-level extension point. It is useful for site-specific customization, but template variables and macro signatures can change between Thoth versions. Prefer CSS overrides when possible, and template overrides only when CSS alone is not enough.

### Examples

```yaml
content:
  sources:
    - id: alpha
      display_name: Alpha Docs
      url: https://github.com/example/alpha.git
      revnumber: true
      branches:
        - name: main
          display_version: Latest

    - id: beta
      display_name: Beta API
      url: https://github.com/example/beta.git
      revnumber: "2026.05 LTS"
      branches:
        - name: main
          display_version: Current

    - id: gamma
      display_name: Gamma
      url: https://github.com/example/gamma.git
      revnumber: false
      branches:
        - name: main
```

## Global Search

Biblios provides a client-side search experience with:
- Header search field on all pages
- Search scope menu inside the search field. **All documents** searches across versions. **This edition** limits results to the current document and version.
- Dedicated search page at `/search/`
- Global `search-index.json` covering all sources and versions
- Lunr-based ranking in the browser

The search box treats input as plain text, including CLI options, pasted titles and
terms such as `C++`. Matching is case-insensitive. A full title
match ranks first. If the query contains uppercase letters, the same sequence
of words with matching capitalisation in a title or inline code ranks next,
followed by other title phrase matches. Lunr also indexes inline code in the
`inlineCode` field with the same weight as `content`. Each chapter contributes
only its own text. Code inside `<pre>` remains searchable through the full
text alone.
Internal fields such as `kind` and `sectionLevel` are excluded from
full-text search. Switching to global search retains the current edition for the
next query.

Multi-word searches prefer chapters containing every distinct search term.
If none do, partial matches are ranked by coverage. Otherwise, unless a
chapter already matches the phrase in the title or as a case-sensitive
inline code match, one partial result can enter at rank 2. The highest-scoring
chapter missing exactly one term must outscore every complete match and have
at least two distinct query terms in its title (one if there is only one
complete index entry). Only editions in the current scope and authorised
index can appear in this result.

For a single word of at least five letters, Lunr also searches the beginnings
of title words. For example, `Linien` finds `Linienzüge`. When this adds hits
to an existing list, the first result and everything through the last full-word
title or inline code match keep their positions. All matching title prefixes
follow, with single-word headings first (ignoring section numbers). Each
result keeps its earliest position in the merged list. A search with only
prefix matches retains Lunr's order. The same scope and access rules apply.

For a single word made up of lowercase letters, the search then checks for
the whole word in uppercase in inline code. If at least two distinct visible
results contain it and the first such result ranks fourth to tenth, it moves
to third place. Matching editions of a chapter count once. The first two
results and the relative order of all other results stay the same.

In **All documents**, matching editions of the same chapter share one result
when the component, path within the edition, anchor, title, page title, section
path, text and inline code agree. The title opens the highest-ranked match.
Each edition link opens its own chapter with the query and anchor intact.
Grouping uses only the hits returned for the current search. Pages without
chapter anchors and searches within **This edition** keep separate results.

On a static results page, the browser reuses the in-memory Lunr index until
the search scope changes. The authenticated portal requests a new filtered index
from `/api/search-index` for each search. See the [server documentation](../thoth-biblios-server/README.md).
If overriding the layout, support the `searchPage` macro argument and include
`navigation.js` on all pages and `lunr.min.js` and `search-core.js` before
`search.js` on search pages.

### Search Index Contents

Each entry in the search index contains:
- `component` – Source ID
- `version` – Branch/version name
- `displayVersion` – Human-readable version label
- `kind` – Entry type (`chapter` or `page`)
- `title` – Chapter title (or page title for fallback entries)
- `pageTitle` – Parent page title
- `sectionPath` – Hierarchical section path (for example `Einleitung > Status`)
- `sectionLevel` – Section depth (`1..4`, or `0` for page fallback entries)
- `route` – URL path to the chapter/page (chapter entries include `#anchor`)
- `content` – Indexed plain text for that chapter/page

Section entries are indexed up to `sect4`. Deeper sections are ignored for search indexing.

### Search Scope Parameters

The search UI uses query parameters:
- `q` – Search query
- `scope` – `global` (default) or `active`
- `component` – Required when `scope=active`
- `version` – Required when `scope=active`

When `scope=active`, search is restricted to the exact `component + version` combination.
If `scope=active` is provided without both `component` and `version`, Biblios falls back to `scope=global`.

### Search Index Location

```
<output-dir>/search-index.json
```

### Search Language Mode

Configure Lunr behavior in `biblios.yml`:

```yaml
ui:
  search_language_mode: multilingual_safe
```

Available modes:
- `multilingual_safe` (default): removes stemmer and stop-word filters for more robust DE/EN (or mixed-language) matching.
- `english_default`: uses Lunr's default English-oriented pipeline.

## CLI Commands

### `build`

Builds the documentation site from `biblios.yml`.

```bash
java -jar thoth-biblios-<version>-all.jar build \
  --config biblios.yml \
  --output build/site \
  --clean
```

| Option | Required | Description |
|--------|----------|-------------|
| `--config` | Yes | Path to `biblios.yml` configuration file |
| `--output` | No | Output directory relative to the working directory; overrides config-relative `output.dir`. Not allowed with `--package`. |
| `--clean` | No | Force `output.clean: true` for this invocation. Without it, the YAML setting applies. |
| `--use-local-working-tree` | No | Render the current configured branch of local sources directly, including uncommitted files. |
| `--access-config` | No | Access file relative to the working directory. Defaults to `access.yml` next to `biblios.yml`. |
| `--public-export` | No | Build only public sources. Cannot combine with `--package`. |
| `--package` | No | Produce only a private portal package with all sources. Path is relative to the working directory. Requires HTML; cannot combine with `--output` or `--public-export`. |
| `--format` | No | Output format(s): `html`, `pdf`, `docx` (comma-separated). Default: `html` |
| `--pdf-version` | No | Limit PDF generation to selected versions (`main`, `v1.x`, or `<component>/<version>`). Requires `--format` to include `pdf`. |
| `--docx-version` | No | Limit DOCX generation to selected versions (`main`, `v1.x`, or `<component>/<version>`). Requires `--format` to include `docx`. |

`--format docx` requires at least one `--docx-version`.

### `serve`

Runs the development server with auto-rebuild.

```bash
java -jar thoth-biblios-<version>-all.jar serve \
  --config biblios.yml \
  --output build/site \
  --port 8080
```

| Option | Required | Description |
|--------|----------|-------------|
| `--config` | Yes | Path to `biblios.yml` configuration file |
| `--output` | No | Output directory (overrides `output.dir` in config) |
| `--port` | No | HTTP server port. Default: `8080` |
| `--access-config` | No | Access file override; protected sources are rejected by `serve`. |
| `--use-local-working-tree` | No | For local sources (`file://` or local paths), render the currently checked-out branch directly from the local working tree |

`serve` is always HTML-only.

**Serve behavior:**
1. Performs an initial build
2. Starts an HTTP server serving the output directory
3. Watches `biblios.yml` for config changes → triggers full clean rebuild
4. Watches local content source paths only with `--use-local-working-tree`
5. Without `--use-local-working-tree`, local content watching is disabled
6. Local content changes trigger an incremental rebuild for the affected source only
7. Config changes still trigger a full rebuild to avoid stale output artifacts
8. Ignores `.git` metadata changes in watched local sources (prevents rebuild loops caused by internal Git updates)
9. Does not watch `.thoth/cache` directly
10. Runs `git fetch` only during the initial `serve` build; watch-triggered rebuilds use the cached repository without fetching
11. With `--use-local-working-tree`, local sources read the currently checked-out branch directly from the local repository path (uncommitted changes become visible immediately)
12. With `--use-local-working-tree`, additional configured branches of the same source still use the cached repository checkout
13. Remote updates are picked up after restarting `serve`
14. Why: avoids self-triggered rebuild loops where the build process modifies the same path that is being watched
15. Press `Ctrl+C` to stop

## Multi-Source Example

Here's a complete example with two content sources and multiple versions:

```yaml
site:
  title: Project Documentation
  url: https://docs.example.org
  default_language: en

output:
  dir: build/site
  clean: true

content:
  sources:
    - id: user-guide
      display_name: User Guide
      url: https://github.com/example/user-guide.git
      branches:
        - name: main
          display_version: Current
        - name: v2.x
          display_version: 2.x
        - name: v1.x
          display_version: 1.x (Legacy)
      start_path: docs
      default_version: main
      navigation:
        file: nav.yml

    - id: api-reference
      display_name: API Reference
      url: https://github.com/example/api-reference.git
      branches:
        - name: main
          display_version: Current
        - name: v3.x
          display_version: 3.x
      start_path: docs
      default_version: main
      navigation:
        file: nav.yml
```

This produces a portal with:
- Global start page listing "User Guide" and "API Reference"
- `/user-guide/main/`, `/user-guide/v2.x/`, `/user-guide/v1.x/`
- `/api-reference/main/`, `/api-reference/v3.x/`
- Doc switcher to jump between User Guide and API Reference
- Version switcher on each doc's pages

## Multi-Version Example

For a single repository with multiple branches:

```yaml
content:
  sources:
    - id: mylib
      display_name: My Library
      url: https://github.com/example/mylib-docs.git
      branches:
        - name: main
          display_version: Latest
        - name: stable
          display_version: Stable
        - name: v1.x
          display_version: 1.x Maintenance
      start_path: documentation
      default_version: main
      navigation:
        file: nav.yml
```

Each branch (`main`, `stable`, `v1.x`) is checked out sequentially in the cache and rendered as a separate version.

## Testing

### Run All Tests

```bash
# Unit tests
./gradlew :thoth-biblios:test

# Integration tests (full build pipeline with local Git repos)
./gradlew :thoth-biblios:integrationTest

# End-to-End tests (realistic user flows: build, HTML output, search, serve)
./gradlew :thoth-biblios:e2eTest

# Biblios tests, including shared configuration/navigation/access models
./gradlew :thoth-biblios-core:test :thoth-biblios:test :thoth-biblios:integrationTest :thoth-biblios:e2eTest
```

### Test Categories

| Category | Purpose | Examples |
|----------|---------|----------|
| **Unit Tests** | Shared config/navigation/routing in `thoth-biblios-core`; rendering and CLI in `thoth-biblios` | `BibliosConfigParserTest`, `NavParserTest`, `AsciidoctorRendererTest` |
| **Integration Tests** | Full build pipeline: Git fetching → catalog building → site generation | `BibliosIntegrationTest` |
| **E2E Tests** | Realistic end-to-end flows: multi-source, multi-version, HTML output verification, DevServer | `BibliosE2ETest` |

## Current Limitations

- Component roots show landing pages rather than redirecting to the default version.
- Versions use exact branch names; branch patterns and tag-based versions are unsupported.
- Search supports global and active-component/version scopes, but no arbitrary faceting.
- One HTML theme is bundled; CSS/assets and FreeMarker templates can be overridden.
- Biblios has no language variants per component. This is separate from multilingual Blog support.
- Access policies cover a whole source, including every version and download; chapter-level rights are unsupported.

## thoth-blog vs. thoth-biblios: Which Should I Use?

| Feature | thoth-blog | thoth-biblios |
|---------|-----------|---------------|
| **Purpose** | Blog / journal / news site | Documentation portal |
| **Content model** | Posts with author, date, tags, teaser | Documentation pages with navigation |
| **Input** | Single directory with `.adoc` files | Multiple Git repositories |
| **Versioning** | None (chronological) | Branch-based versions |
| **Navigation** | Archive, tags, homepage | `nav.yml` sidebar, breadcrumbs, prev/next |
| **Switchers** | Language/translation switcher when configured | Doc switcher + version switcher |
| **Search** | Client-side Lunr search | Header search + `/search/` page (Lunr + global index) |
| **Output** | Blog homepage, archive, tag pages, RSS per language | HTML, optional PDF/DOCX, or private portal package |
| **Config** | `thoth.properties` | `biblios.yml` |

**Use `thoth-blog` if:**
- You write blog posts, articles, or news
- You want chronological listing with tags and RSS feed
- You have a single content source (a directory)

**Use `thoth-biblios` if:**
- You write documentation for software projects
- You need multiple versions (e.g., v1.x, v2.x, latest)
- You have content spread across multiple Git repositories
- You want a portal that combines multiple documentations

## Troubleshooting

### "Branch not found" Warning

```
[warn] Branch 'v1.x' not found in mydocs, skipping
```

The configured branch does not exist in the Git repository. Check:
- The branch name is spelled correctly
- The branch has been pushed to the remote
- For local repos, the branch exists in the local repository

### "Navigation file not found" Warning

```
[warn] Navigation file not found: /path/to/docs/nav.yml
```

The `nav.yml` file is missing at the expected location. Check:
- The file is named correctly (matches `navigation.file` in `biblios.yml`)
- The file is in the `start_path` directory
- The `start_path` in `biblios.yml` is correct

### "Documentation root not found" Error

```
Documentation root not found: /path/to/work/docs
Check the 'start_path' configuration for source: mydocs
```

The `start_path` points to a directory that does not exist in the checked-out repository. Check:
- The path is relative to the repository root
- The directory exists in the checked-out branch

### "Failed to parse YAML" Error

```
Failed to parse YAML: while parsing a block mapping
```

The `biblios.yml` file has a YAML syntax error. Check:
- Indentation is consistent (use spaces, not tabs)
- Required fields are present (`site.title`, `content.sources`, etc.)
- List items under `sources:` are properly indented

### Git Repository Unreachable

```
Cloning repository: https://github.com/example/docs.git
```

If the clone fails:
- Check the URL is correct and accessible
- For private repos, ensure authentication is configured (SSH keys, credentials)
- For local repos, use `file:///absolute/path` format

### Clear Cache

If you suspect stale Git data:

```bash
rm -rf .thoth/cache
```

Then run the build again.

## Build the Project

```bash
# Build all modules (requires Java 17 and Java 25 toolchains)
./gradlew build

# Build Biblios only
./gradlew :thoth-biblios:build

# Run all tests
./gradlew test integrationTest e2eTest

# Create executable JAR
./gradlew :thoth-biblios:fatJar
```

The JAR is available at:
```
thoth-biblios/build/libs/thoth-biblios-<version>-all.jar
```

### One-shot builds from local working trees

`build --config biblios.local.yml --use-local-working-tree` renders local sources
from their currently checked-out branch, including uncommitted and untracked
content, then exits. Remote sources and other configured branches retain their
normal cached Git behavior. Without this option, `build` uses committed sources.
The option uses the same source resolution as `serve`; static export access
checks still apply. `build --help` lists the available options.
