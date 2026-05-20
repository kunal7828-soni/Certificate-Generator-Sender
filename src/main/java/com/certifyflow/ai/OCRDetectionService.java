package com.certifyflow.ai;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for detecting text zones and empty areas in an image using Tesseract OCR.
 */
public class OCRDetectionService {

    private final ITesseract tesseract;

    public OCRDetectionService() {
        tesseract = new Tesseract();
        // The path to tessdata must be provided. By default, expect it in the project root or system path.
        // tesseract.setDatapath("C:/Program Files/Tesseract-OCR/tessdata");
        tesseract.setLanguage("eng");
    }

    /**
     * Extracts all text from the image.
     */
    public String extractText(File imageFile) throws TesseractException {
        return tesseract.doOCR(imageFile);
    }

    /**
     * Suggests bounding boxes for potential text replacement areas.
     * In a real advanced scenario, this would use hOCR output or OpenCV to detect empty lines.
     * Here we simulate detecting placeholder patterns if they exist (e.g., [NAME]).
     *
     * @param imageFile The template image
     * @return List of suggested regions
     */
    public List<Rectangle> suggestTextCoordinates(File imageFile) throws TesseractException {
        List<Rectangle> suggestedZones = new ArrayList<>();
        
        try {
            java.awt.image.BufferedImage bi = javax.imageio.ImageIO.read(imageFile);
            if (bi == null) return suggestedZones;
            
            // 2 = RIL_BLOCK (Block of text/image/separator line)
            // 3 = RIL_TEXTLINE (Text line)
            List<Rectangle> regions = tesseract.getSegmentedRegions(bi, 3);
            
            if (regions != null) {
                for (Rectangle rect : regions) {
                    if (rect.width > 50 && rect.height > 15) {
                        suggestedZones.add(rect);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return suggestedZones;
    }

    public void setDatapath(String datapath) {
        tesseract.setDatapath(datapath);
    }
}
