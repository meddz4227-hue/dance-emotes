package com.skin.changer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.SkinTextures;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Downloads a premium player's skin by name and keeps it as an override for the local player. */
public final class SkinManager {
    private static volatile SkinTextures override = null;
    private static volatile String currentName = null;
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("skinchanger.txt");

    public static SkinTextures getOverride() { return override; }
    public static String getCurrentName() { return currentName; }

    public static boolean isLocal(UUID id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (id == null) return false;
        if (mc.player != null && id.equals(mc.player.getUuid())) return true;
        return id.equals(mc.getSession().getUuidOrNull());
    }

    /** status receives a human-readable message (called on the render thread). */
    public static void apply(String name, Consumer<String> status) {
        String clean = name == null ? "" : name.trim();
        if (!clean.matches("[A-Za-z0-9_]{1,16}")) {
            status.accept("§cInvalid name");
            return;
        }
        status.accept("§eLoading " + clean + "...");
        MinecraftClient mc = MinecraftClient.getInstance();
        CompletableFuture.supplyAsync(() -> lookupUuid(clean))
            .thenApplyAsync(uuid -> {
                if (uuid == null) throw new RuntimeException("not found");
                GameProfile p = mc.getApiServices().sessionService().fetchProfile(uuid, true).profile();
                if (p == null) throw new RuntimeException("no profile");
                return p;
            })
            .thenCompose(profile -> mc.getSkinProvider().fetchSkinTextures(profile))
            .whenComplete((opt, err) -> mc.execute(() -> {
                if (err != null || opt == null || opt.isEmpty()) {
                    status.accept("§cCould not load skin for " + clean);
                    return;
                }
                override = opt.get();
                currentName = clean;
                save(clean);
                status.accept("§aSkin set to " + clean);
            }));
    }

    public static void reset() {
        override = null;
        currentName = null;
        save("");
    }

    public static void loadSaved() {
        try {
            if (Files.exists(CONFIG)) {
                String n = Files.readString(CONFIG).trim();
                if (!n.isEmpty()) apply(n, s -> {});
            }
        } catch (Exception ignored) {}
    }

    private static void save(String name) {
        try { Files.writeString(CONFIG, name); } catch (Exception ignored) {}
    }

    private static UUID lookupUuid(String name) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.mojang.com/users/profiles/minecraft/" + name))
                .timeout(Duration.ofSeconds(10)).GET().build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) return null;
            JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
            String id = o.get("id").getAsString();
            return UUID.fromString(id.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
        } catch (Exception e) {
            return null;
        }
    }

    private SkinManager() {}
}
