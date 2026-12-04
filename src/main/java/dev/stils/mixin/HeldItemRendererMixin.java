package dev.stils.mixin;

import dev.stils.StilsMod;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(
            method = "renderFirstPersonItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;ZLcom/net/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
            )
    )
    private void stils$applyKnifeTransform(
            AbstractClientPlayerEntity player,
            float tickDelta,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        if (hand != Hand.MAIN_HAND || item.isEmpty()) return;

        if (!StilsMod.INSTANCE.isKnifeVisualsEnabled()) return;
        float s = StilsMod.INSTANCE.getKnifeScale();
        matrices.scale(s, s, s);

        switch (StilsMod.INSTANCE.getKnifeModel()) {
            case "M9 Bayonet" -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18f));
            case "Karambit" -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(25f));
            default -> {}
        }

        if (StilsMod.INSTANCE.isKnifeSpinInspectEnabled()) {
            float deg = ((System.currentTimeMillis() % 3600L) / 3600f) * 360f;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(deg));
        }
    }
}
