package skibidi;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SkibidiClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skibidi.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Trainer.tick(mc);
            while (openKey.wasPressed()) mc.setScreen(new Menu());
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient() && player == mc.player) Trainer.attack(mc, entity);
            return ActionResult.PASS;
        });
        HudElementRegistry.addLast(Identifier.of("skibidi", "hud"), (context, tickCounter) -> Hud.render(context));
    }
}
