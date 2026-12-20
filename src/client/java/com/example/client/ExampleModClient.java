package com.example.client;

package com.kotyora.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class KotyoraClientMod implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyBinding toggleHudKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kotyora.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.wasPressed()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Kotyora HUD: " + (hudEnabled ? "ACIK" : "KAPALI")),
                            true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hudEnabled || client.player == null || client.options.hudHidden) {
            return;
        }
        String line1 = "KOTYORA | FPS: " + client.getCurrentFps();
        String line2 = String.format("XYZ: %.0f %.0f %.0f",
                client.player.getX(), client.player.getY(), client.player.getZ());
        context.drawTextWithShadow(client.textRenderer, line1, 8, 8, 0x00FFAA);
        context.drawTextWithShadow(client.textRenderer, line2, 8, 20, 0xFFFFFF);
    }
}
