package dev.stils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

final class RotationMath {
    static float[] toTarget(PlayerEntity player, Vec3d point) {
        Vec3d eyes=player.getEyePos();
        double dx=point.x-eyes.x, dy=point.y-eyes.y, dz=point.z-eyes.z;
        double horizontal=Math.sqrt(dx*dx+dz*dz);
        return new float[]{(float)(Math.toDegrees(Math.atan2(dz,dx))-90.0),
                MathHelper.clamp((float)-Math.toDegrees(Math.atan2(dy,horizontal)),-90f,90f)};
    }
}
class KillAura extends Module {
    private final NumberSetting range=register(new NumberSetting("Range",3.4,2,6,.1));
    private final NumberSetting fov=register(new NumberSetting("FOV",110,15,360,5));
    private final BoolSetting aim=register(new BoolSetting("Aim At Target",true));
    private final BoolSetting players=register(new BoolSetting("Players Only",true));
    static LivingEntity currentTarget;
    KillAura(){super("KillAura",Category.COMBAT,false);}
    @Override public void onTick(MinecraftClient client){
        currentTarget=null;
        if(client.player==null||client.world==null||client.interactionManager==null)return;
        LivingEntity best=null; double bestDistance=range.getValue();
        for(Entity entity:client.world.getEntities()){
            if(!(entity instanceof LivingEntity target)||entity==client.player||!target.isAlive())continue;
            if(players.getValue()&&!(target instanceof PlayerEntity))continue;
            double distance=client.player.distanceTo(target); if(distance>range.getValue())continue;
            float[] rot=RotationMath.toTarget(client.player,target.getBoundingBox().getCenter());
            double yaw=Math.abs(MathHelper.wrapDegrees(rot[0]-client.player.getYaw()));
            if(yaw<=fov.getValue()/2&&distance<bestDistance){bestDistance=distance;best=target;}
        }
        currentTarget=best; if(best==null)return;
        if(aim.getValue()){float[] rot=RotationMath.toTarget(client.player,best.getBoundingBox().getCenter());client.player.setYaw(rot[0]);client.player.setPitch(rot[1]);}
        if(client.player.getAttackCooldownProgress(0.5f)>=1f){
            client.interactionManager.attackEntity(client.player,best);client.player.swingHand(Hand.MAIN_HAND);
            if(WorldVisuals.HIT_EFFECTS.getValue()){Vec3d p=best.getBoundingBox().getCenter();client.world.addParticleClient(ParticleTypes.END_ROD,p.x,p.y,p.z,0,.08,0);}
        }
    }
}
class TriggerBot extends Module {
    private final NumberSetting delay=register(new NumberSetting("Delay (ms)",60,0,300,5)); private long lastAttack;
    TriggerBot(){super("TriggerBot",Category.COMBAT,false);}
    @Override public void onTick(MinecraftClient client){
        if(client.player==null||client.interactionManager==null||!(client.crosshairTarget instanceof EntityHitResult hit))return;
        if(!(hit.getEntity() instanceof LivingEntity target)||!target.isAlive()||client.player.getAttackCooldownProgress(.5f)<1f)return;
        long now=System.currentTimeMillis();if(now-lastAttack<delay.getValue().longValue())return;
        client.interactionManager.attackEntity(client.player,target);client.player.swingHand(Hand.MAIN_HAND);lastAttack=now;
    }
}
class AimAssist extends Module {
    private final NumberSetting smooth=register(new NumberSetting("Smooth",.22,.02,1,.01));
    private final NumberSetting fov=register(new NumberSetting("FOV",70,10,180,5));
    private final NumberSetting range=register(new NumberSetting("Range",4.5,2,8,.1));
    AimAssist(){super("AimAssist",Category.COMBAT,false);}
    @Override public void onTick(MinecraftClient client){
        if(client.player==null||client.world==null||client.currentScreen!=null)return;
        LivingEntity best=null;double bestAngle=fov.getValue()/2;
        for(Entity e:client.world.getEntities()){
            if(!(e instanceof LivingEntity target)||e==client.player||!target.isAlive()||client.player.distanceTo(target)>range.getValue())continue;
            float[] rot=RotationMath.toTarget(client.player,target.getEyePos());
            double angle=Math.abs(MathHelper.wrapDegrees(rot[0]-client.player.getYaw()));
            if(angle<bestAngle){bestAngle=angle;best=target;}
        }
        if(best!=null){float[] rot=RotationMath.toTarget(client.player,best.getEyePos());client.player.setYaw(client.player.getYaw()+MathHelper.wrapDegrees(rot[0]-client.player.getYaw())*smooth.getValue().floatValue());client.player.setPitch(client.player.getPitch()+(rot[1]-client.player.getPitch())*smooth.getValue().floatValue());}
    }
}
class AntiAim extends Module {
    private final NumberSetting spin=register(new NumberSetting("Spin Speed",20,1,60,1));
    private final NumberSetting pitch=register(new NumberSetting("Pitch Down",89,45,90,1));
    private final BoolSetting thirdPerson=register(new BoolSetting("3rd Person",true));
    private Perspective oldPerspective;
    AntiAim(){super("AntiAim",Category.MOVEMENT,false);}
    @Override public void onTick(MinecraftClient client){
        if(client.player==null)return;
        if(thirdPerson.getValue()&&oldPerspective==null){oldPerspective=client.options.getPerspective();client.options.setPerspective(Perspective.THIRD_PERSON_BACK);}
        client.player.setYaw(MathHelper.wrapDegrees(client.player.getYaw()+spin.getValue().floatValue()));
        client.player.setPitch(pitch.getValue().floatValue());
    }
    @Override public void setEnabled(boolean enabled){
        super.setEnabled(enabled);
        MinecraftClient client=MinecraftClient.getInstance();
        if(!enabled&&client!=null&&oldPerspective!=null){client.options.setPerspective(oldPerspective);oldPerspective=null;}
    }
}
class KnifeVisuals extends Module {
    static final ChoiceSetting MODEL=new ChoiceSetting("Knife Model","Butterfly","M9 Bayonet","Karambit");
    static final NumberSetting SCALE=new NumberSetting("Scale",1.2,.5,2,.05);
    static final BoolSetting SPIN_INSPECT=new BoolSetting("Spin Inspect",true);
    KnifeVisuals(){super("Knife Models",Category.VISUALS,false);register(MODEL);register(SCALE);register(SPIN_INSPECT);}
}
class WorldVisuals extends Module {
    static final BoolSetting TARGET_RING=new BoolSetting("Target Ring",true);
    static final BoolSetting TRAILS=new BoolSetting("Trails",true);
    static final BoolSetting HIT_EFFECTS=new BoolSetting("Hit Particles",true);
    static final BoolSetting CUSTOM_FOG=new BoolSetting("Custom Fog",true);
    static final SwatchSetting COLOR=new SwatchSetting("Accent Color",0xFF38BDF8);
    WorldVisuals(){super("Visuals",Category.VISUALS,true);register(TARGET_RING);register(TRAILS);register(HIT_EFFECTS);register(CUSTOM_FOG);register(COLOR);}
    @Override public void onTick(MinecraftClient client){StilsMod.INSTANCE.setThemeColor(COLOR.getValue());}
}
