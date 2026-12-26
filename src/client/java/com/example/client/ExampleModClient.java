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
        PhoneScreen(){ super(Component.literal("BlurPhone")); }
        @Override protected void init() {
            int cx = width/2, y = height/2 - 90;
            addRenderableWidget(Button.builder(Component.literal("🎵 TikTok"), b -> Util.getPlatform().openUri("https://www.tiktok.com")).bounds(cx-70,y,140,20).build());
            addRenderableWidget(Button.builder(Component.literal("💬 Discord"), b -> Util.getPlatform().openUri("https://discord.com/app")).bounds(cx-70,y+24,140,20).build());
            addRenderableWidget(Button.builder(Component.literal("📷 Camera"), b -> {
                Minecraft mc = Minecraft.getInstance(); mc.setScreen(null);
                mc.player.displayClientMessage(Component.literal("📷 اضغط F2 تصور"), false);
            }).bounds(cx-70,y+48,140,20).build());
            addRenderableWidget(Button.builder(Component.literal("📞 Call"), b -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.player.displayClientMessage(Component.literal("📞 اكتب /msg <اللاعب> تتصل عليه"), false);
                mc.setScreen(null);
            }).bounds(cx-70,y+72,140,20).build());
            addRenderableWidget(Button.builder(Component.literal("✉️ Messages"), b -> {
                Minecraft mc = Minecraft.getInstance(); mc.setScreen(null);
                if (mc.player != null) mc.player.displayClientMessage(Component.literal("✉️ اكتب /msg <اللاعب> <رسالتك>"), false);
            }).bounds(cx-70,y+96,140,20).build());
            addRenderableWidget(Button.builder(Component.literal("❌ Close"), b -> onClose()).bounds(cx-70,y+128,140,20).build());
        }
        @Override public void render(GuiGraphics g, int mx, int my, float delta) {
            int cx = width/2, cy = height/2;
            g.fill(cx-90, cy-120, cx+90, cy+120, 0xFF111111);
            g.fill(cx-84, cy-114, cx+84, cy+114, 0xFF1E1608);
            g.drawCenteredString(font, "📱 BlurPhone", cx, cy-108, 0xFFE8C766);
            super.render(g, mx, my, delta);
        }
        @Override public boolean isPauseScreen(){ return false; }
    }
}
