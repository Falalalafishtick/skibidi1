package skibidi;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** Only watches what you do. It never sends input, swaps items or attacks. */
public final class Trainer {
    public record Message(String text, long time) {}

    public static final Deque<Message> FEED = new ArrayDeque<>();
    public static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static final TagKey<net.minecraft.item.Item> SPEARS =
            TagKey.of(RegistryKeys.ITEM, Identifier.ofVanilla("spears"));

    private static int lastSlot = -1;
    private static long swapAt, axeAt, chargeAt;
    private static boolean attackWasDown;
    public static double speed, bestSpeed, chargeSeconds;

    private static void say(String s) {
        FEED.addFirst(new Message(s, Util.getMeasuringTimeMs()));
        while (FEED.size() > 4) FEED.removeLast();
    }

    /** Called every frame so swap timing is finer than one tick. */
    public static void frame(MinecraftClient mc) {
        if (mc.player == null) return;
        long now = Util.getMeasuringTimeMs();
        int slot = mc.player.getInventory().getSelectedSlot();
        if (slot != lastSlot) {
            if (lastSlot != -1) swapAt = now;
            lastSlot = slot;
        }
        boolean down = mc.currentScreen == null && mc.options.attackKey.isPressed();
        if (down && !attackWasDown) CLICKS.addLast(now);
        attackWasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.removeFirst();
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            lastSlot = -1;
            return;
        }
        Entity body = mc.player.getRootVehicle();
        double dx = body.getX() - body.lastX, dy = body.getY() - body.lastY, dz = body.getZ() - body.lastZ;
        speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20;

        boolean charging = mc.player.isUsingItem() && mc.player.getActiveItem().isIn(SPEARS);
        if (charging) {
            if (chargeAt == 0) {
                chargeAt = Util.getMeasuringTimeMs();
                bestSpeed = 0;
            }
            chargeSeconds = (Util.getMeasuringTimeMs() - chargeAt) / 1000.0;
            bestSpeed = Math.max(bestSpeed, speed);
        } else if (chargeAt != 0) {
            if (Module.SPEAR_SPEED.on) say(String.format("Charge done: %.1fs, top %.1f b/s", chargeSeconds, bestSpeed));
            chargeAt = 0;
            chargeSeconds = 0;
        }
    }

    public static void attack(MinecraftClient mc, Entity target) {
        frame(mc);
        long now = Util.getMeasuringTimeMs();
        ItemStack held = mc.player.getMainHandStack();
        boolean mace = held.isOf(Items.MACE);
        boolean axe = held.isIn(ItemTags.AXES);
        long sinceSwap = now - swapAt;

        if (Module.SWAP.on && sinceSwap < 500) {
            say("Swap to hit: " + sinceSwap + " ms" + (sinceSwap <= 60 ? " (clean)" : sinceSwap <= 150 ? " (good)" : " (slow)"));
        }
        if (axe && target instanceof LivingEntity living && living.isBlocking()) {
            axeAt = now;
            if (Module.STUN_SLAM.on) say("Axe on shield. Now the mace!");
        } else if (mace) {
            if (Module.STUN_SLAM.on && now - axeAt < 1000) {
                say("Axe to mace: " + (now - axeAt) + " ms");
                axeAt = 0;
            }
            if (Module.SMASH.on) {
                double fall = mc.player.fallDistance;
                say(fall > 1.5 ? String.format("Smash from %.1f blocks", fall) : "No smash: fall further before hitting");
            }
        }
    }
}
