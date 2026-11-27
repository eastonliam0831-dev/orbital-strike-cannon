package com.orbitalrod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class OrbitalRodClient implements ClientModInitializer {
    public static final String MOD_ID = "orbital_rod";
    private static final String TAG = "orbital_rod";

    private static long lastStrikeMs = 0;
    private static int lastHookId = -1;

    @Override
    public void onInitializeClient() {
        OrbitalConfig.load();

        UseItemCallback.EVENT.register((player, level, hand) -> {
            // The event is static, so on singleplayer it also fires for the server player.
            if (!level.isClientSide()) return InteractionResult.PASS;
            Minecraft mc = Minecraft.getInstance();
            if (player != mc.player) return InteractionResult.PASS;
            if (!isOrbitalRod(player.getItemInHand(hand))) return InteractionResult.PASS;

            OrbitalConfig cfg = OrbitalConfig.get();
            if (cfg.bobberMode) return InteractionResult.PASS; // let the vanilla cast happen

            HitResult hit = player.pick(cfg.maxRange, 1.0F, false);
            if (hit.getType() != HitResult.Type.BLOCK) {
                message(mc.player, "No target in range");
            } else {
                trigger(mc.player, hit.getLocation());
            }
            return InteractionResult.FAIL; // no vanilla cast, nothing sent to the server
        });

        ClientTickEvents.END_CLIENT_TICK.register(OrbitalRodClient::onTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            OrbitalStrike.clear();
            lastHookId = -1;
        });
    }

    private static void onTick(Minecraft mc) {
        OrbitalStrike.tick(mc);

        LocalPlayer p = mc.player;
        if (p == null) {
            lastHookId = -1;
            return;
        }
        if (!OrbitalConfig.get().bobberMode) return;

        var hook = p.fishing;
        if (hook == null) {
            lastHookId = -1;
            return;
        }
        if (hook.getId() == lastHookId) return;
        if (!isOrbitalRod(p.getMainHandItem()) && !isOrbitalRod(p.getOffhandItem())) return;
        if (hook.tickCount < 8) return;

        if (hook.onGround() || hook.isInWater()) {
            lastHookId = hook.getId();
            trigger(p, hook.position());
        }
    }

    private static void trigger(LocalPlayer p, Vec3 pos) {
        OrbitalConfig cfg = OrbitalConfig.get();
        if (OrbitalStrike.isRunning()) {
            message(p, "Strike already in progress (" + OrbitalStrike.remaining() + " TNT left to drop)");
            return;
        }
        long now = System.currentTimeMillis();
        long wait = cfg.cooldownSeconds * 1000L - (now - lastStrikeMs);
        if (wait > 0) {
            message(p, "Recharging: " + ((wait + 999) / 1000) + "s");
            return;
        }
        lastStrikeMs = now;
        OrbitalStrike.start(pos);
        message(p, String.format("Orbital strike called: %d TNT, power %.1f", cfg.tntCount, cfg.explosionPower));
    }

    public static boolean isOrbitalRod(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.FISHING_ROD)) return false;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().contains(TAG);
    }

    /** Gives the rod with /give. Needs cheats / OP (the same thing /summon needs for the strike). */
    public static void giveRod() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;
        p.connection.sendCommand("give @s minecraft:fishing_rod["
                + "custom_name={text:\"Orbital Strike Rod\",color:\"red\",italic:false},"
                + "custom_data={orbital_rod:1b},"
                + "enchantment_glint_override=true,"
                + "unbreakable={}]");
        message(p, "Orbital Strike Rod given");
    }

    static void message(LocalPlayer p, String text) {
        if (p != null) p.displayClientMessage(Component.literal(text), true);
    }
}
