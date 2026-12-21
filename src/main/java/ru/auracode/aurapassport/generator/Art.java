package ru.auracode.aurapassport.generator;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class Art {
    private static final Map<String, Color> COLOR_CACHE = new HashMap<>();
    private static final Map<Character, String> BIG_FONT = new HashMap<>();
    private static final Map<Character, String[]> SMALL_FONT = new HashMap<>();

    static {
        putBig('А', "01110" + "10001" + "10001" + "11111" + "10001" + "10001" + "10001");
        putBig('Б', "11111" + "10000" + "10000" + "11110" + "10001" + "10001" + "11110");
        putBig('В', "11110" + "10001" + "10001" + "11110" + "10001" + "10001" + "11110");
        putBig('Г', "11111" + "10000" + "10000" + "10000" + "10000" + "10000" + "10000");
        putBig('Д', "01110" + "10010" + "10010" + "10010" + "10010" + "11111" + "10001");
        putBig('Е', "11111" + "10000" + "10000" + "11110" + "10000" + "10000" + "11111");
        putBig('Ё', "00100" + "00000" + "11111" + "10000" + "11110" + "10000" + "11111");
        putBig('Ж', "10101" + "10101" + "10101" + "11111" + "10101" + "10101" + "10101");
        putBig('З', "01110" + "10001" + "00001" + "00110" + "00001" + "10001" + "01110");
        putBig('И', "10001" + "10001" + "10011" + "10101" + "11001" + "10001" + "10001");
        putBig('Й', "00100" + "00000" + "10001" + "10011" + "10101" + "11001" + "10001");
        putBig('К', "10001" + "10010" + "10100" + "11000" + "10100" + "10010" + "10001");
        putBig('Л', "00111" + "01001" + "01001" + "01001" + "01001" + "01001" + "10001");
        putBig('М', "10001" + "11011" + "10101" + "10101" + "10001" + "10001" + "10001");
        putBig('Н', "10001" + "10001" + "10001" + "11111" + "10001" + "10001" + "10001");
        putBig('О', "01110" + "10001" + "10001" + "10001" + "10001" + "10001" + "01110");
        putBig('П', "11111" + "10001" + "10001" + "10001" + "10001" + "10001" + "10001");
        putBig('Р', "11110" + "10001" + "10001" + "11110" + "10000" + "10000" + "10000");
        putBig('С', "01111" + "10000" + "10000" + "10000" + "10000" + "10000" + "01111");
        putBig('Т', "11111" + "00100" + "00100" + "00100" + "00100" + "00100" + "00100");
        putBig('У', "10001" + "10001" + "10001" + "01110" + "00100" + "00100" + "00100");
        putBig('Ф', "00100" + "01110" + "10101" + "10101" + "01110" + "00100" + "00100");
        putBig('Х', "10001" + "10001" + "01010" + "00100" + "01010" + "10001" + "10001");
        putBig('Ц', "10001" + "10001" + "10001" + "10001" + "10001" + "11111" + "00001");
        putBig('Ч', "10001" + "10001" + "10001" + "01111" + "00001" + "00001" + "00001");
        putBig('Ш', "10101" + "10101" + "10101" + "10101" + "10101" + "10101" + "11111");
        putBig('Щ', "10101" + "10101" + "10101" + "10101" + "10101" + "11111" + "00001");
        putBig('Ъ', "11000" + "01000" + "01000" + "01110" + "01001" + "01001" + "01110");
        putBig('Ы', "10001" + "10001" + "10001" + "11001" + "10101" + "10101" + "11001");
        putBig('Ь', "10000" + "10000" + "10000" + "11110" + "10001" + "10001" + "11110");
        putBig('Э', "01110" + "10001" + "00001" + "00111" + "00001" + "10001" + "01110");
        putBig('Ю', "10010" + "10101" + "10101" + "11101" + "10101" + "10101" + "10010");
        putBig('Я', "01111" + "10001" + "10001" + "01111" + "00101" + "01001" + "10001");
        putBig('0', "01110" + "10001" + "10011" + "10101" + "11001" + "10001" + "01110");
        putBig('1', "00100" + "01100" + "00100" + "00100" + "00100" + "00100" + "01110");
        putBig('2', "01110" + "10001" + "00001" + "00110" + "01000" + "10000" + "11111");
        putBig('3', "11110" + "00001" + "00001" + "01110" + "00001" + "00001" + "11110");
        putBig('4', "00010" + "00110" + "01010" + "10010" + "11111" + "00010" + "00010");
        putBig('5', "11111" + "10000" + "11110" + "00001" + "00001" + "10001" + "01110");
        putBig('6', "00110" + "01000" + "10000" + "11110" + "10001" + "10001" + "01110");
        putBig('7', "11111" + "00001" + "00010" + "00100" + "01000" + "01000" + "01000");
        putBig('8', "01110" + "10001" + "10001" + "01110" + "10001" + "10001" + "01110");
        putBig('9', "01110" + "10001" + "10001" + "01111" + "00001" + "00010" + "01100");
        putBig(' ', "00000" + "00000" + "00000" + "00000" + "00000" + "00000" + "00000");
        putBig('-', "00000" + "00000" + "00000" + "11111" + "00000" + "00000" + "00000");
        putBig('.', "00000" + "00000" + "00000" + "00000" + "00000" + "00000" + "00100");

        putSmall('П', "11111", "10001", "10001", "10001", "10001", "10001", "10001");
        putSmall('А', "01110", "10001", "10001", "11111", "10001", "10001", "10001");
        putSmall('С', "01111", "10000", "10000", "10000", "10000", "10000", "01111");
        putSmall('О', "01110", "10001", "10001", "10001", "10001", "10001", "01110");
        putSmall('Р', "11110", "10001", "10001", "11110", "10000", "10000", "10000");
        putSmall('Т', "11111", "00100", "00100", "00100", "00100", "00100", "00100");
    }

    private Art() {
    }

    private static void putBig(char c, String rows) {
        BIG_FONT.put(c, rows);
    }

    private static void putSmall(char c, String... rows) {
        SMALL_FONT.put(c, rows);
    }

    static Color C(String hex) {
        Color cached = COLOR_CACHE.get(hex);
        if (cached != null) {
            return cached;
        }
        Color c = new Color(Integer.parseInt(hex, 16));
        COLOR_CACHE.put(hex, c);
        return c;
    }

    static void px(BufferedImage b, int x, int y, Color c) {
        if (x >= 0 && y >= 0 && x < b.getWidth() && y < b.getHeight()) {
            b.setRGB(x, y, c.getRGB());
        }
    }

    static void fill(BufferedImage b, int x1, int y1, int x2, int y2, Color c) {
        for (int y = y1; y <= y2; y++) {
            for (int x = x1; x <= x2; x++) {
                px(b, x, y, c);
            }
        }
    }

    static void hline(BufferedImage b, int x1, int x2, int y, Color c) {
        for (int x = x1; x <= x2; x++) {
            px(b, x, y, c);
        }
    }

    static void vline(BufferedImage b, int x, int y1, int y2, Color c) {
        for (int y = y1; y <= y2; y++) {
            px(b, x, y, c);
        }
    }

    static void borderRect(BufferedImage b, int x1, int y1, int x2, int y2, Color c, int thick) {
        for (int t = 0; t < thick; t++) {
            hline(b, x1 + t, x2 - t, y1 + t, c);
            hline(b, x1 + t, x2 - t, y2 - t, c);
            vline(b, x1 + t, y1 + t, y2 - t, c);
            vline(b, x2 - t, y1 + t, y2 - t, c);
        }
    }

    static void diamond(BufferedImage b, int x, int y, Color c) {
        px(b, x, y - 1, c);
        px(b, x - 1, y, c);
        px(b, x, y, c);
        px(b, x + 1, y, c);
        px(b, x, y + 1, c);
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    static Color lerp(Color a, Color b, double t) {
        return new Color(
                clamp((int) Math.rint(a.getRed() + (b.getRed() - a.getRed()) * t)),
                clamp((int) Math.rint(a.getGreen() + (b.getGreen() - a.getGreen()) * t)),
                clamp((int) Math.rint(a.getBlue() + (b.getBlue() - a.getBlue()) * t)));
    }

    static Color darken(Color c, double f) {
        return new Color(clamp((int) (c.getRed() * f)), clamp((int) (c.getGreen() * f)), clamp((int) (c.getBlue() * f)));
    }

    static String hexOf(Color c) {
        return String.format("%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    static BufferedImage newImage(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    static BufferedImage scale(BufferedImage src, int k) {
        BufferedImage big = newImage(src.getWidth() * k, src.getHeight() * k);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int c = src.getRGB(x, y);
                for (int dy = 0; dy < k; dy++) {
                    for (int dx = 0; dx < k; dx++) {
                        big.setRGB(x * k + dx, y * k + dy, c);
                    }
                }
            }
        }
        return big;
    }

    static void save(BufferedImage img, File file) {
        try {
            File parent = file.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(img, "png", file);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить " + file, e);
        }
    }

    static BufferedImage load(File file) {
        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + file, e);
        }
    }

    static void drawBig(BufferedImage b, int x, int y, String s, Color c, int gap) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            String g = BIG_FONT.get(ch);
            if (g != null) {
                for (int r = 0; r < 7; r++) {
                    for (int k = 0; k < 5; k++) {
                        if (g.charAt(r * 5 + k) == '1') {
                            px(b, cx + k, y + r, c);
                        }
                    }
                }
            }
            cx += 5 + gap;
        }
    }

    static int bigWidth(String s, int gap) {
        if (s.isEmpty()) {
            return 0;
        }
        return s.length() * 5 + (s.length() - 1) * gap;
    }

    static void drawText(BufferedImage b, int x, int y, String s, Color c, int gap) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String[] g = SMALL_FONT.get(s.charAt(i));
            if (g != null) {
                for (int r = 0; r < 7; r++) {
                    for (int k = 0; k < 5; k++) {
                        if (g[r].charAt(k) == '1') {
                            px(b, cx + k, y + r, c);
                        }
                    }
                }
            }
            cx += 5 + gap;
        }
    }

    static void drawFace(BufferedImage b, int ox, int oy) {
        Color skin = C("C8927A"), skinSh = C("B27A61"), hair = C("3A2A20"), eyeW = C("F5F5F5"), iris = C("3E6BB0"),
                brow = C("4A3426"), mouth = C("8B4A3F");
        fill(b, ox, oy, ox + 15, oy + 15, skin);
        fill(b, ox + 4, oy, ox + 11, oy, hair);
        fill(b, ox + 2, oy + 1, ox + 13, oy + 1, hair);
        fill(b, ox + 1, oy + 2, ox + 14, oy + 2, hair);
        fill(b, ox, oy + 3, ox + 15, oy + 3, hair);
        fill(b, ox, oy + 4, ox + 4, oy + 4, hair);
        fill(b, ox + 11, oy + 4, ox + 15, oy + 4, hair);
        fill(b, ox, oy + 5, ox + 2, oy + 5, hair);
        fill(b, ox + 13, oy + 5, ox + 15, oy + 5, hair);
        fill(b, ox, oy + 6, ox + 1, oy + 6, hair);
        fill(b, ox + 14, oy + 6, ox + 15, oy + 6, hair);
        fill(b, ox + 3, oy + 7, ox + 4, oy + 7, brow);
        fill(b, ox + 11, oy + 7, ox + 12, oy + 7, brow);
        px(b, ox + 3, oy + 8, eyeW);
        px(b, ox + 4, oy + 8, iris);
        px(b, ox + 11, oy + 8, iris);
        px(b, ox + 12, oy + 8, eyeW);
        fill(b, ox + 6, oy + 12, ox + 9, oy + 12, mouth);
        px(b, ox + 13, oy + 12, skinSh);
    }

    // ------------------------------------------------------------------ emblems

    private static boolean inPoly(double[] xs, double[] ys, double px, double py) {
        boolean inside = false;
        int n = xs.length;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            if (((ys[i] > py) != (ys[j] > py)) &&
                    (px < (xs[j] - xs[i]) * (py - ys[i]) / (ys[j] - ys[i]) + xs[i])) {
                inside = !inside;
            }
        }
        return inside;
    }

    private static void starInto(int[][] m, double cx, double cy, double rOut, double rIn, int val) {
        double[] xs = new double[10];
        double[] ys = new double[10];
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? rOut : rIn;
            double a = -Math.PI / 2.0 + i * Math.PI / 5.0;
            xs[i] = cx + Math.cos(a) * r;
            ys[i] = cy + Math.sin(a) * r;
        }
        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 26; x++) {
                if (inPoly(xs, ys, x + 0.5, y + 0.5)) {
                    m[x][y] = val;
                }
            }
        }
    }

    static int[][] emblemMask(String key) {
        int[][] m = new int[26][24];
        int x, y;
        double dx, dy, d;
        if (key.equals("star")) {
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    dx = x + 0.5 - 13;
                    dy = y + 0.5 - 12.5;
                    d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 11.4 && d <= 12.6) {
                        m[x][y] = 2;
                    }
                }
            }
            starInto(m, 13, 12.5, 11.2, 4.4, 1);
        } else if (key.equals("shield_star") || key.equals("shield_sword")) {
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    double yy = y + 0.5;
                    dx = Math.abs(x + 0.5 - 13);
                    double hw = -1;
                    if (yy >= 2 && yy <= 9) {
                        hw = 9.6;
                    } else if (yy > 9 && yy <= 22) {
                        hw = 9.6 * (1 - (yy - 9) / 13.0 * 0.92);
                    }
                    if (hw > 0 && dx <= hw) {
                        m[x][y] = 1;
                    }
                    if (hw > 2 && dx > hw - 2.4) {
                        m[x][y] = 2;
                    }
                }
            }
            if (key.equals("shield_star")) {
                starInto(m, 13, 11.0, 6.0, 2.5, 2);
            } else {
                for (y = 5; y <= 14; y++) {
                    m[12][y] = 2;
                    m[13][y] = 2;
                }
                for (x = 9; x <= 16; x++) {
                    m[x][15] = 2;
                    m[x][16] = 2;
                }
                for (y = 17; y <= 19; y++) {
                    m[12][y] = 2;
                    m[13][y] = 2;
                }
                m[11][15] = 0;
                m[14][15] = 0;
            }
        } else if (key.equals("swords")) {
            for (y = 2; y <= 19; y++) {
                double t = (y - 2) / 17.0;
                double xa = 4 + t * 18, xb = 22 - t * 18;
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - xa) <= 1.3 || Math.abs(x + 0.5 - xb) <= 1.3) {
                        m[x][y] = 1;
                    }
                }
            }
            for (x = 2; x <= 6; x++) {
                m[x][20] = 2;
            }
            for (x = 19; x <= 23; x++) {
                m[x][20] = 2;
            }
            m[3][21] = 2;
            m[4][21] = 2;
            m[21][21] = 2;
            m[22][21] = 2;
            starInto(m, 13, 11.5, 4.6, 1.9, 2);
        } else if (key.equals("scales")) {
            for (y = 4; y <= 21; y++) {
                m[12][y] = 1;
                m[13][y] = 1;
            }
            for (x = 6; x <= 19; x++) {
                m[x][21] = 1;
                m[x][22] = 1;
            }
            for (x = 3; x <= 22; x++) {
                m[x][4] = 1;
                m[x][5] = 1;
            }
            for (y = 6; y <= 10; y++) {
                m[5][y] = 2;
                m[20][y] = 2;
            }
            for (y = 11; y <= 15; y++) {
                double half = 4 - (y - 11) * 0.65;
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 5.5) <= half || Math.abs(x + 0.5 - 20.5) <= half) {
                        m[x][y] = 1;
                    }
                }
            }
            m[12][2] = 2;
            m[13][2] = 2;
            m[12][3] = 2;
            m[13][3] = 2;
            m[11][2] = 2;
            m[14][2] = 2;
        } else if (key.equals("wheel")) {
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    dx = x + 0.5 - 13;
                    dy = y + 0.5 - 12;
                    d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 9.0 && d <= 11.8) {
                        m[x][y] = 1;
                    }
                    if (d <= 3.2) {
                        m[x][y] = 2;
                    }
                    if (d > 3.2 && d < 9.0) {
                        if (Math.abs(dx) < 1.0 || Math.abs(dy) < 1.0 || Math.abs(Math.abs(dx) - Math.abs(dy)) < 1.0) {
                            m[x][y] = 1;
                        }
                    }
                }
            }
        } else if (key.equals("globe")) {
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    dx = x + 0.5 - 13;
                    dy = y + 0.5 - 12;
                    d = Math.sqrt(dx * dx + dy * dy);
                    if (d > 11.5) {
                        continue;
                    }
                    int v = 1;
                    if (Math.abs(dy) < 0.8 || Math.abs(dy - 5.5) < 0.8 || Math.abs(dy + 5.5) < 0.8) {
                        v = 2;
                    }
                    if (Math.abs(dx) < 0.8) {
                        v = 2;
                    }
                    double t = 1 - (dy * dy) / (11.5 * 11.5);
                    if (t > 0) {
                        double curve = 5.8 * Math.sqrt(t);
                        if (Math.abs(Math.abs(dx) - curve) < 0.9) {
                            v = 2;
                        }
                    }
                    m[x][y] = v;
                }
            }
        } else if (key.equals("book")) {
            for (y = 5; y <= 19; y++) {
                for (x = 2; x <= 23; x++) {
                    if (x >= 12 && x <= 13) {
                        continue;
                    }
                    m[x][y] = 1;
                }
            }
            for (y = 4; y <= 20; y++) {
                m[12][y] = 2;
                m[13][y] = 2;
            }
            for (x = 2; x <= 11; x++) {
                m[x][4] = 2;
                m[25 - x][4] = 2;
            }
            int[] lines = {8, 11, 14, 17};
            for (int line : lines) {
                for (x = 4; x <= 10; x++) {
                    m[x][line] = 2;
                    m[15 + (x - 4)][line] = 2;
                }
            }
        } else if (key.equals("flame")) {
            int[] fw = {0, 0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6, 7, 7, 7, 7, 6, 6, 5, 4, 3, 2, 1};
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 13) <= fw[y]) {
                        m[x][y] = 1;
                    }
                }
            }
            for (y = 10; y < 24; y++) {
                double w2 = fw[Math.max(0, y - 7)] * 0.52;
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 13) <= w2 && m[x][y] != 0) {
                        m[x][y] = 2;
                    }
                }
            }
        } else if (key.equals("spire")) {
            for (y = 8; y <= 12; y++) {
                double half = (y - 8) * 1.1 + 1.2;
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 13) <= half) {
                        m[x][y] = 1;
                    }
                }
            }
            for (y = 12; y <= 21; y++) {
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 13) <= 4.4) {
                        m[x][y] = 1;
                    }
                }
            }
            for (y = 21; y <= 23; y++) {
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 13) <= 9.5) {
                        m[x][y] = 1;
                    }
                }
            }
            for (y = 14; y <= 16; y++) {
                m[12][y] = 2;
                m[13][y] = 2;
            }
            for (y = 18; y <= 19; y++) {
                m[12][y] = 2;
                m[13][y] = 2;
            }
            starInto(m, 13, 4.5, 3.4, 1.4, 2);
        } else if (key.equals("caduceus")) {
            for (y = 2; y <= 22; y++) {
                m[12][y] = 1;
                m[13][y] = 1;
            }
            int[] spread = {4, 7, 9, 8, 6, 4};
            for (int i = 0; i < spread.length; i++) {
                int wy = 5 + i;
                for (x = 0; x < 26; x++) {
                    double a = Math.abs(x + 0.5 - 13);
                    if (a >= 2.0 && a <= spread[i] && a > spread[i] - 3.2) {
                        m[x][wy] = 2;
                    }
                }
            }
            for (y = 10; y <= 21; y++) {
                double xs = 13 + 3.4 * Math.sin((y - 10) * 0.85);
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - xs) <= 1.1) {
                        m[x][y] = 2;
                    }
                }
            }
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    dx = x + 0.5 - 13;
                    dy = y + 0.5 - 4;
                    d = Math.sqrt(dx * dx + dy * dy);
                    if (d <= 2.0) {
                        m[x][y] = 2;
                    }
                }
            }
        } else if (key.equals("columns")) {
            for (y = 2; y <= 8; y++) {
                double half = (y - 2) * 1.65 + 1.5;
                for (x = 0; x < 26; x++) {
                    if (Math.abs(x + 0.5 - 13) <= half) {
                        m[x][y] = 1;
                    }
                }
            }
            int[] centers = {6, 13, 20};
            for (int c : centers) {
                for (y = 9; y <= 21; y++) {
                    m[c - 1][y] = 1;
                    m[c][y] = 1;
                }
                for (y = 8; y <= 9; y++) {
                    m[c - 2][y] = 2;
                    m[c - 1][y] = 2;
                    m[c][y] = 2;
                    m[c + 1][y] = 2;
                }
                for (y = 20; y <= 21; y++) {
                    m[c - 2][y] = 2;
                    m[c - 1][y] = 2;
                    m[c][y] = 2;
                    m[c + 1][y] = 2;
                }
            }
            for (x = 2; x <= 23; x++) {
                m[x][22] = 1;
                m[x][23] = 1;
            }
        } else if (key.equals("eagle")) {
            int[][] spans = {
                    {0, 12, 13}, {1, 11, 14}, {2, 10, 11}, {2, 14, 15}, {3, 9, 11}, {3, 14, 16},
                    {4, 1, 3}, {4, 8, 11}, {4, 14, 17}, {4, 22, 24},
                    {5, 1, 5}, {5, 7, 11}, {5, 14, 18}, {5, 20, 24},
                    {6, 2, 7}, {6, 9, 11}, {6, 14, 16}, {6, 18, 23},
                    {7, 2, 23}, {8, 3, 22}, {9, 3, 22}, {10, 4, 21}, {11, 5, 20},
                    {12, 6, 9}, {12, 10, 15}, {12, 16, 19},
                    {13, 11, 14}, {14, 11, 14}, {15, 11, 14}, {16, 10, 15}, {17, 10, 15},
                    {18, 9, 16}, {19, 8, 17}, {20, 9, 16}, {21, 10, 15}, {22, 11, 14}, {23, 12, 13}
            };
            for (int[] span : spans) {
                for (x = Math.max(0, span[1]); x <= Math.min(25, span[2]); x++) {
                    m[x][span[0]] = 1;
                }
            }
            for (y = 10; y <= 14; y++) {
                for (x = 11; x <= 14; x++) {
                    if (y <= 13 || (x >= 12 && x <= 13)) {
                        m[x][y] = 2;
                    }
                }
            }
        } else {
            for (y = 0; y < 24; y++) {
                for (x = 0; x < 26; x++) {
                    dx = x + 0.5 - 13;
                    dy = y + 0.5 - 12;
                    d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 8.4 && d <= 11.6) {
                        m[x][y] = 2;
                    }
                    if ((Math.abs(dx) <= 2.2 && Math.abs(dy) <= 7.5) || (Math.abs(dy) <= 2.2 && Math.abs(dx) <= 7.5)) {
                        m[x][y] = 1;
                    }
                }
            }
        }
        return m;
    }

    static void blitEmblem(BufferedImage b, int ox, int oy, int w, int h, int[][] m, Color main, Color accent, Color dark, Color ink, boolean outline) {
        for (int ty = 0; ty < h; ty++) {
            for (int tx = 0; tx < w; tx++) {
                int sx = tx * 26 / w;
                int sy = ty * 24 / h;
                int v = m[sx][sy];
                if (v == 0) {
                    if (!outline) {
                        continue;
                    }
                    boolean near = false;
                    if (sx > 0 && m[sx - 1][sy] != 0) near = true;
                    if (sx < 25 && m[sx + 1][sy] != 0) near = true;
                    if (sy > 0 && m[sx][sy - 1] != 0) near = true;
                    if (sy < 23 && m[sx][sy + 1] != 0) near = true;
                    if (near) {
                        px(b, ox + tx, oy + ty, ink);
                    }
                    continue;
                }
                Color col;
                if (v == 2) {
                    col = accent;
                } else if (v == 3) {
                    col = dark;
                } else {
                    col = (sx < 13) ? main : lerp(main, dark, 0.25);
                }
                px(b, ox + tx, oy + ty, col);
            }
        }
    }

    // ------------------------------------------------------------------ sprite helper

    static final class Sprite {
        final boolean[][] m = new boolean[16][16];
        final Color[][] c = new Color[16][16];

        void set(int x, int y, Color col) {
            if (x < 0 || y < 0 || x >= 16 || y >= 16) {
                return;
            }
            m[x][y] = true;
            c[x][y] = col;
        }

        void fill(int x1, int y1, int x2, int y2, Color col) {
            for (int y = y1; y <= y2; y++) {
                for (int x = x1; x <= x2; x++) {
                    set(x, y, col);
                }
            }
        }

        void blit(BufferedImage cell) {
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    if (m[x][y]) {
                        px(cell, x + 1, y + 1, c[x][y]);
                    }
                }
            }
        }
    }

    static void line(Sprite s, int x1, int y1, int x2, int y2, Color c) {
        int dx = Math.abs(x2 - x1), sx = x1 < x2 ? 1 : -1;
        int dy = -Math.abs(y2 - y1), sy = y1 < y2 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            s.set(x1, y1, c);
            if (x1 == x2 && y1 == y2) {
                break;
            }
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x1 += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y1 += sy;
            }
        }
    }

    // ------------------------------------------------------------------ themes

    static final class DocTheme {
        String id, prefix, header, emblem;
        int frameStyle;
        String bgTop, bgBot, acc, accHi, accD, accLine, ink, jacket, jacketAcc;
        String cover, coverHi, coverD, coverDD, pages;
        String badgeBg, badgeHi;
        boolean mirror;
        boolean vertical;
    }

    private static DocTheme theme(String id, String prefix, String header, String emblem, int style,
                                  String bgTop, String bgBot, String acc, String accHi, String accD, String accLine,
                                  String jacket, String jacketAcc,
                                  String cover, String coverHi, String coverD, String coverDD, String pages,
                                  String badgeBg, String badgeHi) {
        DocTheme t = new DocTheme();
        t.id = id;
        t.prefix = prefix;
        t.header = header;
        t.emblem = emblem;
        t.frameStyle = style;
        t.bgTop = bgTop;
        t.bgBot = bgBot;
        t.acc = acc;
        t.accHi = accHi;
        t.accD = accD;
        t.accLine = accLine;
        t.ink = hexOf(darken(C(bgBot), 0.40));
        t.jacket = jacket;
        t.jacketAcc = jacketAcc;
        t.cover = cover;
        t.coverHi = coverHi;
        t.coverD = coverD;
        t.coverDD = coverDD;
        t.pages = pages;
        t.badgeBg = badgeBg;
        t.badgeHi = badgeHi;
        return t;
    }

    static List<DocTheme> docThemes() {
        List<DocTheme> l = new ArrayList<>();
        l.add(theme("military", "mil", "ВОЕННЫЙ БИЛЕТ", "star", 2,
                "2A3120", "171C12", "B8B27A", "D6D09A", "7E784C", "43402A",
                "4A5334", "C9A45C",
                "3E4A2F", "586842", "2A3320", "1B2214", "D6CFB8",
                "4A5334", "D6D09A"));
        l.add(theme("police", "pol", "ПОЛИЦИЯ", "shield_star", 0,
                "1B2A44", "0E1728", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1F2C44", "9C2B2B",
                "1E3352", "2C4A73", "122036", "0B1524", "D9D2C4",
                "8A2C2C", "E8CF96"));
        l.add(theme("fsb", "fsb", "ФСБ РОССИИ", "swords", 1,
                "20242E", "0E1016", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1A1D24", "6E1F24",
                "232833", "343B4A", "14171F", "0C0E13", "D4CFC2",
                "1A1D24", "E8CF96"));
        l.add(theme("fso", "fso", "ФСО РОССИИ", "spire", 1,
                "1F2C3C", "101822", "B9C2CE", "E3E9F2", "7C8794", "3E4652",
                "1D2A3A", "2A3A4E",
                "2A3A4E", "3D5470", "1A2533", "111823", "D6D4CC",
                "222E3E", "E3E9F2"));
        l.add(theme("prosecutor", "prc", "ПРОКУРАТУРА", "eagle", 0,
                "1A2740", "0D1626", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1B2333", "7A1F2A",
                "1B2C4A", "2B4468", "101B2E", "0A1220", "D9D2C4",
                "7A1F2A", "E8CF96"));
        l.add(theme("court", "crt", "СУД", "scales", 0,
                "2E1620", "180B12", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "2B1418", "8C3B42",
                "451C26", "5E2B38", "2B1018", "1B0A10", "D9CFC0",
                "6B2C32", "E8CF96"));
        l.add(theme("lawyer", "law", "АДВОКАТУРА", "book", 2,
                "1A2A22", "0E1812", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1A241E", "2F5D4A",
                "1E3328", "2C4A3B", "12201A", "0B1511", "D9D2C4",
                "2C4A3B", "E8CF96"));
        l.add(theme("driver", "drv", "ВОДИТЕЛЬСКОЕ", "wheel", 3,
                "1B3A5A", "0D2036", "6FB3E0", "9AD2F2", "3F7BA6", "234A66",
                "1A2C3E", "6FB3E0",
                "1F4E79", "2E6BA1", "123254", "0B2138", "DDE6EE",
                "2E6BA1", "9AD2F2"));
        l.add(theme("foreign", "fgn", "ЗАГРАНПАСПОРТ", "globe", 3,
                "1B2A4E", "0E1830", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1C2338", "8C3B42",
                "1D2E56", "2C4480", "101B36", "0A1226", "D9D2C4",
                "2C4480", "E8CF96"));
        l.add(theme("rosgvardia", "rgv", "РОСГВАРДИЯ", "shield_sword", 1,
                "242A34", "12161C", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "22262E", "5E6B7A",
                "2A2F38", "3D4552", "171A20", "0E1014", "D4CFC2",
                "3D4552", "E8CF96"));
        l.add(theme("mchs", "mch", "МЧС РОССИИ", "flame", 2,
                "1A2E48", "0D1928", "E8833A", "F2A568", "A3561F", "5A3115",
                "1D3550", "E8833A",
                "1C3350", "2B4C75", "102036", "0A1422", "D9D2C4",
                "A3561F", "F2A568"));
        l.add(theme("customs", "cus", "ТАМОЖНЯ", "caduceus", 2,
                "1B2B22", "0E1712", "C9B45C", "E8D896", "8A7A34", "4A432A",
                "1C2A22", "2F5D4A",
                "1F3329", "2D4A3C", "11201A", "0A1510", "D9D2C4",
                "2D4A3C", "E8D896"));
        l.add(theme("investigator", "sk", "СК РОССИИ", "shield_sword", 0,
                "1A2438", "0D1320", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1B2333", "7A1F2A",
                "1B2740", "2A3B5E", "101829", "0A0F1B", "D9D2C4",
                "2A3B5E", "E8CF96"));
        l.add(theme("fsin", "fsn", "ФСИН РОССИИ", "columns", 1,
                "232C38", "12181F", "B9C2CE", "E3E9F2", "7C8794", "3E4652",
                "202834", "2A3A4E",
                "26303E", "38465A", "151C26", "0C1118", "D4CFC2",
                "38465A", "E3E9F2"));
        l.add(theme("diploma", "dip", "ДИПЛОМ", "eagle", 0,
                "243B66", "12233F", "D9B96A", "F0DCA0", "9C7A3A", "5A4A2A",
                "1C2A44", "C9A45C",
                "1E3A6E", "2C4F8F", "132A52", "0A1B38", "D9D2C4",
                "1E3A6E", "F0DCA0"));
        l.add(theme("certificate", "atn", "АТТЕСТАТ", "book", 1,
                "1F3560", "101C34", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1B2333", "8C3B42",
                "213F73", "32589A", "142A4F", "0B1B36", "D9D2C4",
                "213F73", "E8CF96"));
        l.add(theme("workbook", "trk", "ТРУДОВАЯ", "columns", 0,
                "173042", "0C1A24", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "1C2A3A", "2F5D4A",
                "1C3A52", "2C5677", "0F2336", "08161F", "D6D2C4",
                "1C3A52", "E8CF96"));
        l.add(theme("medical", "med", "СПРАВКА", "cross", 3,
                "16302A", "0B1A17", "7FB89A", "B6DCC4", "4F7A62", "2A4638",
                "D9D6CE", "7FB89A",
                "1F4A3E", "2E6B59", "132E26", "0A1A15", "E2E4DC",
                "2E6B59", "B6DCC4"));
        l.add(theme("birth", "brt", "СВИДЕТЕЛЬСТВО", "eagle", 2,
                "2B2A48", "151528", "C9A45C", "E8CF96", "8A6B34", "4A4232",
                "6B8FC0", "D98BA5",
                "3B4E86", "5169AE", "222F55", "141D38", "E6E0EA",
                "6B4A8A", "E8CF96"));
        String[] mirrorIds = {"fso", "prosecutor", "court", "lawyer", "driver", "rosgvardia", "mchs", "customs", "fsin"};
        String[] verticalIds = {"diploma", "certificate", "workbook", "medical"};
        for (DocTheme th : l) {
            for (String mirrorId : mirrorIds) {
                if (th.id.equals(mirrorId)) {
                    th.mirror = true;
                }
            }
            for (String verticalId : verticalIds) {
                if (th.id.equals(verticalId)) {
                    th.vertical = true;
                }
            }
        }
        return l;
    }
}
