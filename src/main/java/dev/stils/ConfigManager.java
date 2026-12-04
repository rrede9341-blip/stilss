package dev.stils;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH=FabricLoader.getInstance().getConfigDir().resolve("stils-config.json");
    private ConfigManager(){}
    public static void save(){
        if(StilsMod.INSTANCE==null)return;
        JsonObject root=new JsonObject();root.addProperty("themeColor",StilsMod.INSTANCE.getThemeColor());
        JsonObject modules=new JsonObject();
        for(Module m:StilsMod.INSTANCE.getModules()){
            JsonObject item=new JsonObject();item.addProperty("enabled",m.isEnabled());JsonObject settings=new JsonObject();
            for(Module.Setting<?> s:m.getSettings()){
                Object v=s.getValue();if(v instanceof Boolean b)settings.addProperty(s.getTitle(),b);
                else if(v instanceof Number n)settings.addProperty(s.getTitle(),n);
                else if(v instanceof String str)settings.addProperty(s.getTitle(),str);
            }
            item.add("settings",settings);modules.add(m.getName(),item);
        }
        root.add("modules",modules);
        try{Files.createDirectories(PATH.getParent());Files.writeString(PATH,GSON.toJson(root));}
        catch(IOException e){System.err.println("[stils] Could not save config: "+e.getMessage());}
    }
    public static void load(){
        if(!Files.exists(PATH))return;
        try{
            JsonObject root=JsonParser.parseString(Files.readString(PATH)).getAsJsonObject();
            JsonObject modules=root.has("modules")&&root.get("modules").isJsonObject()?root.getAsJsonObject("modules"):new JsonObject();
            for(Module m:StilsMod.INSTANCE.getModules()){
                if(!modules.has(m.getName())||!modules.get(m.getName()).isJsonObject())continue;
                JsonObject item=modules.getAsJsonObject(m.getName());
                if(item.has("enabled")&&!item.get("enabled").isJsonNull())m.setEnabled(item.get("enabled").getAsBoolean());
                if(!item.has("settings")||!item.get("settings").isJsonObject())continue;
                JsonObject settings=item.getAsJsonObject("settings");
                for(Module.Setting<?> s:m.getSettings()){
                    if(!settings.has(s.getTitle())||settings.get(s.getTitle()).isJsonNull())continue;
                    JsonElement v=settings.get(s.getTitle());
                    if(s instanceof Module.BoolSetting b)b.setValue(v.getAsBoolean());
                    else if(s instanceof Module.NumberSetting n)n.setValue(v.getAsDouble());
                    else if(s instanceof Module.ChoiceSetting c)c.setValue(v.getAsString());
                    else if(s instanceof Module.SwatchSetting sw)sw.setValue(v.getAsInt());
                }
            }
            if(root.has("themeColor"))StilsMod.INSTANCE.setThemeColor(root.get("themeColor").getAsInt());
        }catch(Exception e){System.err.println("[stils] Invalid config, defaults retained: "+e.getMessage());}
    }
}
