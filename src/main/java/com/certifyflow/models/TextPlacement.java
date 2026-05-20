package com.certifyflow.models;

import java.awt.Color;

public class TextPlacement {
    private String placeholder;
    private int x;
    private int y;
    private int width; // max width for bounding box
    private int fontSize;
    private String fontName;
    private Color fontColor;
    private String alignment; // "LEFT", "CENTER", "RIGHT"

    public TextPlacement(String placeholder, int x, int y, int width, int fontSize, String fontName, Color fontColor, String alignment) {
        this.placeholder = placeholder;
        this.x = x;
        this.y = y;
        this.width = width;
        this.fontSize = fontSize;
        this.fontName = fontName;
        this.fontColor = fontColor;
        this.alignment = alignment;
    }

    // Getters and Setters
    public String getPlaceholder() { return placeholder; }
    public void setPlaceholder(String placeholder) { this.placeholder = placeholder; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getFontSize() { return fontSize; }
    public void setFontSize(int fontSize) { this.fontSize = fontSize; }

    public String getFontName() { return fontName; }
    public void setFontName(String fontName) { this.fontName = fontName; }

    public Color getFontColor() { return fontColor; }
    public void setFontColor(Color fontColor) { this.fontColor = fontColor; }

    public String getAlignment() { return alignment; }
    public void setAlignment(String alignment) { this.alignment = alignment; }
}
