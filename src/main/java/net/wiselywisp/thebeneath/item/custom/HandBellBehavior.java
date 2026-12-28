
package net.wiselywisp.thebeneath.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;

import net.wiselywisp.thebeneath.block.ModBlocks;
import net.wiselywisp.thebeneath.entity.ModEntities;
import net.wiselywisp.thebeneath.entity.VoidWanderer;
import net.wiselywisp.thebeneath.world.dimension.ModDimensions;

import java.util.Map;
import java.util.WeakHashMap;

public final class HandBellBehavior {

    private static final TagKey<Structure> EXITS =
            TagKey.create(
                    Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(
                            "thebeneath",
                            "hand_bell_exits"
                    )
            );


    private static final int SEARCH_RADIUS = 64;

    private static final int SEARCH_CACHE_TICKS = 200;

    private static final double PITCH_DISTANCE = 700.0;

    private static final int SPAM_WINDOW = 80;
    private static final float BASE_ATTRACTION = 0.04F;
    private static final float MAX_ATTRACTION = 0.20F;

    private static final String LAST_RING =
            "thebeneath_last_bell_ring";

    private static final String RING_STREAK =
            "thebeneath_bell_streak";

    private static final Map<ServerPlayer, ExitCache>
            EXIT_CACHE = new WeakHashMap<>();

    private record ExitCache(
            ServerLevel world,
            BlockPos searchOrigin,
            long expiresAt,
            BlockPos result
    ) {
    }

    private HandBellBehavior() {
    }

    public static void ring(
            ServerLevel level,
            ServerPlayer player) {

        if (!level.dimension().equals(
                ModDimensions.THE_BENEATH_LEVEL_KEY)) {

            playBell(level, player, 1.0F);
            return;
        }

        BlockPos exit = findNearestExit(level, player);

        float pitch = 0.70F;

        if (exit != null) {


            double dx = exit.getX() - player.getX();
            double dz = exit.getZ() - player.getZ();

            double distance = Math.sqrt(
                    dx * dx + dz * dz
            );

            double proximity = Math.max(
                    0.0,
                    1.0 - distance / PITCH_DISTANCE
            );


            pitch = 0.70F
                    + (float) proximity * 1.15F;
        }

        playBell(level, player, pitch);

        if (!player.isCreative()
                && !player.isSpectator()) {

            float chance = updateAttractionChance(
                    level,
                    player
            );

            if (level.random.nextFloat() < chance) {
                attractVoidWanderer(level, player);
            }
        }
    }

    private static void playBell(
            ServerLevel level,
            ServerPlayer player,
            float pitch) {

        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.BELL_BLOCK,
                SoundSource.PLAYERS,
                1.0F,
                pitch
        );
    }

    private static BlockPos findNearestExit(
            ServerLevel level,
            ServerPlayer player) {

        long now = level.getGameTime();
        BlockPos origin = player.blockPosition();

        ExitCache cached = EXIT_CACHE.get(player);

        if (cached != null
                && cached.world() == level
                && now < cached.expiresAt()
                && cached.searchOrigin()
                .distSqr(origin) < 96.0 * 96.0) {

            return cached.result();
        }


        BlockPos result = level.findNearestMapStructure(
                EXITS,
                origin,
                SEARCH_RADIUS,
                false
        );

        EXIT_CACHE.put(
                player,
                new ExitCache(
                        level,
                        origin.immutable(),
                        now + SEARCH_CACHE_TICKS,
                        result
                )
        );

        return result;
    }

    private static float updateAttractionChance(
            ServerLevel level,
            ServerPlayer player) {

        CompoundTag data = player.getPersistentData();

        long now = level.getGameTime();

        long previous = data.getLong(LAST_RING);


        boolean spamming =
                data.contains(LAST_RING)
                        && now >= previous
                        && now - previous <= SPAM_WINDOW;

        int streak = spamming
                ? Math.min(
                10,
                data.getInt(RING_STREAK) + 1
        )
                : 1;

        data.putLong(LAST_RING, now);
        data.putInt(RING_STREAK, streak);

        return Math.min(
                MAX_ATTRACTION,
                BASE_ATTRACTION + (streak - 1) * 0.02F
        );
    }

    private static void attractVoidWanderer(
            ServerLevel level,
            ServerPlayer player) {

        AABB area = new AABB(
                player.blockPosition()
        ).inflate(96.0);

        if (!level.getEntitiesOfClass(
                VoidWanderer.class,
                area,
                entity -> entity.isAlive()
        ).isEmpty()) {
            return;
        }


        for (int attempt = 0; attempt < 16; attempt++) {

            double angle =
                    level.random.nextDouble()
                            * Math.PI * 2.0;

            double radius =
                    24.0 + level.random.nextDouble()
                            * 16.0;

            int x = player.getBlockX()
                    + (int) Math.round(
                    Math.cos(angle) * radius
            );

            int z = player.getBlockZ()
                    + (int) Math.round(
                    Math.sin(angle) * radius
            );

            BlockPos sample = new BlockPos(
                    x,
                    player.getBlockY(),
                    z
            );

            if (!level.hasChunkAt(sample)) {
                continue;
            }

            int maxY = Math.min(
                    level.getMaxBuildHeight() - 3,
                    player.getBlockY() + 12
            );

            int minY = Math.max(
                    level.getMinBuildHeight() + 1,
                    player.getBlockY() - 12
            );

            for (int y = maxY; y >= minY; y--) {

                BlockPos feet = new BlockPos(x, y, z);

                BlockState floor =
                        level.getBlockState(feet.below());

                if (!level.getWorldBorder()
                        .isWithinBounds(feet)) {
                    continue;
                }

                if (!floor.isFaceSturdy(
                        level,
                        feet.below(),
                        Direction.UP
                )) {
                    continue;
                }

                if (floor.is(
                        ModBlocks.BRITTLE_BEDROCK.get()
                )) {
                    continue;
                }

                if (!level.getBlockState(feet).isAir()
                        || !level.getBlockState(
                        feet.above()
                ).isAir()
                        || !level.getFluidState(
                        feet
                ).isEmpty()) {
                    continue;
                }

                VoidWanderer wanderer =
                        ModEntities.VOID_WANDERER.get()
                                .create(level);

                if (wanderer == null) {
                    return;
                }

                wanderer.moveTo(
                        x + 0.5,
                        y,
                        z + 0.5,
                        level.random.nextFloat() * 360.0F,
                        0.0F
                );

                if (!level.noCollision(wanderer)) {
                    continue;
                }


                level.addFreshEntity(wanderer);
                return;
            }
        }
    }
}
