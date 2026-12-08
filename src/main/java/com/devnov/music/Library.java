package com.devnov.music;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public final class Library {
    public static final Path FOLDER = FabricLoader.getInstance().getGameDir().resolve("music");
    private static final Path FAV_FILE = FabricLoader.getInstance().getConfigDir().resolve("devnovmusic-favorites.txt");
    private static final Set<String> favorites = new HashSet<>();

    public static void load() {
        try {
            Files.createDirectories(FOLDER);
            if (Files.exists(FAV_FILE)) favorites.addAll(Files.readAllLines(FAV_FILE, StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Path> songs(boolean onlyFavorites) {
        try (Stream<Path> files = Files.list(FOLDER)) {
            return files.filter(p -> name(p).toLowerCase(Locale.ROOT).endsWith(".mp3"))
                    .filter(p -> !onlyFavorites || isFavorite(p))
                    .sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    public static String name(Path p) { return p.getFileName().toString(); }

    public static boolean isFavorite(Path p) { return favorites.contains(name(p)); }

    public static void toggleFavorite(Path p) {
        if (!favorites.remove(name(p))) favorites.add(name(p));
        try {
            Files.write(FAV_FILE, favorites, StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
