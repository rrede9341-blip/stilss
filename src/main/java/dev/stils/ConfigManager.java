package dev.stils;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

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
                if (s instanceof Module.BoolSetting b) {
                    settingsObj.addProperty(s.getTitle(), b.getValue());
                } else if (s instanceof Module.NumberSetting n) {
                    settingsObj.addProperty(s.getTitle(), n.getValue());
                } else if (s instanceof Module.ChoiceSetting c) {
                    settingsObj.addProperty(s.getTitle(), c.getValue());
                } else if (s instanceof Module.SwatchSetting sw) {
                    settingsObj.addProperty(s.getTitle(), sw.getValue());
                }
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

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
            if (root.has("themeColor")) {
                StilsMod.INSTANCE.setThemeColor(root.get("themeColor").getAsInt());
            }
            if (!root.has("modules")) return;
            JsonObject modulesObj = root.getAsJsonObject("modules");

            for (Module m : StilsMod.INSTANCE.getModules()) {
                if (!modulesObj.has(m.getName())) continue;
                JsonObject mObj = modulesObj.getAsJsonObject(m.getName());
                if (mObj.has("enabled")) {
                    m.setEnabled(mObj.get("enabled").getAsBoolean());
                }
                if (!mObj.has("settings")) continue;
                JsonObject settingsObj = mObj.getAsJsonObject("settings");
                for (Module.Setting<?> s : m.getSettings()) {
                    if (!settingsObj.has(s.getTitle())) continue;
                    JsonElement el = settingsObj.get(s.getTitle());
                    if (s instanceof Module.BoolSetting b) {
                        b.setValue(el.getAsBoolean());
                    } else if (s instanceof Module.NumberSetting n) {
                        n.setValue(el.getAsDouble());
                    } else if (s instanceof Module.ChoiceSetting c) {
                        c.setValue(el.getAsString());
                    } else if (s instanceof Module.SwatchSetting sw) {
                        sw.setValue(el.getAsInt());
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
