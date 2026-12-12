package com.abdou.customgear;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Properties;

/** Settings, stored in config/custom_gear.properties. Everything is on by default. */
public final class GearConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("custom_gear.properties");
    private static final EnumSet<GearType> DISABLED = EnumSet.noneOf(GearType.class);
    private static boolean enabled = true;

    public static boolean enabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; }
    public static boolean isOn(GearType type) { return !DISABLED.contains(type); }

    public static void set(GearType type, boolean on) {
        if (on) DISABLED.remove(type);
        else DISABLED.add(type);
    }

    public static void load() {
        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            props.load(in);
        } catch (NoSuchFileException e) {
            return;
        } catch (IOException | IllegalArgumentException e) {
            CustomGearClient.LOG.warn("Could not read {}", FILE, e);
            return;
        }
        enabled = Boolean.parseBoolean(props.getProperty("enabled", "true"));
        for (GearType type : GearType.values()) {
            set(type, Boolean.parseBoolean(props.getProperty(type.id, "true")));
        }
    }

    public static void save() {
        Properties props = new Properties();
        props.setProperty("enabled", Boolean.toString(enabled));
        for (GearType type : GearType.values()) props.setProperty(type.id, Boolean.toString(isOn(type)));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            props.store(out, "Custom Gear");
        } catch (IOException e) {
            CustomGearClient.LOG.warn("Could not save {}", FILE, e);
        }
    }

    private GearConfig() {}
}
