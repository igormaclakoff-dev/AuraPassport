package ru.auracode.aurapassport.generator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Генератор ресурспака AuraPassport: рисует текстуры документов, создаёт определения
 * предметов и моделей для Minecraft 1.21.7, превью для docs и собирает ZIP.
 *
 * Запуск: java ... ResourcePackGenerator <каталог-проекта>
 * Результат: resourcepack/AuraPassport (распакованный пак) и docs/AuraPassport-ResourcePack.zip.
 */
public final class ResourcePackGenerator {
    private static final String[] SCANNER_IDS = {
            "police", "army", "fsb", "fso", "prosecutor", "court", "rosgvardia", "mchs", "customs", "investigator", "fsin"
    };
    private static final String[] PREFIXES = {
            "mil", "pol", "fsb", "fso", "prc", "crt", "law", "drv", "fgn", "rgv", "mch", "cus", "sk", "fsn", "dip", "atn", "trk", "med", "brt"
    };
    private static final String[] VERTICAL_PREFIXES = {"dip", "atn", "trk", "med"};
    private static final String[] MIRROR_PREFIXES = {"fso", "prc", "crt", "law", "drv", "rgv", "mch", "cus", "fsn"};
    private static final String[] PASSPORT_ICONS = {
            "icon_name", "icon_age", "icon_gender_m", "icon_gender_f", "icon_number", "icon_issued", "icon_status", "icon_close"
    };
    private static final String[] DOC_ICONS = {
            "icon_name", "icon_age", "icon_gender_m", "icon_gender_f", "icon_number", "icon_issued", "icon_status", "icon_close",
            "icon_rank", "icon_position", "icon_expiry", "icon_organ", "icon_category"
    };

    private static final class Entry {
        final String name;
        final String kind;
        final String style;

        Entry(String name, String kind, String style) {
            this.name = name;
            this.kind = kind;
            this.style = style;
        }
    }

    private ResourcePackGenerator() {
    }

    public static void main(String[] args) throws Exception {
        File projectDir = args.length > 0 ? new File(args[0]) : new File(".");
        File packDir = new File(projectDir, "resourcepack" + File.separator + "AuraPassport");
        File docsDir = new File(projectDir, "docs");
        generate(packDir, docsDir);
    }

    public static void generate(File packDir, File docsDir) throws IOException {
        docsDir.mkdirs();
        generatePack(packDir, new File(docsDir, "AuraPassport-ResourcePack.zip"), docsDir);
    }

    /**
     * Генерирует распакованный ресурспак в packDir и собирает ZIP в zipFile.
     * docsDir может быть null — тогда превью для документации не сохраняются.
     */
    public static File generatePack(File packDir, File zipFile, File docsDir) throws IOException {
        File assetsDir = new File(packDir, "assets" + File.separator + "aurapassport");
        File texItemDir = new File(assetsDir, "textures" + File.separator + "item");
        File itemsDir = new File(assetsDir, "items");
        File modelsDir = new File(assetsDir, "models" + File.separator + "item");

        deleteTree(texItemDir);
        deleteTree(itemsDir);
        deleteTree(modelsDir);
        texItemDir.mkdirs();
        itemsDir.mkdirs();
        modelsDir.mkdirs();
        if (docsDir != null) {
            docsDir.mkdirs();
        }

        DocsArt.buildBase(texItemDir, docsDir);
        DocsArt.buildDocs(texItemDir, docsDir);
        writePackMeta(packDir);

        List<Entry> plan = buildPlan();
        for (Entry e : plan) {
            writeItemJson(new File(itemsDir, e.name + ".json"), e);
            writeModelJson(new File(modelsDir, e.name + ".json"), e);
        }

        int pngCount = countFiles(texItemDir, ".png");
        if (pngCount != plan.size()) {
            throw new IllegalStateException("Текстур " + pngCount + ", а записей в плане " + plan.size());
        }
        File parent = zipFile.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        zipDirectory(packDir, zipFile);
        return zipFile;
    }

    private static List<Entry> buildPlan() {
        List<Entry> plan = new ArrayList<>();
        List<String> tiles = new ArrayList<>();
        for (int i = 0; i < 45; i++) {
            tiles.add("page_" + String.format("%02d", i));
        }
        List<String> vTiles = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            vTiles.add("page_" + String.format("%02d", i));
        }

        plan.add(new Entry("filler", "icon", "classic"));
        plan.add(new Entry("passport", "cover", "classic"));
        for (String sc : SCANNER_IDS) {
            plan.add(new Entry("scan_" + sc, "cover", "classic"));
        }
        for (String t : tiles) {
            plan.add(new Entry(t, "tile", "classic"));
        }
        for (String ic : PASSPORT_ICONS) {
            plan.add(new Entry(ic, "icon", "classic"));
        }
        for (String p : PREFIXES) {
            plan.add(new Entry(p + "_cover", "cover", "classic"));
            String style = contains(VERTICAL_PREFIXES, p) ? "vertical" : (contains(MIRROR_PREFIXES, p) ? "mirror" : "classic");
            List<String> tileSet = style.equals("vertical") ? vTiles : tiles;
            for (String t : tileSet) {
                plan.add(new Entry(p + "_" + t, "tile", style));
            }
            for (String ic : DOC_ICONS) {
                plan.add(new Entry(p + "_" + ic, "icon", style));
            }
        }
        return plan;
    }

    private static boolean contains(String[] arr, String value) {
        for (String s : arr) {
            if (s.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private static void writePackMeta(File packDir) throws IOException {
        String json = "{\n"
                + "  \"pack\": {\n"
                + "    \"pack_format\": 46,\n"
                + "    \"supported_formats\": {\n"
                + "      \"min_inclusive\": 46,\n"
                + "      \"max_inclusive\": 99\n"
                + "    },\n"
                + "    \"description\": \"AuraPassport — пиксельная текстура паспорта и GUI\"\n"
                + "  }\n"
                + "}\n";
        writeString(new File(packDir, "pack.mcmeta"), json);
    }

    private static void writeItemJson(File file, Entry e) throws IOException {
        String json;
        if (e.kind.equals("cover")) {
            json = "{\n"
                    + "  \"model\": {\n"
                    + "    \"type\": \"minecraft:model\",\n"
                    + "    \"model\": \"aurapassport:item/" + e.name + "\"\n"
                    + "  }\n"
                    + "}";
        } else {
            json = "{\n"
                    + "  \"model\": {\n"
                    + "    \"type\": \"minecraft:model\",\n"
                    + "    \"model\": \"aurapassport:item/" + e.name + "\"\n"
                    + "  },\n"
                    + "  \"oversized_in_gui\": true\n"
                    + "}";
        }
        writeString(file, json);
    }

    private static void writeModelJson(File file, Entry e) throws IOException {
        String json;
        if (e.kind.equals("cover")) {
            json = "{\n"
                    + "  \"parent\": \"minecraft:item/generated\",\n"
                    + "  \"textures\": {\n"
                    + "    \"layer0\": \"aurapassport:item/" + e.name + "\"\n"
                    + "  }\n"
                    + "}";
        } else {
            int fromX = -1, fromY = -1, toX = 17, toY = 17;
            int idx = tileIndex(e.name);
            if (idx >= 0) {
                if (e.style.equals("vertical")) {
                    if (idx == 11) toX = 18;
                    else if (idx == 13) fromX = -2;
                    else if (idx == 7) fromY = -2;
                    else if (idx == 17) toY = 18;
                } else if (e.style.equals("mirror")) {
                    if (idx == 23) toX = 18;
                    else if (idx == 25) fromX = -2;
                    else if (idx == 15) fromY = -2;
                    else if (idx == 33) toY = 18;
                } else {
                    if (idx == 19) toX = 18;
                    else if (idx == 21) fromX = -2;
                    else if (idx == 11) fromY = -2;
                    else if (idx == 29) toY = 18;
                }
            }
            json = "{\n"
                    + "  \"gui_light\": \"front\",\n"
                    + "  \"textures\": {\n"
                    + "    \"layer0\": \"aurapassport:item/" + e.name + "\",\n"
                    + "    \"particle\": \"#layer0\"\n"
                    + "  },\n"
                    + "  \"elements\": [\n"
                    + "    {\n"
                    + "      \"from\": [" + fromX + ", " + fromY + ", 7.5],\n"
                    + "      \"to\": [" + toX + ", " + toY + ", 8.5],\n"
                    + "      \"faces\": {\n"
                    + "        \"south\": { \"uv\": [0, 0, 16, 16], \"texture\": \"#layer0\" },\n"
                    + "        \"north\": { \"uv\": [0, 0, 16, 16], \"texture\": \"#layer0\" }\n"
                    + "      }\n"
                    + "    }\n"
                    + "  ]\n"
                    + "}";
        }
        writeString(file, json);
    }

    private static int tileIndex(String name) {
        int pos = name.lastIndexOf("page_");
        if (pos < 0) {
            return -1;
        }
        if (pos > 0 && name.charAt(pos - 1) != '_') {
            return -1;
        }
        try {
            return Integer.parseInt(name.substring(pos + 5));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void writeString(File file, String text) throws IOException {
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
    }

    private static int countFiles(File dir, String suffix) {
        File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }
        int n = 0;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(suffix)) {
                n++;
            }
        }
        return n;
    }

    private static void deleteTree(File file) {
        if (!file.exists()) {
            return;
        }
        File[] children = file.listFiles();
        if (children != null) {
            for (File c : children) {
                deleteTree(c);
            }
        }
        if (!file.delete()) {
            throw new IllegalStateException("Не удалось удалить " + file);
        }
    }

    private static void zipDirectory(File sourceDir, File zipFile) throws IOException {
        if (zipFile.exists() && !zipFile.delete()) {
            throw new IOException("Не удалось удалить старый архив " + zipFile);
        }
        List<File> files = new ArrayList<>();
        collect(sourceDir, files);
        String root = sourceDir.getAbsolutePath();
        List<String> rels = new ArrayList<>();
        for (File f : files) {
            String abs = f.getAbsolutePath();
            String rel = abs.substring(root.length()).replace('\\', '/');
            if (rel.startsWith("/")) {
                rel = rel.substring(1);
            }
            rels.add(rel);
        }
        rels.sort(Comparator.naturalOrder());
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile), StandardCharsets.UTF_8)) {
            zos.setLevel(Deflater.DEFAULT_COMPRESSION);
            for (String rel : rels) {
                File f = new File(sourceDir, rel.replace('/', File.separatorChar));
                ZipEntry entry = new ZipEntry(rel);
                zos.putNextEntry(entry);
                Files.copy(f.toPath(), zos);
                zos.closeEntry();
            }
        }
    }

    private static void collect(File dir, List<File> out) {
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (File c : children) {
            if (c.isDirectory()) {
                collect(c, out);
            } else if (c.isFile()) {
                out.add(c);
            }
        }
    }
}
