
package net.wiselywisp.thebeneath.client;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.post.PostPipeline;
import foundry.veil.api.client.render.post.PostProcessingManager;
import foundry.veil.api.client.render.shader.uniform.ShaderUniformAccess;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.LightLayer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(
        modid = "thebeneath",
        value = Dist.CLIENT
)
public final class DarknessMistClient {

    private static final ResourceKey<Biome> DARKNESS =
            ResourceKey.create(
                    Registries.BIOME,
                    ResourceLocation.fromNamespaceAndPath(
                            "thebeneath", "darkness"
                    )
            );

    private static final ResourceLocation DIMENSION =
            ResourceLocation.fromNamespaceAndPath(
                    "thebeneath", "the_beneath"
            );

    private static final ResourceLocation PIPELINE =
            ResourceLocation.fromNamespaceAndPath(
                    "thebeneath", "darkness_mist"
            );

    // A 16 x 16 grid of 8-block cells.
    // Covers 128 x 128 blocks around the camera.
    private static final int GRID_SIZE = 16;
    private static final int CELL_SIZE = 8;

    private static final float[] biomeMask =
            new float[GRID_SIZE * GRID_SIZE];
    private static final float[] lightMask =
            new float[GRID_SIZE * GRID_SIZE];

    private static int originX = Integer.MIN_VALUE;
    private static int originZ = Integer.MIN_VALUE;

    private static long lastRefresh = Long.MIN_VALUE;
    private static ClientLevel cachedLevel;

    private static boolean hasDarknessNearby = false;

    private DarknessMistClient() {
    }

    private static void updateBiomeMask(
            ClientLevel level,
            BlockPos cameraPos) {

        int newOriginX =
                (Math.floorDiv(cameraPos.getX(), CELL_SIZE)
                        - GRID_SIZE / 2) * CELL_SIZE;

        int newOriginZ =
                (Math.floorDiv(cameraPos.getZ(), CELL_SIZE)
                        - GRID_SIZE / 2) * CELL_SIZE;

        long tick = level.getGameTime();

        // Avoid scanning all biome samples every frame.
        if (cachedLevel == level
                && originX == newOriginX
                && originZ == newOriginZ
                && tick >= lastRefresh
                && tick - lastRefresh < 6) {
            return;
        }

        cachedLevel = level;
        originX = newOriginX;
        originZ = newOriginZ;
        lastRefresh = tick;

        hasDarknessNearby = false;

        BlockPos.MutableBlockPos sample =
                new BlockPos.MutableBlockPos();


        for (int z = 0; z < GRID_SIZE; z++) {
            for (int x = 0; x < GRID_SIZE; x++) {

                int worldX =
                        originX + x * CELL_SIZE
                                + CELL_SIZE / 2;

                int worldZ =
                        originZ + z * CELL_SIZE
                                + CELL_SIZE / 2;

                int index = z * GRID_SIZE + x;

                sample.set(worldX, 40, worldZ);

                boolean loaded = level.hasChunkAt(sample);

                boolean darkness = loaded
                        && level.getBiome(sample).is(DARKNESS);

                biomeMask[index] = darkness ? 1.0F : 0.0F;

                if (darkness) {
                    hasDarknessNearby = true;
                }

                // Read BLOCK light, not sky light.
                int maxLight = 0;

                if (loaded) {

                    // Sample several heights inside the fog.
                    for (int y = 40; y <= 44; y += 2) {

                        sample.set(worldX, y, worldZ);

                        int brightness = level.getBrightness(
                                LightLayer.BLOCK,
                                sample
                        );

                        maxLight = Math.max(
                                maxLight,
                                brightness
                        );
                    }
                }

                lightMask[index] = (float) maxLight;
            }
        }

    }

    @SubscribeEvent
    public static void onRenderLevel(
            RenderLevelStageEvent event) {

        if (event.getStage() !=
                RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        // Run only inside The Beneath dimension.
        // Do NOT require the camera to be in Darkness. Pretty Please work this time
        if (!minecraft.level.dimension()
                .location().equals(DIMENSION)) {
            return;
        }

        BlockPos cameraPos = BlockPos.containing(
                event.getCamera().getPosition()
        );

        updateBiomeMask(minecraft.level, cameraPos);

        if (!hasDarknessNearby) {
            return;
        }

        PostProcessingManager manager =
                VeilRenderSystem.renderer()
                        .getPostProcessingManager();

        PostPipeline pipeline =
                manager.getPipeline(PIPELINE);

        if (pipeline == null) {
            return;
        }


        ShaderUniformAccess maskOrigin =
                pipeline.getUniform("DarknessMaskOrigin");

        if (maskOrigin != null) {
            maskOrigin.setVector(
                    (float) originX,
                    (float) originZ
            );
        }

        // Send the nearby Darkness biome cells.
        ShaderUniformAccess maskUniform =
                pipeline.getUniform("DarknessMask");

        // Some shader drivers expose array names
        // using the [0] suffix.
        if (maskUniform == null) {
            maskUniform =
                    pipeline.getUniform("DarknessMask[0]");
        }

        if (maskUniform != null) {
            maskUniform.setFloats(biomeMask);
        }
        ShaderUniformAccess lightUniform =
                pipeline.getUniform("DarknessLight");

        if (lightUniform == null) {
            lightUniform =
                    pipeline.getUniform("DarknessLight[0]");
        }

        if (lightUniform != null) {
            lightUniform.setFloats(lightMask);
        }
        manager.runPipeline(pipeline);
    }
}
