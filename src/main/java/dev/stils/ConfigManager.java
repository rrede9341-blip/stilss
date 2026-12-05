package dev.stils;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("stils-config.json");

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("themeColor", StilsMod.INSTANCE.getThemeColor());

        JsonObject modulesObj = new JsonObject();
        for (Module m : StilsMod.INSTANCE.getModules()) {
            JsonObject mObj = new JsonObject();
            mObj.addProperty("enabled", m.isEnabled());

            JsonObject settingsObj = new JsonObject();
            for (Module.Setting<?> s : m.getSettings()) {
                if (s instanceof Module.BoolSetting b) settingsObj.addProperty(s.getTitle(), b.getValue());
                else if (s instanceof Module.NumberSetting n) settingsObj.addProperty(s.getTitle(), n.getValue());
                else if (s instanceof Module.ChoiceSetting c) settingsObj.addProperty(s.getTitle(), c.getValue());
                else if (s instanceof Module.SwatchSetting sw) settingsObj.addProperty(s.getTitle(), sw.getValue());
            }
            mObj.add("settings", settingsObj);
            modulesObj.add(m.getName(), mObj);
        }
        root.add("modules", modulesObj);

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(root));
        } catch (IOException ignored) {}
    }

    // Compatibility overloads for the ready archive's GUI and initializer.
    public static void save(List<Module> ignoredModules) { save(); }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
            if (root.has("themeColor") && root.get("themeColor").isJsonPrimitive()) {
                StilsMod.INSTANCE.setThemeColor(root.get("themeColor").getAsInt());
            }
            if (!root.has("modules") || !root.get("modules").isJsonObject()) return;
            JsonObject modulesObj = root.getAsJsonObject("modules");

            for (Module m : StilsMod.INSTANCE.getModules()) {
                if (!modulesObj.has(m.getName()) || !modulesObj.get(m.getName()).isJsonObject()) continue;
                JsonObject mObj = modulesObj.getAsJsonObject(m.getName());
                if (mObj.has("enabled") && mObj.get("enabled").isJsonPrimitive()) m.setEnabled(mObj.get("enabled").getAsBoolean());
                if (!mObj.has("settings") || !mObj.get("settings").isJsonObject()) continue;
                JsonObject settingsObj = mObj.getAsJsonObject("settings");
                for (Module.Setting<?> s : m.getSettings()) {
                    if (!settingsObj.has(s.getTitle())) continue;
                    JsonElement el = settingsObj.get(s.getTitle());
                    if (el == null || !el.isJsonPrimitive()) continue;
                    if (s instanceof Module.BoolSetting b && el.getAsJsonPrimitive().isBoolean()) b.setValue(el.getAsBoolean());
                    else if (s instanceof Module.NumberSetting n && el.getAsJsonPrimitive().isNumber()) n.setValue(el.getAsDouble());
                    else if (s instanceof Module.ChoiceSetting c && el.getAsJsonPrimitive().isString()) c.setValue(el.getAsString());
                    else if (s instanceof Module.SwatchSetting sw && el.getAsJsonPrimitive().isNumber()) sw.setValue(el.getAsInt());
                }
            }
        } catch (Exception ignored) {}
    }

    public static void load(List<Module> ignoredModules) { load(); }
}