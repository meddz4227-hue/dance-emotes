package com.example.dragboost;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/dragboost.properties (يُنشأ تلقائيًا عند أول تشغيل). */
public record Config(boolean leftClick, boolean rightClick, boolean showHud, int minClicks, int maxGapMs) {

    public static Config load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("dragboost.properties");
        Properties p = new Properties();
        p.setProperty("leftClick", "true");
        p.setProperty("rightClick", "true");
        p.setProperty("showHud", "true");
        p.setProperty("minClicks", "3");
        p.setProperty("maxGapMs", "150");
        try {
            if (Files.exists(file)) {
                try (Reader in = Files.newBufferedReader(file)) {
                    p.load(in);
                }
            } else {
                try (Writer out = Files.newBufferedWriter(file)) {
                    p.store(out, "DragBoost");
                }
            }
        } catch (IOException e) {
            System.err.println("[DragBoost] config error: " + e.getMessage());
        }
        return new Config(
                Boolean.parseBoolean(p.getProperty("leftClick").trim()),
                Boolean.parseBoolean(p.getProperty("rightClick").trim()),
                Boolean.parseBoolean(p.getProperty("showHud").trim()),
                number(p, "minClicks", 3, 2, 10),
                number(p, "maxGapMs", 150, 30, 500));
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key).trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
