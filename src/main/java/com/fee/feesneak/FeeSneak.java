package com.fee.feesneak;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class FeeSneak implements ClientModInitializer {
    public static boolean sneaking = false;
    // On: stays crouched inside menus. Some servers ban this
    public static boolean menuSneak = true;
    private boolean leftWasDown, rightWasDown;

    private static Component menuLabel() {
        return Component.literal("Menu Sneak: " + (menuSneak ? "ON" : "OFF"));
    }

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                Screens.getButtons(screen).add(Button.builder(menuLabel(), b -> {
                        menuSneak = !menuSneak;
                        b.setMessage(menuLabel());
                    }).bounds(width - 138, height - 28, 130, 20).build());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean left = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT);
            boolean right = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            boolean pressed = (left && !leftWasDown) || (right && !rightWasDown);
            leftWasDown = left;
            rightWasDown = right;

            if (client.player == null) {
                sneaking = false; // left the world
            } else if (pressed && client.screen == null) {
                // Only in game, so Shift-clicking and typing capitals do not toggle it
                sneaking = !sneaking;
                client.gui.setTimes(2, 20, 8); // short, so it does not block your view
                client.gui.setTitle(Component.literal("Sneak " + (sneaking ? "ON" : "OFF"))
                    .withStyle(sneaking ? ChatFormatting.GREEN : ChatFormatting.RED));
            }
        });
    }
}
