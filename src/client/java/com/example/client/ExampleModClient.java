package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
    public static KeyMapping OPEN_PHONE;
    @Override public void onInitializeClient() {
        OPEN_PHONE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.blurphone.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_PHONE.consumeClick()) client.setScreen(new PhoneScreen());
        });
    }
    static class PhoneScreen extends Screen {
        String app="home"; int scroll=0;
        PhoneScreen(){ super(Component.literal("BlurPhone")); }
        void go(String a){ app=a; scroll=0; rebuildWidgets(); }
        @Override protected void init() {
            int cx=width/2, y=height/2-100;
            if(app.equals("home")){
                String[][] apps={{"🎵","TikTok","tiktok"},{"💬","Discord","discord"},{"📷","Camera","camera"},{"📞","Call","call"},{"✉️","Messages","messages"},{"🕐","Clock","clock"}};
                for(int i=0;i<apps.length;i++){ final String a=apps[i][2];
                    addRenderableWidget(Button.builder(Component.literal(apps[i][0]+" "+apps[i][1]),b->go(a)).bounds(cx-70+(i%2)*72,y+(i/2)*34,68,28).build()); }
            } else {
                addRenderableWidget(Button.builder(Component.literal("‹ رجوع"),b->go("home")).bounds(cx-78,height/2-118,50,18).build());
                if(app.equals("tiktok")){
                    addRenderableWidget(Button.builder(Component.literal("▼ اللي بعده"),b->{scroll++;rebuildWidgets();}).bounds(cx-50,height/2+82,100,20).build());
                    addRenderableWidget(Button.builder(Component.literal("❤️ لايك"),b->{scroll++;rebuildWidgets();}).bounds(cx-50,height/2+58,100,20).build());
                }
                if(app.equals("camera")){
                    addRenderableWidget(Button.builder(Component.literal("📸 صوّر"),b->{Minecraft mc=Minecraft.getInstance();mc.setScreen(null);mc.player.displayClientMessage(Component.literal("📷 اضغط F2"),false);}).bounds(cx-50,height/2+60,100,22).build());
                }
            }
            addRenderableWidget(Button.builder(Component.literal("❌"),b->onClose()).bounds(cx+52,height/2-118,26,18).build());
        }
        @Override public void render(GuiGraphics g,int mx,int my,float delta){
            int cx=width/2,cy=height/2;
            g.fill(cx-90,cy-125,cx+90,cy+125,0xFF000000);
            g.fill(cx-84,cy-119,cx+84,cy+119,0xFF1E1608);
            String title=switch(app){case "tiktok"->"🎵 TikTok";case "discord"->"💬 Discord";case "camera"->"📷 Camera";case "call"->"📞 Call";case "messages"->"✉️ Messages";case "clock"->"🕐 Clock";default->"📱 BlurPhone";};
            g.drawCenteredString(font,title,cx,cy-112,0xFFE8C766);
            if(app.equals("tiktok")){
                String[] v={"@blur 🔥 لقطة قوية","@itznxopl 😂 ضحك","@strength ⚔️ PvP","@minecraft ⛏️ بناء"};
                g.fill(cx-70,cy-80,cx+70,cy+40,0xFF222222);
                g.drawCenteredString(font,"▶",cx,cy-30,0xFFFFFFFF);
                g.drawCenteredString(font,v[scroll%v.length],cx,cy+45,0xFFFFFFFF);
            } else if(app.equals("discord")){
                String[] m={"#general","itznxopl: هلا 👋","OP: يلا نلعب","#voice 🔊","Blur: أهلًا فيك"};
                for(int i=0;i<m.length;i++) g.drawString(font,m[i],cx-70,cy-80+i*22,0xFFFFFFFF);
            } else if(app.equals("call")||app.equals("messages")){
                g.drawCenteredString(font,"اكتب بالشات:",cx,cy-40,0xFFFFFFFF);
                g.drawCenteredString(font,"/msg <اللاعب> <رسالتك>",cx,cy-18,0xFFE8C766);
            } else if(app.equals("clock")){
                Minecraft mc=Minecraft.getInstance();
                long t=mc.level==null?0:mc.level.getDayTime()%24000;
                g.drawCenteredString(font,String.format("%02d:%02d",(t/1000+6)%24,(t%1000)*60/1000),cx,cy-20,0xFFFFFFFF);
            } else if(app.equals("camera")){
                g.fill(cx-70,cy-80,cx+70,cy+40,0xFF333333);
                g.drawCenteredString(font,"📷",cx,cy-30,0xFFFFFFFF);
            }
            super.render(g,mx,my,delta);
        }
        @Override public boolean isPauseScreen(){return false;}
    }
}
