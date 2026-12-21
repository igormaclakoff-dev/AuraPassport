package ru.auracode.aurapassport.generator;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class DocsArt {
    private DocsArt() {
    }

    // ------------------------------------------------------------------ base passport page

    static BufferedImage buildPage() {
        int W = 162, H = 90;
        BufferedImage b = Art.newImage(W, H);
        Color bgTop = Art.C("262A33"), bgBot = Art.C("171A20");
        for (int y = 0; y < H; y++) {
            Color row = Art.lerp(bgTop, bgBot, y / (double) (H - 1));
            for (int x = 0; x < W; x++) {
                Art.px(b, x, y, row);
            }
        }
        Color dot = Art.C("30353F");
        for (int y = 7; y < H - 6; y += 4) {
            for (int x = 7; x < W - 6; x += 4) {
                Art.px(b, x, y, dot);
            }
        }

        Color gold = Art.C("C9A45C"), goldB = Art.C("E8CF96"), goldD = Art.C("8A6B34"), goldLine = Art.C("4A4232");
        Color ivory = Art.C("EDE6D6");
        Color panel = Art.C("1B1F28"), panelLo = Art.C("12151C");
        Color burg = Art.C("8C3B42"), burgHi = Art.C("A8525A"), burgD = Art.C("6B2C32");

        Art.borderRect(b, 0, 0, W - 1, H - 1, Art.C("0D0F13"), 2);
        Art.borderRect(b, 2, 2, W - 3, H - 3, gold, 1);
        Art.borderRect(b, 4, 4, W - 5, H - 5, Art.C("3A342A"), 1);
        Art.fill(b, 2, 2, 10, 3, goldB);
        Art.fill(b, 2, 2, 3, 10, goldB);
        Art.fill(b, W - 11, 2, W - 3, 3, goldB);
        Art.fill(b, W - 4, 2, W - 3, 10, goldB);
        Art.fill(b, 2, H - 4, 10, H - 3, goldB);
        Art.fill(b, 2, H - 11, 3, H - 4, goldB);
        Art.fill(b, W - 11, H - 4, W - 3, H - 3, goldB);
        Art.fill(b, W - 4, H - 11, W - 3, H - 4, goldB);

        Art.fill(b, 5, 5, 156, 16, panelLo);
        Art.hline(b, 5, 156, 16, goldLine);
        Art.diamond(b, 13, 10, gold);
        Art.px(b, 13, 10, goldB);
        Art.drawText(b, 22, 7, "ПАСПОРТ", ivory, 1);
        Art.hline(b, 70, 126, 11, goldLine);
        Art.diamond(b, 128, 11, goldD);
        Art.fill(b, 135, 7, 151, 14, gold);
        Art.hline(b, 135, 151, 7, goldB);
        Art.vline(b, 135, 7, 14, goldB);
        Art.hline(b, 135, 151, 14, goldD);
        Art.vline(b, 151, 7, 14, goldD);
        Art.vline(b, 141, 9, 12, Art.C("6B4E1E"));
        Art.vline(b, 147, 9, 12, Art.C("6B4E1E"));
        Art.hline(b, 137, 149, 9, Art.C("6B4E1E"));
        Art.hline(b, 137, 149, 12, Art.C("6B4E1E"));

        Art.fill(b, 18, 18, 71, 71, panel);
        Art.borderRect(b, 18, 18, 71, 71, gold, 1);
        Art.fill(b, 18, 18, 27, 19, goldB);
        Art.fill(b, 18, 18, 19, 27, goldB);
        Art.fill(b, 62, 18, 71, 19, goldB);
        Art.fill(b, 70, 18, 71, 27, goldB);
        Art.fill(b, 18, 70, 27, 71, goldB);
        Art.fill(b, 18, 62, 19, 71, goldB);
        Art.fill(b, 62, 70, 71, 71, goldB);
        Art.fill(b, 70, 62, 71, 71, goldB);
        Art.borderRect(b, 24, 24, 65, 65, goldD, 1);

        for (int y = 26; y <= 63; y++) {
            for (int x = 26; x <= 63; x++) {
                double dx = x - 44.5, dy = y - 44.5;
                double d = Math.sqrt(dx * dx + dy * dy);
                Color col;
                if (d < 11.0) {
                    col = Art.C("3F5D73");
                } else if (d < 18.0) {
                    col = Art.C("314B5F");
                } else {
                    col = Art.C("22384A");
                }
                if ((y & 1) == 1) {
                    col = Art.darken(col, 0.94);
                }
                Art.px(b, x, y, col);
            }
        }
        Art.hline(b, 26, 63, 26, Art.C("0D0F13"));
        Art.vline(b, 26, 26, 63, Art.C("0D0F13"));
        Art.hline(b, 26, 63, 63, Art.C("7C9DB5"));
        Art.vline(b, 63, 26, 63, Art.C("7C9DB5"));

        Color jacket = Art.C("262A34"), jacketD = Art.C("181B22");
        int[][] jr = {{55, 40, 49}, {56, 38, 51}, {57, 36, 53}, {58, 34, 55}, {59, 32, 57}, {60, 31, 58}, {61, 29, 60}, {62, 28, 61}, {63, 28, 61}};
        for (int[] row : jr) {
            int y = row[0], x1 = row[1], x2 = row[2];
            Art.fill(b, x1, y, x2, y, jacket);
            Art.px(b, x1, y, gold);
            Art.px(b, x1 + 1, y, goldD);
            Art.px(b, x2, y, jacketD);
            Art.px(b, x2 - 1, y, jacketD);
        }
        Art.fill(b, 28, 63, 61, 63, jacketD);
        int[][] sr = {{54, 42, 47}, {55, 42, 47}, {56, 42, 47}, {57, 43, 46}, {58, 43, 46}, {59, 43, 46}, {60, 44, 45}, {61, 44, 45}, {62, 44, 45}, {63, 44, 45}};
        for (int[] row : sr) {
            Art.fill(b, row[1], row[0], row[2], row[0], Art.C("E8E1D2"));
            Art.px(b, row[2], row[0], Art.C("C7C0B1"));
        }
        Art.fill(b, 44, 54, 45, 60, burg);
        Art.vline(b, 44, 54, 60, burgHi);
        Art.vline(b, 45, 55, 60, burgD);
        Art.px(b, 44, 61, burg);
        Art.px(b, 45, 61, burgD);

        Art.hline(b, 35, 40, 35, goldB);
        Art.vline(b, 35, 35, 40, goldB);
        Art.hline(b, 49, 54, 35, goldB);
        Art.vline(b, 54, 35, 40, goldB);
        Art.hline(b, 35, 40, 54, goldB);
        Art.vline(b, 35, 49, 54, goldB);
        Art.hline(b, 49, 54, 54, goldB);
        Art.vline(b, 54, 49, 54, goldB);

        Art.fill(b, 8, 73, 68, 82, Art.C("101218"));
        Art.borderRect(b, 8, 73, 68, 82, goldD, 1);
        int bx = 11, idx = 0;
        int[] widths = {2, 1, 1, 2, 1, 2, 1, 1, 2, 1, 1, 2, 1, 1};
        boolean bar = true;
        for (int i = 0; i < widths.length && bx < 56; i++) {
            int w = widths[i];
            if (bar) {
                Art.fill(b, bx, 75, Math.min(55, bx + w - 1), 80, (idx % 3 == 0) ? gold : ivory);
            }
            bx += w;
            bar = !bar;
            idx++;
        }
        Art.fill(b, 60, 75, 63, 78, gold);
        Art.fill(b, 65, 75, 66, 80, goldLine);

        Art.fill(b, 88, 34, 145, 73, panel);
        Art.borderRect(b, 88, 34, 145, 73, goldD, 1);
        Art.fill(b, 88, 34, 91, 34, goldB);
        Art.fill(b, 88, 34, 88, 37, goldB);
        Art.fill(b, 142, 34, 145, 34, goldB);
        Art.fill(b, 145, 34, 145, 37, goldB);
        Art.fill(b, 88, 73, 91, 73, goldB);
        Art.fill(b, 88, 70, 88, 73, goldB);
        Art.fill(b, 142, 73, 145, 73, goldB);
        Art.fill(b, 145, 70, 145, 73, goldB);

        Art.diamond(b, 78, 26, goldD);
        Art.hline(b, 82, 121, 26, goldLine);
        Art.fill(b, 121, 25, 122, 27, goldD);

        Art.hline(b, 80, 150, 79, Art.C("3A342A"));
        Art.diamond(b, 115, 79, goldD);
        Art.px(b, 115, 79, gold);
        return b;
    }

    static void saveTiles(BufferedImage page, File outDir) {
        outDir.mkdirs();
        for (int i = 0; i < 45; i++) {
            int c = i % 9, r = i / 9;
            int x = 18 * c, y = 18 * r, w = 18, h = 18;
            if (i == 19) {
                w = 19;
            } else if (i == 21) {
                x = x - 1;
                w = 19;
            } else if (i == 11) {
                h = 19;
            } else if (i == 29) {
                y = y - 1;
                h = 19;
            }
            BufferedImage tile = page.getSubimage(x, y, w, h);
            BufferedImage copy = Art.newImage(w, h);
            copy.getGraphics().drawImage(tile, 0, 0, null);
            Art.save(copy, new File(outDir, "page_" + String.format("%02d", i) + ".png"));
        }
    }

    static void saveCover(File texItemDir, File docsDir) {
        texItemDir.mkdirs();
        BufferedImage b = Art.newImage(64, 64);
        Color navy = Art.C("4E1E26"), navyHi = Art.C("6B2B35"), navyD = Art.C("2E1015"), navyDD = Art.C("220C10");
        Color pages = Art.C("D9CFC0"), pagesSh = Art.C("B8AC98");
        Color cyan = Art.C("C9A45C"), cyanB = Art.C("E8CF96"), cyanD = Art.C("8A6B34");
        Color gold = Art.C("C9A45C"), goldB = Art.C("E8CF96"), goldD = Art.C("8A6B34"), ink = Art.C("0D0F13");

        Art.fill(b, 10, 8, 61, 62, pages);
        Art.vline(b, 60, 11, 60, pagesSh);
        Art.vline(b, 61, 12, 61, pagesSh);
        Art.hline(b, 13, 61, 61, pagesSh);
        Art.hline(b, 14, 61, 62, pagesSh);

        Art.fill(b, 4, 4, 58, 58, navy);
        Art.fill(b, 5, 3, 57, 3, navy);
        Art.fill(b, 6, 2, 56, 2, navy);
        Art.fill(b, 5, 59, 57, 59, navy);
        Art.fill(b, 6, 60, 56, 60, navy);
        Art.hline(b, 7, 55, 2, navyHi);
        Art.hline(b, 7, 55, 3, navyHi);
        Art.hline(b, 6, 56, 60, navyD);
        Art.vline(b, 58, 6, 58, navyD);
        Art.fill(b, 4, 6, 11, 58, navyDD);
        Art.vline(b, 12, 5, 58, Art.C("150609"));
        Art.vline(b, 13, 5, 58, Art.C("7A3540"));
        Art.hline(b, 5, 12, 3, navyHi);
        Art.hline(b, 6, 12, 59, navyD);

        Art.borderRect(b, 17, 8, 55, 56, cyan, 2);
        Art.fill(b, 17, 8, 22, 9, cyanB);
        Art.fill(b, 17, 8, 18, 13, cyanB);
        Art.fill(b, 50, 8, 55, 9, cyanB);
        Art.fill(b, 54, 8, 55, 13, cyanB);
        Art.fill(b, 17, 55, 22, 56, cyanB);
        Art.fill(b, 17, 51, 18, 56, cyanB);
        Art.fill(b, 50, 55, 55, 56, cyanB);
        Art.fill(b, 54, 51, 55, 56, cyanB);
        Art.fill(b, 17, 55, 55, 56, cyan);

        boolean[][] em = new boolean[26][24];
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
            for (int x = span[1]; x <= span[2]; x++) {
                em[x][span[0]] = true;
            }
        }
        int ox = 23, oy = 13;
        for (int y = -1; y <= 24; y++) {
            for (int x = -1; x <= 26; x++) {
                boolean inside = x >= 0 && y >= 0 && x < 26 && y < 24 && em[x][y];
                if (inside) {
                    continue;
                }
                boolean near = false;
                if (x - 1 >= 0 && y >= 0 && x - 1 < 26 && y < 24 && em[x - 1][y]) near = true;
                if (x + 1 >= 0 && y >= 0 && x + 1 < 26 && y < 24 && em[x + 1][y]) near = true;
                if (x >= 0 && y - 1 >= 0 && x < 26 && y - 1 < 24 && em[x][y - 1]) near = true;
                if (x >= 0 && y + 1 >= 0 && x < 26 && y + 1 < 24 && em[x][y + 1]) near = true;
                if (near) {
                    Art.px(b, ox + x, oy + y, ink);
                }
            }
        }
        for (int y = 0; y < 24; y++) {
            for (int x = 0; x < 26; x++) {
                if (!em[x][y]) {
                    continue;
                }
                Color col = gold;
                if (x <= 7) {
                    col = goldB;
                } else if (x >= 18) {
                    col = goldD;
                }
                if (y >= 18) {
                    col = (x < 13) ? gold : goldD;
                }
                Art.px(b, ox + x, oy + y, col);
            }
        }
        Color shield = Art.C("8E1B1B");
        Art.fill(b, ox + 11, oy + 10, ox + 14, oy + 13, shield);
        Art.fill(b, ox + 12, oy + 14, ox + 13, oy + 14, shield);
        Art.px(b, ox + 12, oy + 11, goldB);
        Art.px(b, ox + 13, oy + 11, goldB);
        Art.px(b, ox + 11, oy + 12, goldB);
        Art.px(b, ox + 12, oy + 12, goldB);
        Art.px(b, ox + 13, oy + 12, goldB);
        Art.px(b, ox + 14, oy + 12, goldB);

        Art.fill(b, 26, 43, 37, 52, gold);
        Art.hline(b, 26, 37, 43, goldB);
        Art.vline(b, 26, 43, 52, goldB);
        Art.hline(b, 26, 37, 52, Art.C("8A6413"));
        Art.vline(b, 37, 43, 52, Art.C("8A6413"));
        Art.vline(b, 30, 46, 49, Art.C("8A6413"));
        Art.vline(b, 33, 46, 49, Art.C("8A6413"));
        Art.hline(b, 28, 35, 46, Art.C("8A6413"));
        Art.hline(b, 28, 35, 49, Art.C("8A6413"));
        int[] pinx = {28, 31, 34, 36};
        for (int p : pinx) {
            Art.px(b, p, 42, gold);
            Art.px(b, p, 53, gold);
        }
        Art.fill(b, 26, 54, 28, 55, cyanB);
        Art.fill(b, 30, 54, 32, 55, cyan);
        Art.fill(b, 34, 54, 36, 55, cyanD);

        Art.save(b, new File(texItemDir, "passport.png"));
        if (docsDir != null) {
            Art.save(Art.scale(b, 6), new File(docsDir, "passport-cover-preview.png"));
        }
    }

    static void savePreview(BufferedImage page, File texItemDir, File docsDir) {
        BufferedImage p = Art.newImage(162, 90);
        p.getGraphics().drawImage(page.getSubimage(0, 0, 162, 90), 0, 0, null);
        int[] slots = {23, 24, 25, 32, 33, 34, 16};
        String[] names = {"icon_name", "icon_age", "icon_gender_m", "icon_number", "icon_issued", "icon_status", "icon_close"};
        for (int i = 0; i < slots.length; i++) {
            BufferedImage ic = Art.load(new File(texItemDir, names[i] + ".png"));
            int c = slots[i] % 9, r = slots[i] / 9;
            for (int y = 0; y < 18; y++) {
                for (int x = 0; x < 18; x++) {
                    Art.px(p, 18 * c + x, 18 * r + y, new Color(ic.getRGB(x, y), true));
                }
            }
        }
        Art.drawFace(p, 37, 37);
        if (docsDir != null) {
            Art.save(Art.scale(p, 4), new File(docsDir, "passport-gui-preview.png"));
        }
    }

    // ------------------------------------------------------------------ icons (base)

    static void makeIcon(File outDir, String name, Consumer<BufferedImage> draw) {
        BufferedImage b = Art.newImage(18, 18);
        Art.fill(b, 0, 0, 17, 17, Art.C("333846"));
        Art.fill(b, 1, 1, 16, 16, Art.C("1E222B"));
        Art.hline(b, 1, 16, 1, Art.C("2A2F3A"));
        Art.vline(b, 1, 1, 16, Art.C("2A2F3A"));
        Art.hline(b, 1, 16, 16, Art.C("14171E"));
        Art.vline(b, 16, 1, 16, Art.C("14171E"));
        Color gb = Art.C("E8CF96"), gd = Art.C("C9A45C");
        Art.px(b, 0, 0, gb);
        Art.px(b, 17, 0, gb);
        Art.px(b, 0, 17, gb);
        Art.px(b, 17, 17, gb);
        Art.px(b, 1, 0, gd);
        Art.px(b, 0, 1, gd);
        Art.px(b, 16, 0, gd);
        Art.px(b, 17, 1, gd);
        Art.px(b, 1, 17, gd);
        Art.px(b, 0, 16, gd);
        Art.px(b, 16, 17, gd);
        Art.px(b, 17, 16, gd);
        draw.accept(b);
        Art.save(b, new File(outDir, name + ".png"));
    }

    static void saveIcons(File outDir) {
        outDir.mkdirs();
        Color ivory = Art.C("EDE6D6"), ivoryHi = Art.C("F7F2E7"), ivorySh = Art.C("B8B1A1");
        Color gold = Art.C("C9A45C"), goldB = Art.C("E8CF96"), goldD = Art.C("8A6B34");

        makeIcon(outDir, "icon_name", b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(6, 2, 9, 2, ivory);
            s.fill(5, 3, 10, 4, ivory);
            s.fill(5, 5, 10, 5, ivory);
            s.fill(6, 6, 9, 6, ivory);
            s.fill(7, 7, 8, 7, ivorySh);
            s.fill(4, 8, 11, 8, ivory);
            s.fill(3, 9, 12, 9, ivory);
            s.fill(2, 10, 13, 13, ivory);
            s.set(6, 3, ivoryHi);
            s.set(7, 3, ivoryHi);
            s.set(5, 3, ivoryHi);
            s.set(5, 4, ivoryHi);
            s.set(10, 3, ivorySh);
            s.set(10, 4, ivorySh);
            s.set(10, 5, ivorySh);
            s.set(9, 6, ivorySh);
            s.set(11, 8, ivorySh);
            s.set(12, 9, ivorySh);
            s.fill(12, 10, 13, 13, ivorySh);
            s.set(3, 9, ivoryHi);
            s.set(2, 10, ivoryHi);
            s.set(3, 10, ivoryHi);
            s.set(4, 8, ivoryHi);
            s.blit(b);
        });

        makeIcon(outDir, "icon_age", b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(3, 0, 12, 0, goldB);
            s.fill(3, 1, 12, 1, gold);
            s.fill(4, 2, 11, 2, ivory);
            Art.line(s, 4, 2, 7, 7, ivory);
            Art.line(s, 11, 2, 8, 7, ivory);
            Art.line(s, 7, 8, 4, 13, ivory);
            Art.line(s, 8, 8, 11, 13, ivory);
            s.fill(4, 13, 11, 13, ivory);
            s.fill(6, 3, 9, 3, goldB);
            s.fill(6, 4, 9, 4, gold);
            s.fill(7, 5, 8, 5, goldB);
            s.fill(7, 6, 8, 6, gold);
            s.fill(7, 7, 8, 7, gold);
            s.fill(7, 9, 8, 9, gold);
            s.fill(7, 10, 8, 10, gold);
            s.fill(6, 11, 9, 11, gold);
            s.fill(5, 12, 10, 12, gold);
            s.fill(5, 12, 6, 12, goldB);
            s.fill(3, 14, 12, 14, gold);
            s.fill(3, 15, 12, 15, goldD);
            s.blit(b);
        });

        makeIcon(outDir, "icon_gender_m", b -> {
            Art.Sprite s = new Art.Sprite();
            Color baseC = Art.C("D8B36A"), hi = Art.C("EED9A6"), sh = Art.C("A07C3C");
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 5.5, dy = y - 10.5;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 2.5 && d <= 4.0) {
                        s.set(x, y, (dx < 0 && dy < 0) ? hi : ((dx > 0 && dy > 0) ? sh : baseC));
                    }
                }
            }
            for (int i = 0; i <= 3; i++) {
                s.set(8 + i, 8 - i, baseC);
                s.set(9 + i, 8 - i, baseC);
            }
            s.set(8, 8, hi);
            s.set(9, 7, hi);
            s.set(10, 6, hi);
            s.fill(10, 2, 13, 3, baseC);
            s.fill(12, 2, 13, 6, baseC);
            s.fill(10, 2, 12, 2, hi);
            s.set(13, 6, sh);
            s.set(11, 6, baseC);
            s.set(10, 5, baseC);
            s.set(12, 4, baseC);
            s.blit(b);
        });

        makeIcon(outDir, "icon_gender_f", b -> {
            Art.Sprite s = new Art.Sprite();
            Color baseC = Art.C("CE8E86"), hi = Art.C("E7B7B0"), sh = Art.C("9C5F58");
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 7.5, dy = y - 5.0;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 2.5 && d <= 4.0) {
                        s.set(x, y, (dx < 0 && dy < 0) ? hi : ((dx > 0 && dy > 0) ? sh : baseC));
                    }
                }
            }
            s.fill(7, 9, 8, 14, baseC);
            s.set(7, 9, hi);
            s.set(7, 10, hi);
            s.set(8, 14, sh);
            s.fill(4, 11, 11, 12, baseC);
            s.set(4, 11, hi);
            s.set(5, 11, hi);
            s.set(11, 12, sh);
            s.blit(b);
        });

        makeIcon(outDir, "icon_number", b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(2, 2, 2, 13, goldB);
            s.fill(13, 2, 13, 13, goldB);
            s.fill(4, 3, 5, 12, ivory);
            s.fill(7, 3, 7, 12, gold);
            s.fill(9, 3, 10, 12, ivory);
            s.fill(12, 3, 12, 12, gold);
            s.blit(b);
        });

        makeIcon(outDir, "icon_issued", b -> {
            Art.Sprite s = new Art.Sprite();
            Color gray = Art.C("8A8578"), body = Art.C("1E2430"), dots = Art.C("8F8A7C");
            s.fill(4, 0, 5, 2, gray);
            s.fill(10, 0, 11, 2, gray);
            s.fill(2, 2, 13, 4, gold);
            s.fill(2, 2, 13, 2, goldB);
            s.fill(2, 4, 13, 4, goldD);
            s.fill(2, 5, 13, 14, body);
            s.fill(2, 5, 13, 5, goldD);
            s.fill(2, 14, 13, 14, goldD);
            s.fill(2, 5, 2, 14, goldD);
            s.fill(13, 5, 13, 14, goldD);
            int[] gx = {4, 7, 10};
            int[] gy = {7, 10, 12};
            for (int x : gx) {
                for (int y : gy) {
                    s.set(x, y, dots);
                }
            }
            s.set(10, 7, goldB);
            s.set(7, 10, goldB);
            s.blit(b);
        });

        makeIcon(outDir, "icon_status", b -> {
            Art.Sprite s = new Art.Sprite();
            Color g = Art.C("6F9A72"), gHi = Art.C("8FB892"), gD = Art.C("4F7355");
            s.fill(3, 2, 12, 2, gHi);
            s.fill(3, 3, 12, 8, g);
            s.fill(4, 9, 11, 9, g);
            s.fill(5, 10, 10, 10, g);
            s.fill(6, 11, 9, 11, g);
            s.fill(7, 12, 8, 12, gD);
            s.fill(3, 3, 3, 8, gHi);
            s.fill(12, 3, 12, 8, gD);
            s.set(4, 9, gD);
            s.set(11, 9, gD);
            Color wh = Art.C("F3EDE1");
            int[][] chk = {{5, 8}, {6, 9}, {7, 10}, {8, 9}, {9, 8}, {10, 7}};
            for (int[] ch : chk) {
                s.set(ch[0], ch[1], wh);
                s.set(ch[0], ch[1] + 1, wh);
            }
            s.blit(b);
        });

        makeIcon(outDir, "icon_close", b -> {
            Art.Sprite s = new Art.Sprite();
            Color red = Art.C("B85C52"), redHi = Art.C("CF7A6E"), redD = Art.C("7E3A33");
            s.fill(3, 2, 12, 13, red);
            s.fill(2, 3, 13, 12, red);
            s.fill(3, 2, 12, 2, redHi);
            s.fill(3, 13, 12, 13, redD);
            s.set(2, 12, redD);
            s.set(13, 12, redD);
            Color wh = Art.C("F3EDE1");
            for (int i = 0; i <= 4; i++) {
                s.set(5 + i, 5 + i, wh);
                s.set(6 + i, 5 + i, wh);
                s.set(10 - i, 5 + i, wh);
                s.set(9 - i, 5 + i, wh);
            }
            s.blit(b);
        });
    }

    // ------------------------------------------------------------------ document pages

    static BufferedImage buildDocPage(Art.DocTheme t) {
        int W = 162, H = 90;
        boolean m = t.mirror;
        int pox = m ? 72 : 0;
        int box = m ? 85 : 0;
        BufferedImage b = Art.newImage(W, H);
        Color bgTop = Art.C(t.bgTop), bgBot = Art.C(t.bgBot);
        for (int y = 0; y < H; y++) {
            Color row = Art.lerp(bgTop, bgBot, y / (double) (H - 1));
            for (int x = 0; x < W; x++) {
                Art.px(b, x, y, row);
            }
        }
        Color dot = Art.lerp(bgTop, Art.C("FFFFFF"), 0.12);
        for (int y = 7; y < H - 6; y += 4) {
            for (int x = 7; x < W - 6; x += 4) {
                Art.px(b, x, y, dot);
            }
        }

        Color ink = Art.C(t.ink), acc = Art.C(t.acc), accHi = Art.C(t.accHi), accD = Art.C(t.accD), accLine = Art.C(t.accLine);
        Color ivory = Art.C("EDE6D6"), ivorySh = Art.C("C7C0B1");
        Color panel = Art.lerp(bgBot, Art.C("FFFFFF"), 0.06);
        Color panelLo = Art.darken(bgBot, 0.55);
        Color jacket = Art.C(t.jacket), jacketD = Art.darken(jacket, 0.66), tie = Art.C(t.jacketAcc);
        Color badge = Art.C(t.badgeBg), badgeHi = Art.C(t.badgeHi);

        Art.borderRect(b, 0, 0, W - 1, H - 1, ink, 2);
        if (t.frameStyle == 0) {
            Art.borderRect(b, 2, 2, W - 3, H - 3, acc, 1);
            Art.borderRect(b, 4, 4, W - 5, H - 5, accLine, 1);
            Art.fill(b, 2, 2, 10, 3, accHi);
            Art.fill(b, 2, 2, 3, 10, accHi);
            Art.fill(b, W - 11, 2, W - 3, 3, accHi);
            Art.fill(b, W - 4, 2, W - 3, 10, accHi);
            Art.fill(b, 2, H - 4, 10, H - 3, accHi);
            Art.fill(b, 2, H - 11, 3, H - 4, accHi);
            Art.fill(b, W - 11, H - 4, W - 3, H - 3, accHi);
            Art.fill(b, W - 4, H - 11, W - 3, H - 4, accHi);
        } else if (t.frameStyle == 1) {
            Art.borderRect(b, 2, 2, W - 3, H - 3, acc, 1);
            Art.borderRect(b, 5, 5, W - 6, H - 6, accD, 1);
            Art.fill(b, 2, 2, 6, 6, accHi);
            Art.fill(b, W - 7, 2, W - 3, 6, accHi);
            Art.fill(b, 2, H - 7, 6, H - 3, accHi);
            Art.fill(b, W - 7, H - 7, W - 3, H - 3, accHi);
            Art.px(b, 4, 4, ink);
            Art.px(b, W - 5, 4, ink);
            Art.px(b, 4, H - 5, ink);
            Art.px(b, W - 5, H - 5, ink);
        } else if (t.frameStyle == 2) {
            Art.borderRect(b, 2, 2, W - 3, H - 3, accHi, 1);
            Art.borderRect(b, 3, 3, W - 4, H - 4, accD, 1);
            for (int x = 8; x < W - 8; x += 8) {
                Art.diamond(b, x, H - 6, acc);
                Art.px(b, x, H - 6, accHi);
            }
        } else {
            Art.borderRect(b, 2, 2, W - 3, H - 3, acc, 1);
            Art.fill(b, 2, 2, 5, 5, accHi);
            Art.fill(b, W - 6, 2, W - 3, 5, accHi);
            Art.fill(b, 2, H - 6, 5, H - 3, accHi);
            Art.fill(b, W - 6, H - 6, W - 3, H - 3, accHi);
            for (int x = 12; x < W - 10; x += 6) {
                Art.px(b, x, 3, accD);
                Art.px(b, x, H - 4, accD);
            }
        }

        Art.fill(b, 5, 5, 156, 16, panelLo);
        Art.hline(b, 5, 156, 16, accLine);
        Art.diamond(b, 13, 10, acc);
        Art.px(b, 13, 10, accHi);
        Art.drawBig(b, 22, 7, t.header, ivory, 1);
        int hw = Art.bigWidth(t.header, 1);
        int lx = 22 + hw + 5;
        int rx = 129;
        if (rx > lx) {
            Art.hline(b, lx, rx, 11, accLine);
            Art.diamond(b, rx + 1, 11, accD);
        }
        Art.fill(b, 133, 5, 154, 16, badge);
        Art.borderRect(b, 133, 5, 154, 16, badgeHi, 1);
        Art.blitEmblem(b, 137, 6, 14, 10, Art.emblemMask(t.emblem), badgeHi, badgeHi, badgeHi, ink, false);

        Art.fill(b, 18 + pox, 18, 71 + pox, 71, panel);
        Art.borderRect(b, 18 + pox, 18, 71 + pox, 71, acc, 1);
        Art.fill(b, 18 + pox, 18, 27 + pox, 19, accHi);
        Art.fill(b, 18 + pox, 18, 19 + pox, 27, accHi);
        Art.fill(b, 62 + pox, 18, 71 + pox, 19, accHi);
        Art.fill(b, 70 + pox, 18, 71 + pox, 27, accHi);
        Art.fill(b, 18 + pox, 70, 27 + pox, 71, accHi);
        Art.fill(b, 18 + pox, 62, 19 + pox, 71, accHi);
        Art.fill(b, 62 + pox, 70, 71 + pox, 71, accHi);
        Art.fill(b, 70 + pox, 62, 71 + pox, 71, accHi);
        Art.borderRect(b, 24 + pox, 24, 65 + pox, 65, accD, 1);

        Color pb1 = Art.lerp(Art.C(t.cover), Art.C("FFFFFF"), 0.28);
        Color pb2 = Art.lerp(Art.C(t.cover), Art.C("FFFFFF"), 0.14);
        Color pb3 = Art.C(t.coverD);
        double pcx = 44.5 + pox;
        for (int y = 26; y <= 63; y++) {
            for (int x = 26 + pox; x <= 63 + pox; x++) {
                double dx = x - pcx, dy = y - 44.5;
                double d = Math.sqrt(dx * dx + dy * dy);
                Color col;
                if (d < 11.0) {
                    col = pb1;
                } else if (d < 18.0) {
                    col = pb2;
                } else {
                    col = pb3;
                }
                if ((y & 1) == 1) {
                    col = Art.darken(col, 0.94);
                }
                Art.px(b, x, y, col);
            }
        }
        Art.hline(b, 26 + pox, 63 + pox, 26, ink);
        Art.vline(b, 26 + pox, 26, 63, ink);
        Art.hline(b, 26 + pox, 63 + pox, 63, Art.lerp(pb1, Art.C("FFFFFF"), 0.25));
        Art.vline(b, 63 + pox, 26, 63, Art.lerp(pb1, Art.C("FFFFFF"), 0.25));

        int[][] jr = {{55, 40, 49}, {56, 38, 51}, {57, 36, 53}, {58, 34, 55}, {59, 32, 57}, {60, 31, 58}, {61, 29, 60}, {62, 28, 61}, {63, 28, 61}};
        for (int[] row : jr) {
            int y = row[0], x1 = row[1] + pox, x2 = row[2] + pox;
            Art.fill(b, x1, y, x2, y, jacket);
            Art.px(b, x1, y, acc);
            Art.px(b, x1 + 1, y, accD);
            Art.px(b, x2, y, jacketD);
            Art.px(b, x2 - 1, y, jacketD);
        }
        Art.fill(b, 28 + pox, 63, 61 + pox, 63, jacketD);
        int[][] sr = {{54, 42, 47}, {55, 42, 47}, {56, 42, 47}, {57, 43, 46}, {58, 43, 46}, {59, 43, 46}, {60, 44, 45}, {61, 44, 45}, {62, 44, 45}, {63, 44, 45}};
        for (int[] row : sr) {
            Art.fill(b, row[1] + pox, row[0], row[2] + pox, row[0], Art.C("E8E1D2"));
            Art.px(b, row[2] + pox, row[0], ivorySh);
        }
        Color tieHi = Art.lerp(tie, Art.C("FFFFFF"), 0.22), tieD = Art.darken(tie, 0.62);
        Art.fill(b, 44 + pox, 54, 45 + pox, 60, tie);
        Art.vline(b, 44 + pox, 54, 60, tieHi);
        Art.vline(b, 45 + pox, 55, 60, tieD);
        Art.px(b, 44 + pox, 61, tie);
        Art.px(b, 45 + pox, 61, tieD);

        Art.hline(b, 35 + pox, 40 + pox, 35, accHi);
        Art.vline(b, 35 + pox, 35, 40, accHi);
        Art.hline(b, 49 + pox, 54 + pox, 35, accHi);
        Art.vline(b, 54 + pox, 35, 40, accHi);
        Art.hline(b, 35 + pox, 40 + pox, 54, accHi);
        Art.vline(b, 35 + pox, 49, 54, accHi);
        Art.hline(b, 49 + pox, 54 + pox, 54, accHi);
        Art.vline(b, 54 + pox, 49, 54, accHi);

        Art.fill(b, 8 + box, 73, 68 + box, 82, Art.darken(panelLo, 0.7));
        Art.borderRect(b, 8 + box, 73, 68 + box, 82, accD, 1);
        int bx = 11 + box, idx = 0;
        int[] widths = {2, 1, 1, 2, 1, 2, 1, 1, 2, 1, 1, 2, 1, 1};
        boolean bar = true;
        for (int i = 0; i < widths.length && bx < 56 + box; i++) {
            int w = widths[i];
            if (bar) {
                Art.fill(b, bx, 75, Math.min(55 + box, bx + w - 1), 80, (idx % 3 == 0) ? acc : ivory);
            }
            bx += w;
            bar = !bar;
            idx++;
        }
        Art.fill(b, 60 + box, 75, 63 + box, 78, acc);
        Art.fill(b, 65 + box, 75, 66 + box, 80, accLine);

        int dx1 = m ? 16 : 88, dx2 = m ? 73 : 145;
        Art.fill(b, dx1, 34, dx2, 73, panel);
        Art.borderRect(b, dx1, 34, dx2, 73, accD, 1);
        Art.fill(b, dx1, 34, dx1 + 3, 34, accHi);
        Art.fill(b, dx1, 34, dx1, 37, accHi);
        Art.fill(b, dx2 - 3, 34, dx2, 34, accHi);
        Art.fill(b, dx2, 34, dx2, 37, accHi);
        Art.fill(b, dx1, 73, dx1 + 3, 73, accHi);
        Art.fill(b, dx1, 70, dx1, 73, accHi);
        Art.fill(b, dx2 - 3, 73, dx2, 73, accHi);
        Art.fill(b, dx2, 70, dx2, 73, accHi);

        if (m) {
            Art.diamond(b, 84, 26, accD);
            Art.hline(b, 41, 80, 26, accLine);
            Art.fill(b, 40, 25, 41, 27, accD);
            Art.hline(b, 12, 82, 79, accLine);
            Art.diamond(b, 47, 79, accD);
            Art.px(b, 47, 79, acc);
        } else {
            Art.diamond(b, 78, 26, accD);
            Art.hline(b, 82, 121, 26, accLine);
            Art.fill(b, 121, 25, 122, 27, accD);
            Art.hline(b, 80, 150, 79, accLine);
            Art.diamond(b, 115, 79, accD);
            Art.px(b, 115, 79, acc);
        }
        return b;
    }

    static void saveTilesP(BufferedImage page, File outDir, String prefix, int photoIndex) {
        outDir.mkdirs();
        for (int i = 0; i < 45; i++) {
            int c = i % 9, r = i / 9;
            int x = 18 * c, y = 18 * r, w = 18, h = 18;
            if (i == photoIndex - 1) {
                w = 19;
            } else if (i == photoIndex + 1) {
                x = x - 1;
                w = 19;
            } else if (i == photoIndex - 9) {
                h = 19;
            } else if (i == photoIndex + 9) {
                y = y - 1;
                h = 19;
            }
            BufferedImage copy = Art.newImage(w, h);
            copy.getGraphics().drawImage(page.getSubimage(x, y, w, h), 0, 0, null);
            Art.save(copy, new File(outDir, prefix + "page_" + String.format("%02d", i) + ".png"));
        }
    }

    static void makeIconP(File outDir, String file, Art.DocTheme t, Consumer<BufferedImage> draw) {
        BufferedImage b = Art.newImage(18, 18);
        Art.fill(b, 0, 0, 17, 17, Art.C(t.accD));
        Color panel = Art.lerp(Art.C(t.bgBot), Art.C("FFFFFF"), 0.07);
        Art.fill(b, 1, 1, 16, 16, panel);
        Art.hline(b, 1, 16, 1, Art.lerp(panel, Art.C(t.acc), 0.16));
        Art.vline(b, 1, 1, 16, Art.lerp(panel, Art.C(t.acc), 0.16));
        Art.hline(b, 1, 16, 16, Art.darken(panel, 0.62));
        Art.vline(b, 16, 1, 16, Art.darken(panel, 0.62));
        Color gb = Art.C(t.accHi), gd = Art.C(t.acc);
        Art.px(b, 0, 0, gb);
        Art.px(b, 17, 0, gb);
        Art.px(b, 0, 17, gb);
        Art.px(b, 17, 17, gb);
        Art.px(b, 1, 0, gd);
        Art.px(b, 0, 1, gd);
        Art.px(b, 16, 0, gd);
        Art.px(b, 17, 1, gd);
        Art.px(b, 1, 17, gd);
        Art.px(b, 0, 16, gd);
        Art.px(b, 16, 17, gd);
        Art.px(b, 17, 16, gd);
        draw.accept(b);
        Art.save(b, new File(outDir, file + ".png"));
    }

    static BufferedImage buildDocVerticalPageV2(Art.DocTheme t) {
        int W = 90, H = 108;
        BufferedImage b = Art.newImage(W, H);
        Color bgTop = Art.C(t.bgTop), bgBot = Art.C(t.bgBot);
        for (int y = 0; y < H; y++) {
            Color row = Art.lerp(bgTop, bgBot, y / (double) (H - 1));
            for (int x = 0; x < W; x++) {
                Art.px(b, x, y, row);
            }
        }
        Color dot = Art.lerp(bgTop, Art.C("FFFFFF"), 0.12);
        for (int y = 7; y < H - 6; y += 4) {
            for (int x = 7; x < W - 6; x += 4) {
                Art.px(b, x, y, dot);
            }
        }

        Color ink = Art.C(t.ink), acc = Art.C(t.acc), accHi = Art.C(t.accHi), accD = Art.C(t.accD), accLine = Art.C(t.accLine);
        Color ivory = Art.C("EDE6D6");
        Color panel = Art.lerp(bgBot, Art.C("FFFFFF"), 0.06);
        Color panelLo = Art.darken(bgBot, 0.55);
        Color badge = Art.C(t.badgeBg), badgeHi = Art.C(t.badgeHi);

        Art.borderRect(b, 0, 0, W - 1, H - 1, ink, 2);
        if (t.frameStyle == 0) {
            Art.borderRect(b, 2, 2, W - 3, H - 3, acc, 1);
            Art.borderRect(b, 4, 4, W - 5, H - 5, accLine, 1);
            Art.fill(b, 2, 2, 10, 3, accHi);
            Art.fill(b, 2, 2, 3, 10, accHi);
            Art.fill(b, W - 11, 2, W - 3, 3, accHi);
            Art.fill(b, W - 4, 2, W - 3, 10, accHi);
            Art.fill(b, 2, H - 4, 10, H - 3, accHi);
            Art.fill(b, 2, H - 11, 3, H - 4, accHi);
            Art.fill(b, W - 11, H - 4, W - 3, H - 3, accHi);
            Art.fill(b, W - 4, H - 11, W - 3, H - 4, accHi);
        } else if (t.frameStyle == 1) {
            Art.borderRect(b, 2, 2, W - 3, H - 3, acc, 1);
            Art.borderRect(b, 5, 5, W - 6, H - 6, accD, 1);
            Art.fill(b, 2, 2, 6, 6, accHi);
            Art.fill(b, W - 7, 2, W - 3, 6, accHi);
            Art.fill(b, 2, H - 7, 6, H - 3, accHi);
            Art.fill(b, W - 7, H - 7, W - 3, H - 3, accHi);
            Art.px(b, 4, 4, ink);
            Art.px(b, W - 5, 4, ink);
            Art.px(b, 4, H - 5, ink);
            Art.px(b, W - 5, H - 5, ink);
        } else if (t.frameStyle == 2) {
            Art.borderRect(b, 2, 2, W - 3, H - 3, accHi, 1);
            Art.borderRect(b, 3, 3, W - 4, H - 4, accD, 1);
            for (int x = 8; x < W - 8; x += 8) {
                Art.diamond(b, x, H - 6, acc);
                Art.px(b, x, H - 6, accHi);
            }
        } else {
            Art.borderRect(b, 2, 2, W - 3, H - 3, acc, 1);
            Art.fill(b, 2, 2, 5, 5, accHi);
            Art.fill(b, W - 6, 2, W - 3, 5, accHi);
            Art.fill(b, 2, H - 6, 5, H - 3, accHi);
            Art.fill(b, W - 6, H - 6, W - 3, H - 3, accHi);
            for (int x = 12; x < W - 10; x += 6) {
                Art.px(b, x, 3, accD);
                Art.px(b, x, H - 4, accD);
            }
        }

        Art.fill(b, 6, 5, 83, 17, panelLo);
        Art.hline(b, 6, 83, 17, accLine);
        Art.blitEmblem(b, 8, 6, 12, 9, Art.emblemMask(t.emblem), badgeHi, badgeHi, badgeHi, ink, false);
        Art.drawBig(b, 22, 8, t.header, ivory, 1);

        for (int y = 26; y <= 86; y += 10) {
            Art.diamond(b, 10, y, accD);
            Art.diamond(b, 79, y, accD);
        }

        Art.fill(b, 17, 17, 72, 89, panel);
        Art.borderRect(b, 17, 17, 72, 89, accD, 1);
        Art.fill(b, 17, 17, 20, 17, accHi);
        Art.fill(b, 17, 17, 17, 20, accHi);
        Art.fill(b, 69, 17, 72, 17, accHi);
        Art.fill(b, 72, 17, 72, 20, accHi);
        Art.fill(b, 17, 89, 20, 89, accHi);
        Art.fill(b, 17, 86, 17, 89, accHi);
        Art.fill(b, 69, 89, 72, 89, accHi);
        Art.fill(b, 72, 86, 72, 89, accHi);

        Art.fill(b, 18, 18, 35, 35, panelLo);
        Art.borderRect(b, 17, 17, 36, 36, acc, 1);
        Art.hline(b, 19, 34, 19, Art.lerp(panelLo, Art.C("FFFFFF"), 0.12));
        Art.vline(b, 19, 19, 34, Art.lerp(panelLo, Art.C("FFFFFF"), 0.12));
        Art.px(b, 17, 17, accHi);
        Art.px(b, 36, 17, accHi);
        Art.px(b, 17, 36, accHi);
        Art.px(b, 36, 36, accHi);

        Art.fill(b, 42, 21, 66, 32, badge);
        Art.borderRect(b, 42, 21, 66, 32, badgeHi, 1);
        Art.blitEmblem(b, 45, 22, 18, 10, Art.emblemMask(t.emblem), badgeHi, badgeHi, badgeHi, ink, false);

        Art.fill(b, 20, 76, 50, 85, Art.darken(panelLo, 0.7));
        Art.borderRect(b, 20, 76, 50, 85, accD, 1);
        int bx = 23, idx = 0;
        int[] widths = {2, 1, 1, 2, 1, 2, 1, 1, 2, 1, 1, 2, 1};
        boolean bar = true;
        for (int i = 0; i < widths.length && bx < 47; i++) {
            int w = widths[i];
            if (bar) {
                Art.fill(b, bx, 78, Math.min(46, bx + w - 1), 83, (idx % 3 == 0) ? acc : ivory);
            }
            bx += w;
            bar = !bar;
            idx++;
        }

        Art.hline(b, 26, 63, 95, accLine);
        Art.diamond(b, 45, 95, accD);
        Art.px(b, 45, 95, acc);
        for (int x = 30; x <= 60; x += 6) {
            Art.px(b, x, 99, accD);
        }
        return b;
    }

    static void saveTilesVP(BufferedImage page, File outDir, String prefix) {
        outDir.mkdirs();
        for (int i = 0; i < 30; i++) {
            int c = i % 5, r = i / 5;
            int x = 18 * c, y = 18 * r, w = 18, h = 18;
            if (i == 11) {
                w = 19;
            } else if (i == 13) {
                x = x - 1;
                w = 19;
            } else if (i == 7) {
                h = 19;
            } else if (i == 17) {
                y = y - 1;
                h = 19;
            }
            BufferedImage copy = Art.newImage(w, h);
            copy.getGraphics().drawImage(page.getSubimage(x, y, w, h), 0, 0, null);
            Art.save(copy, new File(outDir, prefix + "page_" + String.format("%02d", i) + ".png"));
        }
    }

    static void saveFiller(File texItemDir) {
        texItemDir.mkdirs();
        BufferedImage b = Art.newImage(18, 18);
        Art.fill(b, 0, 0, 17, 17, Art.C("1B1F28"));
        Art.fill(b, 1, 1, 16, 16, Art.C("171A20"));
        Art.hline(b, 1, 16, 1, Art.C("22262F"));
        Art.vline(b, 1, 1, 16, Art.C("22262F"));
        Art.hline(b, 1, 16, 16, Art.C("121419"));
        Art.vline(b, 16, 1, 16, Art.C("121419"));
        Art.px(b, 0, 0, Art.C("2A2F3A"));
        Art.px(b, 17, 0, Art.C("2A2F3A"));
        Art.px(b, 0, 17, Art.C("2A2F3A"));
        Art.px(b, 17, 17, Art.C("2A2F3A"));
        Art.save(b, new File(texItemDir, "filler.png"));
    }

    // ------------------------------------------------------------------ document icons

    static void saveDocIcons(Art.DocTheme t, File outDir) {
        outDir.mkdirs();
        String p = t.prefix + "_";
        Color ivory = Art.C("EDE6D6"), ivoryHi = Art.C("F7F2E7"), ivorySh = Art.C("B8B1A1");
        Color gold = Art.C(t.acc), goldB = Art.C(t.accHi), goldD = Art.C(t.accD);

        makeIconP(outDir, p + "icon_name", t, b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(6, 2, 9, 2, ivory);
            s.fill(5, 3, 10, 4, ivory);
            s.fill(5, 5, 10, 5, ivory);
            s.fill(6, 6, 9, 6, ivory);
            s.fill(7, 7, 8, 7, ivorySh);
            s.fill(4, 8, 11, 8, ivory);
            s.fill(3, 9, 12, 9, ivory);
            s.fill(2, 10, 13, 13, ivory);
            s.set(6, 3, ivoryHi);
            s.set(7, 3, ivoryHi);
            s.set(5, 3, ivoryHi);
            s.set(5, 4, ivoryHi);
            s.set(10, 3, ivorySh);
            s.set(10, 4, ivorySh);
            s.set(10, 5, ivorySh);
            s.set(9, 6, ivorySh);
            s.set(11, 8, ivorySh);
            s.set(12, 9, ivorySh);
            s.fill(12, 10, 13, 13, ivorySh);
            s.set(3, 9, ivoryHi);
            s.set(2, 10, ivoryHi);
            s.set(3, 10, ivoryHi);
            s.set(4, 8, ivoryHi);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_age", t, b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(3, 0, 12, 0, goldB);
            s.fill(3, 1, 12, 1, gold);
            s.fill(4, 2, 11, 2, ivory);
            Art.line(s, 4, 2, 7, 7, ivory);
            Art.line(s, 11, 2, 8, 7, ivory);
            Art.line(s, 7, 8, 4, 13, ivory);
            Art.line(s, 8, 8, 11, 13, ivory);
            s.fill(4, 13, 11, 13, ivory);
            s.fill(6, 3, 9, 3, goldB);
            s.fill(6, 4, 9, 4, gold);
            s.fill(7, 5, 8, 5, goldB);
            s.fill(7, 6, 8, 6, gold);
            s.fill(7, 7, 8, 7, gold);
            s.fill(7, 9, 8, 9, gold);
            s.fill(7, 10, 8, 10, gold);
            s.fill(6, 11, 9, 11, gold);
            s.fill(5, 12, 10, 12, gold);
            s.fill(5, 12, 6, 12, goldB);
            s.fill(3, 14, 12, 14, gold);
            s.fill(3, 15, 12, 15, goldD);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_gender_m", t, b -> {
            Art.Sprite s = new Art.Sprite();
            Color baseC = gold, hi = goldB, sh = goldD;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 5.5, dy = y - 10.5;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 2.5 && d <= 4.0) {
                        s.set(x, y, (dx < 0 && dy < 0) ? hi : ((dx > 0 && dy > 0) ? sh : baseC));
                    }
                }
            }
            for (int i = 0; i <= 3; i++) {
                s.set(8 + i, 8 - i, baseC);
                s.set(9 + i, 8 - i, baseC);
            }
            s.set(8, 8, hi);
            s.set(9, 7, hi);
            s.set(10, 6, hi);
            s.fill(10, 2, 13, 3, baseC);
            s.fill(12, 2, 13, 6, baseC);
            s.fill(10, 2, 12, 2, hi);
            s.set(13, 6, sh);
            s.set(11, 6, baseC);
            s.set(10, 5, baseC);
            s.set(12, 4, baseC);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_gender_f", t, b -> {
            Art.Sprite s = new Art.Sprite();
            Color baseC = Art.C("CE8E86"), hi = Art.C("E7B7B0"), sh = Art.C("9C5F58");
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 7.5, dy = y - 5.0;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 2.5 && d <= 4.0) {
                        s.set(x, y, (dx < 0 && dy < 0) ? hi : ((dx > 0 && dy > 0) ? sh : baseC));
                    }
                }
            }
            s.fill(7, 9, 8, 14, baseC);
            s.set(7, 9, hi);
            s.set(7, 10, hi);
            s.set(8, 14, sh);
            s.fill(4, 11, 11, 12, baseC);
            s.set(4, 11, hi);
            s.set(5, 11, hi);
            s.set(11, 12, sh);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_number", t, b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(2, 2, 2, 13, goldB);
            s.fill(13, 2, 13, 13, goldB);
            s.fill(4, 3, 5, 12, ivory);
            s.fill(7, 3, 7, 12, gold);
            s.fill(9, 3, 10, 12, ivory);
            s.fill(12, 3, 12, 12, gold);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_issued", t, b -> {
            Art.Sprite s = new Art.Sprite();
            Color gray = Art.C("8A8578"), body = Art.C("1E2430"), dots = Art.C("8F8A7C");
            s.fill(4, 0, 5, 2, gray);
            s.fill(10, 0, 11, 2, gray);
            s.fill(2, 2, 13, 4, gold);
            s.fill(2, 2, 13, 2, goldB);
            s.fill(2, 4, 13, 4, goldD);
            s.fill(2, 5, 13, 14, body);
            s.fill(2, 5, 13, 5, goldD);
            s.fill(2, 14, 13, 14, goldD);
            s.fill(2, 5, 2, 14, goldD);
            s.fill(13, 5, 13, 14, goldD);
            int[] gx = {4, 7, 10};
            int[] gy = {7, 10, 12};
            for (int x : gx) {
                for (int y : gy) {
                    s.set(x, y, dots);
                }
            }
            s.set(10, 7, goldB);
            s.set(7, 10, goldB);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_status", t, b -> {
            Art.Sprite s = new Art.Sprite();
            Color g = Art.C("6F9A72"), gHi = Art.C("8FB892"), gD = Art.C("4F7355");
            s.fill(3, 2, 12, 2, gHi);
            s.fill(3, 3, 12, 8, g);
            s.fill(4, 9, 11, 9, g);
            s.fill(5, 10, 10, 10, g);
            s.fill(6, 11, 9, 11, g);
            s.fill(7, 12, 8, 12, gD);
            s.fill(3, 3, 3, 8, gHi);
            s.fill(12, 3, 12, 8, gD);
            s.set(4, 9, gD);
            s.set(11, 9, gD);
            Color wh = Art.C("F3EDE1");
            int[][] chk = {{5, 8}, {6, 9}, {7, 10}, {8, 9}, {9, 8}, {10, 7}};
            for (int[] ch : chk) {
                s.set(ch[0], ch[1], wh);
                s.set(ch[0], ch[1] + 1, wh);
            }
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_close", t, b -> {
            Art.Sprite s = new Art.Sprite();
            Color red = Art.C("B85C52"), redHi = Art.C("CF7A6E"), redD = Art.C("7E3A33");
            s.fill(3, 2, 12, 13, red);
            s.fill(2, 3, 13, 12, red);
            s.fill(3, 2, 12, 2, redHi);
            s.fill(3, 13, 12, 13, redD);
            s.set(2, 12, redD);
            s.set(13, 12, redD);
            Color wh = Art.C("F3EDE1");
            for (int i = 0; i <= 4; i++) {
                s.set(5 + i, 5 + i, wh);
                s.set(6 + i, 5 + i, wh);
                s.set(10 - i, 5 + i, wh);
                s.set(9 - i, 5 + i, wh);
            }
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_rank", t, b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(4, 2, 11, 13, goldD);
            s.fill(5, 2, 10, 13, gold);
            s.fill(5, 2, 5, 13, goldB);
            s.fill(4, 2, 4, 13, goldB);
            s.fill(11, 2, 11, 13, goldD);
            s.fill(6, 2, 9, 2, goldB);
            s.fill(6, 13, 9, 13, goldD);
            Color star = Art.C("F7F2E7");
            int[] sy = {4, 7, 10};
            for (int y : sy) {
                s.set(7, y - 1, star);
                s.set(6, y, star);
                s.set(7, y, star);
                s.set(8, y, star);
                s.set(7, y + 1, star);
            }
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_position", t, b -> {
            Art.Sprite s = new Art.Sprite();
            s.fill(5, 3, 10, 3, goldD);
            s.fill(5, 3, 5, 5, goldD);
            s.fill(10, 3, 10, 5, goldD);
            s.fill(2, 6, 13, 13, gold);
            s.fill(2, 6, 13, 6, goldB);
            s.fill(2, 13, 13, 13, goldD);
            s.fill(13, 6, 13, 13, goldD);
            s.fill(7, 8, 8, 10, ivorySh);
            s.set(7, 8, ivory);
            s.set(8, 8, ivory);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_expiry", t, b -> {
            Art.Sprite s = new Art.Sprite();
            Color rim = gold, rimHi = goldB, rimD = goldD;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 7.5, dy = y - 8.0;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 5.0 && d <= 6.6) {
                        s.set(x, y, (dx + dy < 0) ? rimHi : ((dx + dy > 4) ? rimD : rim));
                    }
                }
            }
            s.fill(6, 0, 9, 1, goldD);
            s.fill(7, 1, 8, 2, rim);
            s.fill(7, 4, 8, 8, ivory);
            s.fill(7, 8, 11, 9, ivory);
            s.set(11, 9, ivorySh);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_organ", t, b -> {
            Art.Sprite s = new Art.Sprite();
            int[] rows = {1, 1, 2, 3, 4};
            for (int i = 0; i < rows.length; i++) {
                int y = 2 + i;
                for (int x = 7 - rows[i]; x <= 8 + rows[i]; x++) {
                    s.set(x, y, goldB);
                }
            }
            s.fill(2, 7, 13, 8, goldD);
            int[] cols = {3, 7, 11};
            for (int col : cols) {
                s.fill(col, 9, col + 1, 12, ivory);
                s.set(col + 1, 9, ivorySh);
                s.set(col + 1, 10, ivorySh);
            }
            s.fill(2, 13, 13, 13, gold);
            s.fill(2, 14, 13, 14, goldD);
            s.blit(b);
        });

        makeIconP(outDir, p + "icon_category", t, b -> {
            Art.Sprite s = new Art.Sprite();
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    double dx = x - 4.5, dy = y - 4.5;
                    double d = Math.sqrt(dx * dx + dy * dy);
                    if (d >= 2.0 && d <= 3.6) {
                        s.set(x, y, (dx + dy < 0) ? goldB : gold);
                    }
                }
            }
            for (int i = 0; i < 6; i++) {
                s.set(8 + i, 8 + i, gold);
                s.set(9 + i, 8 + i, goldD);
            }
            s.fill(12, 10, 13, 11, goldB);
            s.fill(13, 12, 14, 13, goldB);
            s.fill(9, 13, 10, 14, goldB);
            s.blit(b);
        });
    }

    static void saveDocCover(Art.DocTheme t, File texItemDir, File docsDir) {
        texItemDir.mkdirs();
        BufferedImage b = Art.newImage(64, 64);
        Color cov = Art.C(t.cover), covHi = Art.C(t.coverHi), covD = Art.C(t.coverD), covDD = Art.C(t.coverDD);
        Color pages = Art.C(t.pages), pagesSh = Art.darken(pages, 0.82);
        Color acc = Art.C(t.acc), accHi = Art.C(t.accHi), accD = Art.C(t.accD), ink = Art.C(t.ink);

        Art.fill(b, 10, 8, 61, 62, pages);
        Art.vline(b, 60, 11, 60, pagesSh);
        Art.vline(b, 61, 12, 61, pagesSh);
        Art.hline(b, 13, 61, 61, pagesSh);
        Art.hline(b, 14, 61, 62, pagesSh);

        Art.fill(b, 4, 4, 58, 58, cov);
        Art.fill(b, 5, 3, 57, 3, cov);
        Art.fill(b, 6, 2, 56, 2, cov);
        Art.fill(b, 5, 59, 57, 59, cov);
        Art.fill(b, 6, 60, 56, 60, cov);
        Art.hline(b, 7, 55, 2, covHi);
        Art.hline(b, 7, 55, 3, covHi);
        Art.hline(b, 6, 56, 60, covD);
        Art.vline(b, 58, 6, 58, covD);

        Art.fill(b, 4, 6, 11, 58, covDD);
        Art.vline(b, 12, 5, 58, Art.darken(covDD, 0.6));
        Art.vline(b, 13, 5, 58, covHi);
        Art.hline(b, 5, 12, 3, covHi);
        Art.hline(b, 6, 12, 59, covD);

        Art.borderRect(b, 17, 8, 55, 56, acc, 2);
        Art.fill(b, 17, 8, 22, 9, accHi);
        Art.fill(b, 17, 8, 18, 13, accHi);
        Art.fill(b, 50, 8, 55, 9, accHi);
        Art.fill(b, 54, 8, 55, 13, accHi);
        Art.fill(b, 17, 55, 22, 56, accHi);
        Art.fill(b, 17, 51, 18, 56, accHi);
        Art.fill(b, 50, 55, 55, 56, accHi);
        Art.fill(b, 54, 51, 55, 56, accHi);

        int[][] m = Art.emblemMask(t.emblem);
        Art.blitEmblem(b, 18, 11, 26, 24, m, acc, accHi, accD, ink, true);

        Art.fill(b, 24, 40, 48, 49, Art.C(t.badgeBg));
        Art.borderRect(b, 24, 40, 48, 49, accD, 1);
        Art.hline(b, 27, 45, 42, accHi);
        Art.hline(b, 27, 40, 44, acc);
        Art.hline(b, 27, 44, 46, accD);

        Art.fill(b, 48, 51, 52, 53, accHi);
        Art.px(b, 49, 52, ink);

        Art.save(b, new File(texItemDir, t.prefix + "_cover.png"));
        if (docsDir != null) {
            Art.save(Art.scale(b, 6), new File(docsDir, "doc-" + t.id + "-cover.png"));
        }
    }

    static String[] previewIcons(String id) {
        switch (id) {
            case "military": return new String[]{"rank", "position", "name", "number", "issued", "status"};
            case "police": return new String[]{"position", "rank", "name", "number", "issued", "expiry"};
            case "fsb": return new String[]{"name", "rank", "position", "number", "issued", "expiry"};
            case "fso": return new String[]{"position", "rank", "name", "number", "issued", "expiry"};
            case "prosecutor": return new String[]{"position", "rank", "name", "number", "issued", "expiry"};
            case "court": return new String[]{"position", "name", "number", "issued", "status"};
            case "lawyer": return new String[]{"position", "name", "number", "organ", "issued", "status"};
            case "driver": return new String[]{"name", "category", "number", "issued", "expiry", "status"};
            case "foreign": return new String[]{"name", "gender_m", "number", "issued", "expiry", "organ"};
            case "rosgvardia": return new String[]{"position", "rank", "name", "number", "issued", "expiry"};
            case "mchs": return new String[]{"rank", "position", "name", "number", "issued", "expiry"};
            case "customs": return new String[]{"name", "position", "rank", "number", "issued", "expiry"};
            case "investigator": return new String[]{"position", "name", "rank", "number", "issued", "expiry"};
            case "fsin": return new String[]{"rank", "position", "name", "number", "issued", "expiry"};
            case "diploma": return new String[]{"name", "position", "number", "issued", "status", "organ"};
            case "certificate": return new String[]{"name", "organ", "number", "issued", "status"};
            case "workbook": return new String[]{"name", "position", "organ", "number", "issued", "status"};
            case "medical": return new String[]{"name", "status", "number", "issued", "expiry", "organ"};
            case "birth": return new String[]{"name", "gender_m", "age", "number", "issued", "organ"};
            default: return new String[]{"name", "age", "gender_m", "number", "issued", "status"};
        }
    }

    static void putIcon(BufferedImage p, File texItemDir, String baseName, int x0, int y0) {
        File file = new File(texItemDir, baseName + ".png");
        if (!file.exists()) {
            return;
        }
        BufferedImage ic = Art.load(file);
        for (int y = 0; y < 18 && y < ic.getHeight(); y++) {
            for (int x = 0; x < 18 && x < ic.getWidth(); x++) {
                Art.px(p, x0 + x, y0 + y, new Color(ic.getRGB(x, y), true));
            }
        }
    }

    static void saveDocPreview(Art.DocTheme t, BufferedImage page, File texItemDir, File docsDir) {
        BufferedImage p = Art.newImage(page.getWidth(), page.getHeight());
        p.getGraphics().drawImage(page, 0, 0, null);
        String[] icons = previewIcons(t.id);
        if (t.vertical) {
            int[] vSlots = {21, 22, 23, 30, 31, 32, 13, 14, 39, 40};
            for (int i = 0; i < vSlots.length && i < icons.length; i++) {
                putIcon(p, texItemDir, t.prefix + "_icon_" + icons[i], (vSlots[i] % 9 - 2) * 18, (vSlots[i] / 9) * 18);
            }
            putIcon(p, texItemDir, t.prefix + "_icon_close", (41 % 9 - 2) * 18, (41 / 9) * 18);
            Art.drawFace(p, 19, 19);
        } else {
            int[] slots = t.mirror
                    ? new int[]{19, 20, 21, 28, 29, 30, 10}
                    : new int[]{23, 24, 25, 32, 33, 34, 16};
            for (int i = 0; i < slots.length; i++) {
                String name = i < 6 && i < icons.length ? "icon_" + icons[i] : (i == 6 ? "icon_close" : null);
                if (name == null) {
                    continue;
                }
                putIcon(p, texItemDir, t.prefix + "_" + name, (slots[i] % 9) * 18, (slots[i] / 9) * 18);
            }
            Art.drawFace(p, t.mirror ? 109 : 37, 37);
        }
        if (docsDir != null) {
            Art.save(Art.scale(p, 3), new File(docsDir, "doc-" + t.id + "-gui.png"));
        }
    }

    // ------------------------------------------------------------------ scanners

    static final class ScannerDef {
        final String id, themeId, title;
        ScannerDef(String id, String themeId, String title) {
            this.id = id;
            this.themeId = themeId;
            this.title = title;
        }
    }

    static List<ScannerDef> scannerDefs() {
        List<ScannerDef> l = new ArrayList<>();
        l.add(new ScannerDef("police", "police", "МВД"));
        l.add(new ScannerDef("army", "military", "Минобороны"));
        l.add(new ScannerDef("fsb", "fsb", "ФСБ"));
        l.add(new ScannerDef("fso", "fso", "ФСО"));
        l.add(new ScannerDef("prosecutor", "prosecutor", "Прокуратура"));
        l.add(new ScannerDef("court", "court", "Суд"));
        l.add(new ScannerDef("rosgvardia", "rosgvardia", "Росгвардия"));
        l.add(new ScannerDef("mchs", "mchs", "МЧС"));
        l.add(new ScannerDef("customs", "customs", "Таможня"));
        l.add(new ScannerDef("investigator", "investigator", "СК"));
        l.add(new ScannerDef("fsin", "fsin", "ФСИН"));
        return l;
    }

    static Art.DocTheme findDocTheme(String id) {
        List<Art.DocTheme> all = Art.docThemes();
        for (Art.DocTheme t : all) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return all.get(0);
    }

    static void saveScannerArt(ScannerDef s, File texItemDir, File docsDir) {
        Art.DocTheme t = findDocTheme(s.themeId);
        BufferedImage b = Art.newImage(64, 64);
        Color cov = Art.C(t.cover), covHi = Art.C(t.coverHi), covD = Art.C(t.coverD), covDD = Art.C(t.coverDD);
        Color acc = Art.C(t.acc), accHi = Art.C(t.accHi), accD = Art.C(t.accD), ink = Art.C(t.ink);
        Color panel = Art.lerp(Art.C(t.bgBot), Art.C("000000"), 0.35);

        Art.fill(b, 26, 40, 38, 58, covD);
        Art.fill(b, 26, 40, 38, 40, cov);
        Art.fill(b, 38, 40, 38, 58, covDD);
        Art.fill(b, 26, 58, 38, 58, covDD);
        for (int y = 45; y <= 55; y += 4) {
            Art.hline(b, 28, 36, y, covDD);
        }
        Art.fill(b, 9, 6, 55, 38, cov);
        Art.borderRect(b, 9, 6, 55, 38, ink, 1);
        Art.hline(b, 10, 54, 7, covHi);
        Art.vline(b, 10, 7, 37, covHi);
        Art.hline(b, 10, 54, 37, covD);
        Art.vline(b, 54, 7, 37, covD);
        Art.borderRect(b, 11, 8, 53, 36, acc, 1);
        Art.fill(b, 15, 11, 49, 30, panel);
        Art.borderRect(b, 15, 11, 49, 30, accD, 1);
        Art.blitEmblem(b, 19, 13, 26, 15, Art.emblemMask(t.emblem), accHi, acc, accD, ink, false);
        Art.fill(b, 46, 32, 49, 34, Art.C("4ADE80"));
        Art.px(b, 46, 32, Art.C("8FF0B0"));
        Art.fill(b, 11, 32, 13, 34, covHi);
        Art.px(b, 12, 33, ink);
        Art.hline(b, 24, 36, 33, accD);
        Art.fill(b, 22, 2, 42, 5, accD);
        Art.hline(b, 22, 42, 2, accHi);
        Art.px(b, 25, 1, acc);
        Art.px(b, 32, 1, accHi);
        Art.px(b, 39, 1, acc);

        Art.save(b, new File(texItemDir, "scan_" + s.id + ".png"));
        if (docsDir != null) {
            Art.save(Art.scale(b, 4), new File(docsDir, "scanner-" + s.id + ".png"));
        }
    }

    static void buildScanners(File texItemDir, File docsDir) {
        texItemDir.mkdirs();
        if (docsDir != null) {
            docsDir.mkdirs();
        }
        for (ScannerDef s : scannerDefs()) {
            saveScannerArt(s, texItemDir, docsDir);
        }
    }

    // ------------------------------------------------------------------ entry points

    static void buildBase(File texItemDir, File docsDir) {
        texItemDir.mkdirs();
        if (docsDir != null) {
            docsDir.mkdirs();
        }
        BufferedImage page = buildPage();
        saveTiles(page, texItemDir);
        saveIcons(texItemDir);
        savePreview(page, texItemDir, docsDir);
        saveCover(texItemDir, docsDir);
    }

    static void buildDocs(File texItemDir, File docsDir) {
        texItemDir.mkdirs();
        if (docsDir != null) {
            docsDir.mkdirs();
        }
        saveFiller(texItemDir);
        for (Art.DocTheme t : Art.docThemes()) {
            if (t.vertical) {
                BufferedImage page = buildDocVerticalPageV2(t);
                saveTilesVP(page, texItemDir, t.prefix + "_");
                saveDocIcons(t, texItemDir);
                saveDocPreview(t, page, texItemDir, docsDir);
            } else {
                BufferedImage page = buildDocPage(t);
                saveTilesP(page, texItemDir, t.prefix + "_", t.mirror ? 24 : 20);
                saveDocIcons(t, texItemDir);
                saveDocPreview(t, page, texItemDir, docsDir);
            }
            saveDocCover(t, texItemDir, docsDir);
        }
        buildScanners(texItemDir, docsDir);
    }
}
