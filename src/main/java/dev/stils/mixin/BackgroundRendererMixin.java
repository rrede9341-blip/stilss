package dev.stils.mixin;

import dev.stils.StilsMod;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    private static float stils$red;
    private static float stils$green;
    private static float stils$blue;

    @Inject(method = "render", at = @At("HEAD"))
    private static void stils$captureFogColor(
            Camera camera,
            float tickDelta,
            ClientWorld world,
            int viewDistance,
            float skyDarkness,
            CallbackInfo ci
    ) {
        int argb = StilsMod.INSTANCE.getThemeColor();
        stils$red = ((argb >> 16) & 0xFF) / 255f;
        stils$green = ((argb >> 8) & 0xFF) / 255f;
        stils$blue = (argb & 0xFF) / 255f;
    }
}
