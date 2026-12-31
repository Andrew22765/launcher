package dev.redline.client;

import dev.redline.client.config.RedlineConfig;
import dev.redline.client.gui.ClickGuiScreen;
import dev.redline.client.module.ModuleRegistry;
import dev.redline.client.render.HudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class RedlineClient implements ClientModInitializer {
    public static final String MOD_ID = "redline";
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        RedlineConfig.load();
        ModuleRegistry.initialize();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.redline.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                } else if (client.currentScreen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> HudOverlay.render(context));
    }
}
