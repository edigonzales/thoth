package guru.interlis.thoth.biblios;

import guru.interlis.thoth.biblios.catalog.ComponentVersion;
import guru.interlis.thoth.biblios.catalog.DocComponent;
import guru.interlis.thoth.biblios.config.DocxFeaturesSection;
import guru.interlis.thoth.biblios.render.AsciidoctorRenderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class DocxContentTest {
    @TempDir Path folder;

    private DocxDocumentModel.DocumentModel normalize(String source) throws IOException {
        Path file = Files.writeString(folder.resolve("index.adoc"), source);
        try (var renderer = new AsciidoctorRenderer(true)) {
            return DocxAstNormalizer.normalize(renderer.loadDocument(file,
                AsciidoctorRenderer.RenderOptions.split(true, "de"), Map.of("lang", "de")), folder);
        }
    }

    private ZipFile export(String source) throws Exception {
        var version = new ComponentVersion("book", "v1", "v1", "main", "index.adoc", null, List.of());
        var component = new DocComponent("book", "Book", "v1", List.of(version));
        Path output = folder.resolve("book.docx");
        new Docx4jWriter(null, component, version, new DocxFeaturesSection(false, true, false))
            .write(normalize(source), output);
        return new ZipFile(output.toFile());
    }

    private Document xml(ZipFile zip, String name) throws Exception {
        try (var stream = zip.getInputStream(zip.getEntry(name))) {
            return DocumentBuilderFactory.newNSInstance().newDocumentBuilder().parse(stream);
        }
    }

    @Test
    void captionsSpanGroupedImagesAndCodeAndReferencesUseTheirNumbers() throws Exception {
        Files.writeString(folder.resolve("line.svg"), """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 100">
              <rect width="200" height="100" fill="blue"/>
            </svg>
            """);
        try (var zip = export("""
            = Book

            [[übersicht]]
            == Übersicht

            .Erste
            image::line.svg[Line]

            .Zweite
            [#pair.figure]
            --
            image::line.svg[Line]

            Text +
            image:line.svg[Line,120]
            --

            .Dritte
            [#source.figure]
            --
            [source]
            ----
            example <1>
            ----
            <1> Erklärung
            --

            Siehe <<pair>> und xref:source[xrefstyle=short] und <<übersicht>>.
            """)) {
            var doc = xml(zip, "word/document.xml");
            var runs = doc.getElementsByTagNameNS("*", "t");
            var content = new StringBuilder();
            for (int i = 0; i < runs.getLength(); i++) {
                content.append(runs.item(i).getTextContent());
            }
            String text = content.toString();
            assertTrue(text.contains("Abbildung 2. Zweite"), text);
            assertTrue(text.contains("Abbildung 3. Dritte"), text);
            assertTrue(text.contains("Siehe Abbildung 2 und Abbildung 3 und Kapitel 1"), text);
            assertTrue(text.contains("(1) Erklärung"), text);
            var fields = doc.getElementsByTagNameNS("*", "fldSimple");
            assertEquals(6, fields.getLength());
            var rels = xml(zip, "word/_rels/document.xml.rels").getElementsByTagNameNS("*", "Relationship");
            for (String tag : List.of("svgBlip", "blip")) {
                var refs = doc.getElementsByTagNameNS("*", tag);
                assertEquals(3, refs.getLength());
                for (int i = 0; i < refs.getLength(); i++) {
                    String id = refs.item(i).getAttributes().getNamedItem("r:embed").getNodeValue();
                    String target = null;
                    for (int j = 0; j < rels.getLength(); j++) {
                        var attrs = rels.item(j).getAttributes();
                        if (id.equals(attrs.getNamedItem("Id").getNodeValue())) {
                            target = attrs.getNamedItem("Target").getNodeValue();
                        }
                    }
                    assertNotNull(target);
                    assertTrue(target.endsWith(tag.equals("blip") ? ".png" : ".svg"));
                    assertNotNull(zip.getEntry("word/" + target));
                }
            }
            var sizes = doc.getElementsByTagNameNS("*", "extent");
            assertEquals(3, sizes.getLength());
            for (int i = 0; i < sizes.getLength(); i++) {
                var attrs = sizes.item(i).getAttributes();
                assertEquals(2 * Long.parseLong(attrs.getNamedItem("cy").getNodeValue()),
                    Long.parseLong(attrs.getNamedItem("cx").getNodeValue()), 1);
            }
        }
    }

    @Test
    void stylesAndEditableContentSurviveWithoutHtmlCss() throws Exception {
        try (var zip = export("""
            = Book

            ++++
            <style>.extra { color: red }</style>
            ++++

            [discrete]
            == Titel

            [.keypoint]
            ****
            Grundsatz

            [.small]
            Erklärung
            ****

            Siehe xref:sample[Code].

            [[sample]]
            --
            ----
            SELECT
            ----
            --

            NOTE: Merksatz

            |===
            a|
            Option::
            |Wert
            |===

            https://example.org[*Quelle*] und link:download.txt[Datei]
            """)) {
            var doc = xml(zip, "word/document.xml");
            String text = doc.getDocumentElement().getTextContent();
            assertFalse(text.contains(".extra"));
            for (String value : List.of("Titel", "Grundsatz", "Erklärung", "Merksatz", "Option", "Wert")) {
                assertTrue(text.contains(value), value);
            }
            assertEquals(2, doc.getElementsByTagNameNS("*", "tbl").getLength());
            assertTrue(doc.getElementsByTagNameNS("*", "hyperlink").item(1).getTextContent().contains("Quelle"));
            String anchor = doc.getElementsByTagNameNS("*", "hyperlink").item(0)
                .getAttributes().getNamedItem("w:anchor").getNodeValue();
            assertEquals("sample", anchor);
            var bookmarks = doc.getElementsByTagNameNS("*", "bookmarkStart");
            assertTrue(java.util.stream.IntStream.range(0, bookmarks.getLength()).anyMatch(i ->
                bookmarks.item(i).getAttributes().getNamedItem("w:name").getNodeValue().equals(anchor)));
            assertEquals(3, doc.getElementsByTagNameNS("*", "hyperlink").getLength());
            String styles = new String(zip.getInputStream(zip.getEntry("word/styles.xml")).readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8);
            for (String style : List.of("DiscreteHeading", "Keypoint", "KeypointSmall")) {
                assertTrue(styles.contains("w:styleId=\"" + style + "\""));
                var used = doc.getElementsByTagNameNS("*", "pStyle");
                assertTrue(java.util.stream.IntStream.range(0, used.getLength()).anyMatch(i ->
                    used.item(i).getAttributes().getNamedItem("w:val").getNodeValue().equals(style)), style);
            }
        }
    }

    @Test
    void unknownPassthroughReportsFileAndLine() {
        var error = assertThrows(IOException.class,
            () -> normalize("= Book\n\n++++\n<style></style><div>Content</div>\n++++\n"));
        assertTrue(error.getMessage().contains("index.adoc:3"), error.getMessage());
    }

    @Test
    void templateControlsCoverContentsAndPanelLayout() throws Exception {
        var template = org.docx4j.openpackaging.packages.WordprocessingMLPackage.createPackage();
        var styles = template.getMainDocumentPart().getStyleDefinitionsPart().getJaxbElement().getStyle();
        for (String name : List.of("CoverVersion", "CoverAuthor", "ContentsTitle", "TOC1", "TOC2",
                                    "FigurePanel", "FigureCode", "TableBody", "FigureImage")) {
            var style = new org.docx4j.wml.Style();
            style.setType("paragraph");
            style.setStyleId(name);
            styles.add(style);
        }
        Path reference = folder.resolve("reference.docx");
        template.save(reference.toFile());
        var raster = new java.awt.image.BufferedImage(192, 96, java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.imageio.ImageIO.write(raster, "png", folder.resolve("small.png").toFile());
        Files.writeString(folder.resolve("panel.svg"), """
            <svg xmlns="http://www.w3.org/2000/svg" width="80" height="40">
              <defs><clipPath id="area"><circle r="10" cx="10" cy="10"/></clipPath></defs>
              <rect width="80" height="40" clip-path="url(#area)"/>
            </svg>
            """);
        var model = normalize("""
            = Book
            Ada Example

            [[intro]]
            == Introduction

            .Small raster
            image::small.png[]

            .Panels
            [#panels.figure]
            --
            Left +
            image:panel.svg[Left]

            Right +
            image:panel.svg[Right]
            --

            .Code
            [#code.figure]
            --
            ----
            example
            ----
            --

            [options="header"]
            |===
            |Name |Value
            |One |Two
            |===
            """);
        var version = new ComponentVersion("book", "v1", "v1", "main", "index.adoc", null, List.of());
        var component = new DocComponent("book", "Book", "v1", List.of(version));
        Path output = folder.resolve("styled.docx");
        new Docx4jWriter(reference, component, version, new DocxFeaturesSection(true, true, false))
            .write(model, output);
        try (var zip = new ZipFile(output.toFile())) {
            var doc = xml(zip, "word/document.xml");
            assertTrue(doc.getDocumentElement().getTextContent().contains("Ada Example"));
            var used = doc.getElementsByTagNameNS("*", "pStyle");
            for (String name : List.of("CoverVersion", "CoverAuthor", "ContentsTitle", "TOC1",
                                        "FigurePanel", "FigureCode", "TableBody", "FigureImage")) {
                assertTrue(java.util.stream.IntStream.range(0, used.getLength()).anyMatch(i ->
                    used.item(i).getAttributes().getNamedItem("w:val").getNodeValue().equals(name)), name);
            }
            assertEquals(3, doc.getElementsByTagNameNS("*", "blip").getLength());
            var size = doc.getElementsByTagNameNS("*", "extent").item(0).getAttributes();
            assertEquals(144L * 12700, Long.parseLong(size.getNamedItem("cx").getNodeValue()));
            assertEquals(72L * 12700, Long.parseLong(size.getNamedItem("cy").getNodeValue()));
            assertEquals(0, doc.getElementsByTagNameNS("*", "svgBlip").getLength());
            assertEquals(1, doc.getElementsByTagNameNS("*", "cantSplit").getLength());
            assertEquals(1, doc.getElementsByTagNameNS("*", "tblHeader").getLength());
            assertEquals("intro", doc.getElementsByTagNameNS("*", "hyperlink").item(0)
                .getAttributes().getNamedItem("w:anchor").getNodeValue());
        }
    }
}
