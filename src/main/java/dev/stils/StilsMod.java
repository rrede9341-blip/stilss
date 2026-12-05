package dev.stils;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class StilsMod implements ClientModInitializer {
    public static final String NAME = "stils";
    public static StilsMod INSTANCE;

    private final List<Module> modules = new ArrayList<>();
    private boolean prevRightShift = false;
    private int themeColor = 0xFF38BDF8;

    @Override
    public void onInitializeClient() {
        // Use the exact instance created by Fabric; GUI and HUD read modules from this instance.
        INSTANCE = this;
        modules.add(new KillAura());
        modules.add(new TriggerBot());
        modules.add(new AimAssist());
        modules.add(new AntiAim());
        modules.add(new Speed());
        modules.add(new KnifeVisuals());
        modules.add(new WorldVisuals());

        ConfigManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            boolean pressed = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (pressed && !prevRightShift && client.currentScreen == null) {
                client.setScreen(new LiquidGlassScreen());
            }
            prevRightShift = pressed;

            for (Module m : modules) {
                if (m.isEnabled()) {
                    m.onTick(client);
                }
            }
        });

        HudRenderCallback.EVENT.register(StilsHud::render);
    }

    public List<Module> getModules() {
        return modules;
    }

    public int getThemeColor() {
        return themeColor;
    }

    public void setThemeColor(int argb) {
        this.themeColor = argb;
    }
    public boolean isKnifeVisualsEnabled() {
        for (Module module : modules) {
            if (module instanceof KnifeVisuals) return module.isEnabled();
        }
        return false;
    }

    public float getKnifeScale() { return KnifeVisuals.SCALE.getValue().floatValue(); }
    public String getKnifeModel() { return KnifeVisuals.MODEL.getValue(); }
    public boolean isKnifeSpinInspectEnabled() { return KnifeVisuals.SPIN_INSPECT.getValue(); }

}
