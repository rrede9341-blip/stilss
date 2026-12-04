package dev.stils;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Module {
    public enum Category {
        COMBAT("Combat"), VISUALS("Visuals"), MOVEMENT("Movement");
        private final String label;
        Category(String label) { this.label = label; }
        public String getLabel() { return label; }
    }
    private final String name;
    private final Category category;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();
    protected Module(String name, Category category, boolean enabled) {
        this.name = name; this.category = category; this.enabled = enabled;
    }
    protected <T extends Setting<?>> T register(T setting) { settings.add(setting); return setting; }
    public void onTick(MinecraftClient client) {}
    public void onWorldRender(WorldRenderContext context) {}
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public List<Setting<?>> getSettings() { return settings; }

    public static abstract class Setting<V> {
        private final String title; protected V value;
        protected Setting(String title, V value) { this.title = title; this.value = value; }
        public String getTitle() { return title; }
        public V getValue() { return value; }
        public void setValue(V value) { this.value = value; }
    }
    public static class BoolSetting extends Setting<Boolean> {
        public BoolSetting(String title, boolean value) { super(title, value); }
        public void toggle() { value = !value; }
    }
    public static class NumberSetting extends Setting<Double> {
        private final double min, max, step;
        public NumberSetting(String title, double value, double min, double max, double step) {
            super(title, Math.max(min, Math.min(max, value)));
            if (!(max > min) || !(step > 0)) throw new IllegalArgumentException("Invalid numeric setting bounds");
            this.min=min; this.max=max; this.step=step;
        }
        public double getNormalized() { return Math.max(0, Math.min(1, (value-min)/(max-min))); }
        @Override public void setValue(Double v) {
            if (v == null || !Double.isFinite(v)) return;
            double bounded = Math.max(min, Math.min(max, v));
            value = Math.max(min, Math.min(max, min + Math.round((bounded-min)/step)*step));
        }
        public void setFromNormalized(double ratio) { setValue(min + Math.max(0, Math.min(1, ratio))*(max-min)); }
    }
    public static class ChoiceSetting extends Setting<String> {
        private final List<String> options; private int idx;
        public ChoiceSetting(String title, String... options) {
            super(title, first(options));
            if (options.length == 0) throw new IllegalArgumentException("Choice requires options");
            this.options = Arrays.asList(options);
        }
        private static String first(String[] options) {
            if (options == null || options.length == 0) throw new IllegalArgumentException("Choice requires options");
            return options[0];
        }
        public void next() { idx=(idx+1)%options.size(); value=options.get(idx); }
        @Override public void setValue(String value) {
            int found=options.indexOf(value); if(found>=0){idx=found;this.value=value;}
        }
    }
    public static class SwatchSetting extends Setting<Integer> {
        private static final int[] PALETTE={0xFF38BDF8,0xFFA855F7,0xFF22C55E,0xFFF97316,0xFFEC4899,0xFFE2E8F0};
        private int paletteIndex;
        public SwatchSetting(String title,int initialArgb){super(title,initialArgb);syncIndex(initialArgb);}
        private void syncIndex(int color){for(int i=0;i<PALETTE.length;i++)if(PALETTE[i]==color){paletteIndex=i;return;}}
        @Override public void setValue(Integer color){if(color!=null){value=color;syncIndex(color);StilsMod.INSTANCE.setThemeColor(color);}}
        public void cycleColor(){paletteIndex=(paletteIndex+1)%PALETTE.length;setValue(PALETTE[paletteIndex]);}
    }
}
