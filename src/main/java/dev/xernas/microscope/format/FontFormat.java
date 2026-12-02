package dev.xernas.microscope.format;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FontFormat {

    private final int size;
    private final int lineHeight;
    private final int baseLine;
    private final int scaleW, scaleH;
    private final Map<Character, Glyph> glyphs = new HashMap<>();

    public FontFormat(int size, int lineHeight, int baseLine, int scaleW, int scaleH, List<Glyph> glyphs) {
        this.size = size;
        this.lineHeight = lineHeight;
        this.baseLine = baseLine;
        this.scaleW = scaleW;
        this.scaleH = scaleH;
        for (Glyph glyph : glyphs) this.glyphs.put(glyph.character(), glyph);
    }

    public int getSize() {
        return size;
    }

    public int getLineHeight() {
        return lineHeight;
    }

    public int getBaseLine() {
        return baseLine;
    }

    public int getScaleH() {
        return scaleH;
    }

    public int getScaleW() {
        return scaleW;
    }

    public Glyph getGlyph(Character character) {
        return glyphs.get(character);
    }

    public Map<Character, Glyph> getGlyphs() {
        return glyphs;
    }

    public record Glyph(char character, int x, int y, int width, int height, int xOffset, int yOffset, int xAdvance) {

    }
}
