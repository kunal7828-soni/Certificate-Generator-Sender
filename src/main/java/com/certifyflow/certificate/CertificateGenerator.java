package com.certifyflow.certificate;

import com.certifyflow.models.TextPlacement;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Generates certificates by overlaying text onto a template image.
 */
public class CertificateGenerator {

    /**
     * Generates a single certificate.
     *
     * @param templateFile The base template image (PNG/JPG).
     * @param outputFile   The output destination.
     * @param data         The data map corresponding to placeholders.
     * @param placements   The defined placements for the template.
     * @param format       The output format (e.g. "png" or "jpg").
     * @throws IOException If image reading/writing fails.
     */
    public void generateCertificate(File templateFile, File outputFile, Map<String, String> data, List<TextPlacement> placements, String format) throws IOException {
        BufferedImage image = ImageIO.read(templateFile);
        if (image == null) {
            throw new IOException("Could not read template file: " + templateFile.getAbsolutePath());
        }

        Graphics2D g2d = image.createGraphics();

        // Enable anti-aliasing for smooth text
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        for (TextPlacement placement : placements) {
            String text = data.getOrDefault(placement.getPlaceholder(), "");
            if (text.isEmpty()) continue;

            Font font = new Font(placement.getFontName(), Font.BOLD, placement.getFontSize());
            g2d.setFont(font);
            g2d.setColor(placement.getFontColor());

            FontMetrics metrics = g2d.getFontMetrics(font);
            int textWidth = metrics.stringWidth(text);

            // Auto-scale font if it exceeds the bounding box width
            if (placement.getWidth() > 0 && textWidth > placement.getWidth()) {
                int newFontSize = placement.getFontSize();
                while (textWidth > placement.getWidth() && newFontSize > 10) {
                    newFontSize--;
                    font = new Font(placement.getFontName(), Font.BOLD, newFontSize);
                    g2d.setFont(font);
                    metrics = g2d.getFontMetrics(font);
                    textWidth = metrics.stringWidth(text);
                }
            }

            // Alignment
            int x = placement.getX();
            if ("CENTER".equalsIgnoreCase(placement.getAlignment())) {
                x = x + (placement.getWidth() - textWidth) / 2;
            } else if ("RIGHT".equalsIgnoreCase(placement.getAlignment())) {
                x = x + (placement.getWidth() - textWidth);
            }

            // Draw text
            g2d.drawString(text, x, placement.getY());
        }

        g2d.dispose();

        // Write output
        if ("png".equalsIgnoreCase(format)) {
            ImageIO.write(image, "png", outputFile);
        } else {
            java.util.Iterator<javax.imageio.ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            if (writers.hasNext()) {
                javax.imageio.ImageWriter writer = writers.next();
                javax.imageio.stream.ImageOutputStream ios = ImageIO.createImageOutputStream(outputFile);
                writer.setOutput(ios);
                javax.imageio.ImageWriteParam param = writer.getDefaultWriteParam();
                if (param.canWriteCompressed()) {
                    param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                    param.setCompressionQuality(1.0f); // Max quality to prevent data loss
                }
                writer.write(null, new javax.imageio.IIOImage(image, null, null), param);
                ios.close();
                writer.dispose();
            } else {
                ImageIO.write(image, format, outputFile);
            }
        }
    }
}
