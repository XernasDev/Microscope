package dev.xernas.microscope.reader;

import dev.xernas.microscope.MicroscopeException;
import dev.xernas.microscope.format.FontFormat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class FontReader implements AutoCloseable {

    private final InputStream in;
    private final FontFormat format;

    public FontReader(InputStream in) throws IOException, MicroscopeException {
        this.in = in;
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));

        int size = 0;
        int lineHeight = 0;
        int baseLine = lineHeight;
        int scaleW = 0;
        int scaleH = 0;
        int charsSize = 0;

        List<FontFormat.Glyph> glyphList = new ArrayList<>();

        String line = reader.readLine();
        while (line != null) {
            FontLine fontLine = new FontLine(line);
            switch (fontLine.getType().toLowerCase()) {
                case "info" -> {
                    size = fontLine.getIntValue("size");
                }
                case "common" -> {
                    lineHeight = fontLine.getIntValue("lineHeight");
                    baseLine = fontLine.getIntValue("base");
                    scaleW = fontLine.getIntValue("scaleW");
                    scaleH = fontLine.getIntValue("scaleH");
                    int alphaChnl = fontLine.getIntValue("alphaChnl");
                    if (alphaChnl != 1) throw new MicroscopeException("Font information needs to be in alpha channel");
                }
                case "chars" -> {
                    charsSize = fontLine.getIntValue("count");
                }
                case "char" -> {
                    int charId = fontLine.getIntValue("id");
                    int x = fontLine.getIntValue("x");
                    int y = fontLine.getIntValue("y");
                    int width = fontLine.getIntValue("width");
                    int height = fontLine.getIntValue("height");
                    int xOffset = fontLine.getIntValue("xoffset");
                    int yOffset = fontLine.getIntValue("yoffset");
                    int xAdvance = fontLine.getIntValue("xadvance");
                    glyphList.add(new FontFormat.Glyph((char) charId, x, y, width, height, xOffset, yOffset, xAdvance));
                }
            }
            line = reader.readLine();
        }

        if (size == 0 || lineHeight == 0 || scaleW == 0 || scaleH == 0 || charsSize == 0 || charsSize != glyphList.size()) {
            throw new MicroscopeException("Incorrect font file format");
        }

        this.format = new FontFormat(size, lineHeight, baseLine, scaleW, scaleH, glyphList);
    }

    public FontFormat getFormat() {
        return format;
    }

    @Override
    public void close() throws Exception {
        in.close();
    }

    public static class FontLine {

        private final String type;
        private final Map<String, String> elements = new HashMap<>();

        public FontLine(String line) {
            String[] parts = line.split("\\s+");
            type = parts[0];

            for (int i = 1; i < parts.length; i++) {
                String part = parts[i];
                String[] keyValue = part.split("=");
                if (keyValue.length == 2) {
                    String key = keyValue[0];
                    String value = keyValue[1];
                    elements.put(key, value);
                }
            }
        }

        public String getType() {
            return type;
        }

        public String getValue(String name) {
            return elements.get(name);
        }

        public Integer getIntValue(String name) {
            return Integer.parseInt(getValue(name));
        }
    }
}
