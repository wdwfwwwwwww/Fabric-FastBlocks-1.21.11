package net.nlpixel.fastblocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FastBlocksClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static KeyBinding settingsKey;

    @Override
    public void onInitializeClient() {
        FastBlocks.load();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Fast Block Placement",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                KeyBinding.Category.GAMEPLAY
        ));

        settingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Fast Placement Settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                KeyBinding.Category.GAMEPLAY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (toggleKey.wasPressed()) {
                FastBlocks.isEnabled = !FastBlocks.isEnabled;
                String status = FastBlocks.isEnabled ? "§aON" : "§cOFF";
                client.player.sendMessage(Text.literal("§6FastBlocks: " + status), true);
            }

            while (settingsKey.wasPressed()) {
                client.setScreen(new FastBlocksScreen());
            }
        });
    }
}