package com.jacques.createtobacco;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Counts live in the player's data, which is dropped on death. */
public class SmokingHealth {
    private static final String CIGARS = "createtobacco_cigars";
    private static final String CIGARETTES = "createtobacco_cigarettes";
    private static final int MILD_TICKS = 60 * 20;
    private static final int CANCER_TICKS = 30 * 20;

    static void record(Player player, boolean cigar) {
        String key = cigar ? CIGARS : CIGARETTES;
        player.getPersistentData().putInt(key, player.getPersistentData().getInt(key) + 1);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        apply(player, CIGARS, 10, 100, "tooth_pain", "mouth_cancer");
        apply(player, CIGARETTES, 40, 500, "trouble_breathing", "lung_cancer");
    }

    /** Cancer replaces the milder condition from the same product. */
    private static void apply(ServerPlayer player, String key, int mildAt, int cancerAt, String mild, String cancer) {
        int count = player.getPersistentData().getInt(key);
        if (count < mildAt) return;
        boolean severe = count >= cancerAt;
        String timerKey = key + "_timer";
        int timer = player.getPersistentData().getInt(timerKey) + 1;
        if (timer >= (severe ? CANCER_TICKS : MILD_TICKS)) {
            timer = 0;
            if (severe || player.getHealth() > 1.0F) {
                ResourceKey<DamageType> type = ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(CreateTobacco.ID, severe ? cancer : mild));
                // Clear hit immunity so two conditions ticking together both land.
                player.invulnerableTime = 0;
                player.hurt(player.damageSources().source(type), 1.0F);
            }
        }
        player.getPersistentData().putInt(timerKey, timer);
    }

    /** Leaving the End also clones the player, so keep the counts unless it was a death. */
    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) return;
        for (String key : new String[] {CIGARS, CIGARETTES, CIGARS + "_timer", CIGARETTES + "_timer"}) {
            event.getEntity().getPersistentData().putInt(key, event.getOriginal().getPersistentData().getInt(key));
        }
    }
}
