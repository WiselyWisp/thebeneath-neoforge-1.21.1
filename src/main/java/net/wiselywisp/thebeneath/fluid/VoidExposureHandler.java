package net.wiselywisp.thebeneath.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.minecraft.world.phys.Vec3;
import net.wiselywisp.thebeneath.effect.ModEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.wiselywisp.thebeneath.damage.ModDamageTypes;
import net.wiselywisp.thebeneath.TheBeneath;
import net.wiselywisp.thebeneath.world.dimension.ModDimensions;

public final class VoidExposureHandler {
    private static final String TICKS_KEY = "thebeneath_void_exposure_ticks";
    public static final int TOTAL_TICKS = 400;
    public static final int RECOVERY_TICKS = 600;
    private static final String RECOVERY_KEY = "thebeneath_void_recovery_elapsed";
    private static final String RECOVERY_FROM_KEY = "thebeneath_void_recovery_from";



    private static final int DARKNESS_GRACE_TICKS = 80;


    private static final int SAFE_LIGHT_THRESHOLD = 3;


    private static final String DARKNESS_WAIT_KEY =
            "thebeneath_darkness_unlit_ticks";

    private static final ResourceKey<Biome> DARKNESS_BIOME =
            ResourceKey.create(
                    Registries.BIOME,
                    ResourceLocation.fromNamespaceAndPath(
                            TheBeneath.MOD_ID,
                            "darkness"
                    )
            );


    public static void tick(ServerPlayer player) {


        if (!player.isAlive()
                || player.isDeadOrDying()
                || player.isCreative()
                || player.isSpectator()) {

            clearCorruption(player);
            return;
        }

        ServerLevel level = player.serverLevel();

        BlockPos feet = player.blockPosition();
        BlockPos eyes = BlockPos.containing(
                player.getEyePosition()
        );


        boolean inDarknessBiome =
                level.dimension().equals(
                        ModDimensions.THE_BENEATH_LEVEL_KEY
                )
                        && level.getBiome(feet).is(DARKNESS_BIOME);

        int blockLight = Math.max(
                level.getBrightness(LightLayer.BLOCK, feet),
                level.getBrightness(LightLayer.BLOCK, eyes)
        );


        boolean unprotected =
                inDarknessBiome
                        && blockLight <= SAFE_LIGHT_THRESHOLD;


        int darknessWaitTicks = player
                .getPersistentData()
                .getInt(DARKNESS_WAIT_KEY);

        if (unprotected) {

            darknessWaitTicks = Math.min(
                    DARKNESS_GRACE_TICKS,
                    darknessWaitTicks + 1
            );

            player.getPersistentData().putInt(
                    DARKNESS_WAIT_KEY,
                    darknessWaitTicks
            );

        } else {

            darknessWaitTicks = 0;

            player.getPersistentData().remove(
                    DARKNESS_WAIT_KEY
            );
        }

        boolean darknessExposure =
                unprotected
                        && darknessWaitTicks >= DARKNESS_GRACE_TICKS;


        Vec3 pos = player.position();

        boolean inFluid =
                level.getFluidState(
                        BlockPos.containing(
                                pos.x,
                                pos.y + 0.15,
                                pos.z
                        )
                ).getType().isSame(ModFluids.ESSENCE.get())

                        || level.getFluidState(feet)
                        .getType().isSame(
                                ModFluids.ESSENCE.get()
                        )

                        || level.getFluidState(feet)
                        .getType().isSame(
                                ModFluids.FLOWING_ESSENCE.get()
                        );

        boolean exposed = inFluid || darknessExposure;

        int ticks = player.getPersistentData()
                .getInt(TICKS_KEY);



        if (exposed) {

            ticks = Math.min(TOTAL_TICKS, ticks + 1);


            player.addEffect(
                    new MobEffectInstance(
                            MobEffects.DARKNESS,
                            80,
                            0,
                            true,
                            false
                    )
            );


            if (ticks >= TOTAL_TICKS) {

                clearCorruption(player);
                player.hurt(
                        player.damageSources().source(
                                ModDamageTypes.VOID_CORRUPTION
                        ),
                        Float.MAX_VALUE
                );

                return;
            }
        } else if (ticks > 0) {

            int recoveryElapsed =
                    player.getPersistentData()
                            .getInt(RECOVERY_KEY) + 1;

            player.getPersistentData().putInt(
                    RECOVERY_KEY,
                    recoveryElapsed
            );

            int recoveryFrom =
                    player.getPersistentData()
                            .getInt(RECOVERY_FROM_KEY);

            if (recoveryFrom <= 0) {

                recoveryFrom = ticks;

                player.getPersistentData().putInt(
                        RECOVERY_FROM_KEY,
                        recoveryFrom
                );
            }

            ticks = Math.max(
                    0,
                    recoveryFrom
                            - (int) (
                            (long) recoveryFrom
                                    * recoveryElapsed
                                    / RECOVERY_TICKS
                    )
            );
        }

        if (exposed) {

            player.getPersistentData().remove(
                    RECOVERY_KEY
            );

            player.getPersistentData().remove(
                    RECOVERY_FROM_KEY
            );
        }


        if (ticks <= 0) {

            player.getPersistentData().remove(TICKS_KEY);
            player.getPersistentData().remove(RECOVERY_KEY);
            player.getPersistentData().remove(RECOVERY_FROM_KEY);

            player.removeEffect(
                    ModEffects.VOID_CORRUPTION
            );

            return;
        }

        player.getPersistentData().putInt(
                TICKS_KEY,
                ticks
        );

        int blackHearts = Math.min(
                10,
                (ticks * 10 + TOTAL_TICKS - 1)
                        / TOTAL_TICKS
        );

        player.addEffect(
                new MobEffectInstance(
                        ModEffects.VOID_CORRUPTION,
                        40,
                        blackHearts,
                        true,
                        false,
                        false
                )
        );
    }


    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clearCorruption(player);
        }
    }

    private static void clearCorruption(ServerPlayer player) {
        player.getPersistentData().remove(TICKS_KEY);
        player.getPersistentData().remove(RECOVERY_KEY);
        player.getPersistentData().remove(RECOVERY_FROM_KEY);
        player.getPersistentData().remove(DARKNESS_WAIT_KEY);
        player.removeEffect(ModEffects.VOID_CORRUPTION);

    }

    private VoidExposureHandler() {}
}
