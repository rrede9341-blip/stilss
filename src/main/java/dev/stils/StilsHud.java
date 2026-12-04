package dev.stils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import java.util.Comparator;
import java.util.List;

public final class StilsHud {
    private static float health=20f;
    private StilsHud(){}
    public static void render(DrawContext ctx,RenderTickCounter ticks){
        MinecraftClient client=MinecraftClient.getInstance();
        if(client.player==null||client.options.hudHidden)return;
        int accent=StilsMod.INSTANCE.getThemeColor(),sw=client.getWindow().getScaledWidth(),sh=client.getWindow().getScaledHeight();
        String title="STILS • 1.21.11";ctx.fill(10,10,10+client.textRenderer.getWidth(title)+18,30,0xA60B101B);
        ctx.drawTextWithShadow(client.textRenderer,title,19,16,0xFFFFFFFF);
        List<Module> active=StilsMod.INSTANCE.getModules().stream().filter(Module::isEnabled).sorted(Comparator.comparingInt((Module m)->client.textRenderer.getWidth(m.getName())).reversed()).toList();
        int y=10;for(Module m:active){int bw=client.textRenderer.getWidth(m.getName())+14,bx=sw-bw-10;ctx.fill(bx,y,bx+bw,y+16,0x960B101B);ctx.fill(bx+bw-2,y,bx+bw,y+16,accent);ctx.drawTextWithShadow(client.textRenderer,m.getName(),bx+6,y+4,0xFFF8FAFC);y+=17;}
        LivingEntity target=KillAura.currentTarget;
        if(target!=null&&target.isAlive()){int cx=sw/2+16,cy=sh/2-22;ctx.fill(cx,cy,cx+148,cy+44,0xA60B101B);ctx.drawTextWithShadow(client.textRenderer,target.getName(),cx+10,cy+8,0xFFFFFFFF);float hp=target.getHealth(),max=Math.max(1,target.getMaxHealth());health=MathHelper.lerp(.15f,health,hp);ctx.drawTextWithShadow(client.textRenderer,String.format("%.1f HP | %.1fm",hp,client.player.distanceTo(target)),cx+10,cy+20,0xFFCBD5E1);ctx.fill(cx+10,cy+33,cx+138,cy+38,0x33FFFFFF);ctx.fill(cx+10,cy+33,cx+10+(int)(128*MathHelper.clamp(health/max,0,1)),cy+38,accent);}
    }
}
