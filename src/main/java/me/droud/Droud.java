package me.droud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Droud implements ClientModInitializer {
    public static int sky, aspect;
    public static final int[] SKY = {0, 0x000000, 0x1030FF, 0x8020E0, 0xC01030};
    static final String[] SKY_NAMES = {"обычное", "чёрное", "синее", "фиолетовое", "красное"};
    public static final float[] ASPECT = {0f, 4f / 3f, 16f / 10f, 1f};
    static final String[] ASPECT_NAMES = {"обычное", "4:3", "16:10", "1:1"};
    static boolean night, nightApplied, esp = true;

    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Droud menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Droud Visual"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Menu());
            if (mc.player == null) return;
            if (night) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                nightApplied = true;
            } else if (nightApplied) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                nightApplied = false;
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!esp || context.consumers() == null || !(mc.targetedEntity instanceof LivingEntity e)) return;
            Vec3d cam = context.camera().getPos();
            Box b = e.getBoundingBox().offset(-cam.x, -cam.y, -cam.z);
            double y = b.minY + (b.maxY - b.minY) * (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 300.0));
            var buf = context.consumers().getBuffer(RenderLayer.getLines());
            VertexRendering.drawBox(context.matrixStack(), buf, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, 0.6f, 0.3f, 1f, 1f);
            VertexRendering.drawBox(context.matrixStack(), buf, b.minX, y, b.minZ, b.maxX, y, b.maxZ, 1f, 1f, 1f, 1f);
        });
    }

    static class Menu extends Screen {
        Menu() {
            super(Text.literal("Droud Visual"));
        }

        @Override
        protected void init() {
            add(0, "Ночное зрение: " + (night ? "вкл" : "выкл"), () -> night = !night);
            add(1, "Target ESP: " + (esp ? "вкл" : "выкл"), () -> esp = !esp);
            add(2, "Небо: " + SKY_NAMES[sky], () -> sky = (sky + 1) % SKY.length);
            add(3, "Соотношение: " + ASPECT_NAMES[aspect], () -> aspect = (aspect + 1) % ASPECT.length);
            add(4, "Буст FPS", () -> {
                client.options.getEntityShadows().setValue(false);
                client.options.getViewDistance().setValue(6);
                client.options.getEnableVsync().setValue(false);
                client.options.write();
            });
        }

        private void add(int row, String name, Runnable action) {
            addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> {
                action.run();
                clearAndInit();
            }).dimensions(width / 2 - 90, 30 + row * 24, 180, 20).build());
        }
    }
}
