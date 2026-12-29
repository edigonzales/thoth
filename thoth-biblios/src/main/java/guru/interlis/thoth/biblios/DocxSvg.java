package guru.interlis.thoth.biblios;

import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.parser.resources.ResourcePolicy;
import com.github.weisj.jsvg.view.ViewBox;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.docx4j.XmlUtils;
import org.docx4j.dml.CTOfficeArtExtension;
import org.docx4j.dml.CTOfficeArtExtensionList;
import org.docx4j.dml.wordprocessingDrawing.Inline;
import org.docx4j.openpackaging.contenttype.ContentType;
import org.docx4j.openpackaging.parts.PartName;
import org.docx4j.openpackaging.parts.WordprocessingML.BinaryPart;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.docx4j.openpackaging.parts.relationships.Namespaces;

final class DocxSvg {
    private DocxSvg() {}

    record Preview(byte[] png, double width) {}

    static Preview preview(Path path) throws IOException {
        var context = LoaderContext.builder().externalResourcePolicy(ResourcePolicy.DENY_ALL).build();
        try (var stream = Files.newInputStream(path)) {
            var svg = new SVGLoader().load(stream, path.toUri(), context);
            if (svg == null || !(svg.size().getWidth() > 0 && svg.size().getHeight() > 0)) {
                throw new IOException("Invalid SVG: " + path);
            }
            double scale = 1800 / Math.max(svg.size().getWidth(), svg.size().getHeight());
            int width = Math.max(1, (int) Math.round(svg.size().getWidth() * scale));
            int height = Math.max(1, (int) Math.round(svg.size().getHeight() * scale));
            var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            var graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                svg.render(null, graphics, new ViewBox(0, 0, width, height));
            } finally {
                graphics.dispose();
            }
            var output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);
            return new Preview(output.toByteArray(), svg.size().getWidth());
        }
    }

    // Office SVG extension. Older readers use the PNG in the parent blip.
    static void attach(MainDocumentPart document, Inline inline, Path path, int id) throws Exception {
        var part = new BinaryPart(new PartName("/word/media/vector-" + id + ".svg"));
        part.setContentType(new ContentType("image/svg+xml"));
        part.setRelationshipType(Namespaces.IMAGE);
        part.setBinaryData(Files.readAllBytes(path));
        var relationship = document.addTargetPart(part);
        var svg = XmlUtils.neww3cDomDocument().createElementNS(
            "http://schemas.microsoft.com/office/drawing/2016/SVG/main", "asvg:svgBlip");
        svg.setAttributeNS(Namespaces.RELATIONSHIPS, "r:embed", relationship.getId());
        var extension = new CTOfficeArtExtension();
        extension.setUri("{96DAC541-7B7A-43D3-8B79-37D633B846F1}");
        extension.setAny(svg);
        var extensions = new CTOfficeArtExtensionList();
        extensions.getExt().add(extension);
        inline.getGraphic().getGraphicData().getPic().getBlipFill().getBlip().setExtLst(extensions);
    }
}
