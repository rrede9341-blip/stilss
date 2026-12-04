package dev.stils;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class LiquidGlassScreen extends Screen {
    private Module.Category category=Module.Category.COMBAT;
    private Module selected;
    public LiquidGlassScreen(){super(Text.literal("stils Liquid Glass"));}
    @Override protected void init(){if(selected==null&&!StilsMod.INSTANCE.getModules().isEmpty())selected=StilsMod.INSTANCE.getModules().get(0);}
    @Override public void removed(){ConfigManager.save();super.removed();}
    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        int w=560,h=320,x=(width-w)/2,y=(height-h)/2,accent=StilsMod.INSTANCE.getThemeColor();
        ctx.fill(x-1,y-1,x+w+1,y+h+1,0x55FFFFFF);ctx.fill(x,y,x+w,y+h,0xE60B101B);
        ctx.fill(x,y,x+w,y+29,0x22FFFFFF);ctx.drawTextWithShadow(textRenderer,"STILS • LIQUID GLASS",x+14,y+10,accent);
        int tx=x+170;
        for(Module.Category c:Module.Category.values()){boolean active=c==category;if(active)ctx.fill(tx,y+6,tx+96,y+23,(accent&0x00FFFFFF)|0x55000000);ctx.drawCenteredTextWithShadow(textRenderer,c.getLabel(),tx+48,y+11,active?0xFFFFFFFF:0xFF94A3B8);tx+=104;}
        int mx=x+12,my=y+38;
        for(Module m:StilsMod.INSTANCE.getModules())if(m.getCategory()==category){ctx.fill(mx,my,mx+192,my+24,m==selected?0x44FFFFFF:0x18FFFFFF);if(m.isEnabled())ctx.fill(mx,my,mx+3,my+24,accent);ctx.drawTextWithShadow(textRenderer,m.getName(),mx+10,my+8,m.isEnabled()?0xFFFFFFFF:0xFF94A3B8);my+=28;}
        if(selected!=null){
            int px=x+216,py=y+38,pw=w-228;ctx.fill(px,py,px+pw,py+h-50,0x18FFFFFF);
            ctx.drawTextWithShadow(textRenderer,selected.getName(),px+12,py+10,0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer,selected.isEnabled()?"Enabled (click toggle)":"Disabled (click toggle)",px+12,py+26,accent);
            int sy=py+52;
            for(Module.Setting<?> s:selected.getSettings()){
                if(s instanceof Module.BoolSetting b){ctx.drawTextWithShadow(textRenderer,s.getTitle()+": "+(b.getValue()?"ON":"OFF"),px+12,sy,0xFFE2E8F0);sy+=22;}
                else if(s instanceof Module.NumberSetting n){ctx.drawTextWithShadow(textRenderer,s.getTitle()+": "+String.format("%.2f",n.getValue()),px+12,sy,0xFFE2E8F0);int bx=px+12,by=sy+12,bw=pw-24;ctx.fill(bx,by,bx+bw,by+5,0x33FFFFFF);ctx.fill(bx,by,bx+(int)(bw*n.getNormalized()),by+5,accent);sy+=27;}
                else if(s instanceof Module.ChoiceSetting c){ctx.drawTextWithShadow(textRenderer,s.getTitle()+": "+c.getValue()+" (click)",px+12,sy,0xFFE2E8F0);sy+=22;}
                else if(s instanceof Module.SwatchSetting sw){ctx.drawTextWithShadow(textRenderer,s.getTitle()+" (click)",px+12,sy,0xFFE2E8F0);ctx.fill(px+pw-36,sy,px+pw-12,sy+14,sw.getValue());sy+=22;}
            }
        }
        super.render(ctx,mouseX,mouseY,delta);
    }
    @Override public boolean mouseClicked(Click click, boolean doubled){
        double mx=click.x(),my=click.y();int button=click.button();
        int w=560,h=320,x=(width-w)/2,y=(height-h)/2,tx=x+170;
        for(Module.Category c:Module.Category.values()){if(mx>=tx&&mx<=tx+96&&my>=y+6&&my<=y+23){category=c;selected=null;return true;}tx+=104;}
        int lx=x+12,ly=y+38;
        for(Module m:StilsMod.INSTANCE.getModules())if(m.getCategory()==category){if(mx>=lx&&mx<=lx+192&&my>=ly&&my<=ly+24){if(button==0)selected=m;else if(button==1)m.setEnabled(!m.isEnabled());return true;}ly+=28;}
        if(selected!=null){
            int px=x+216,py=y+38,pw=w-228;
            if(mx>=px&&mx<=px+pw&&my>=py+20&&my<=py+46){selected.setEnabled(!selected.isEnabled());return true;}
            int sy=py+52;
            for(Module.Setting<?> s:selected.getSettings()){
                if(s instanceof Module.BoolSetting b){if(mx>=px&&mx<=px+pw&&my>=sy-3&&my<=sy+15){b.toggle();return true;}sy+=22;}
                else if(s instanceof Module.NumberSetting n){int bx=px+12,bw=pw-24,by=sy+12;if(mx>=bx&&mx<=bx+bw&&my>=by-3&&my<=by+8){n.setFromNormalized((mx-bx)/bw);return true;}sy+=27;}
                else if(s instanceof Module.ChoiceSetting c){if(mx>=px&&mx<=px+pw&&my>=sy-3&&my<=sy+15){c.next();return true;}sy+=22;}
                else if(s instanceof Module.SwatchSetting sw){if(mx>=px&&mx<=px+pw&&my>=sy-3&&my<=sy+15){sw.cycleColor();return true;}sy+=22;}
            }
        }
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean shouldPause(){return false;}
}
