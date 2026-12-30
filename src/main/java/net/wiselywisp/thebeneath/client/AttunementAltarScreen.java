package net.wiselywisp.thebeneath.client;


import foundry.veil.api.client.render.VeilRenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.fml.ModList;
import net.wiselywisp.thebeneath.menu.AttunementAltarMenu;
import com.mojang.blaze3d.vertex.VertexConsumer;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Matrix4f;

public class AttunementAltarScreen
        extends AbstractContainerScreen<AttunementAltarMenu> {

    private boolean checkedEssenceAnimation = false;

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    "thebeneath",
                    "textures/gui/attunementaltar.png"
            );
    private static final ResourceLocation ESSENCE_RENDER_TYPE =
            ResourceLocation.fromNamespaceAndPath(
                    "thebeneath",
                    "attunementaltar_essence"
            );
    private static final ResourceLocation VOID_FLUID_SHADER =
            ResourceLocation.fromNamespaceAndPath(
                    "thebeneath",
                    "void_fluid"
            );

    private final long animationStartNanos = System.nanoTime();
    private static final ResourceLocation ESSENCE_FLUID =
            ResourceLocation.fromNamespaceAndPath(
                    "thebeneath",
                    "essence_of_the_void"
            );


    private void updateEssenceShaderPhase() {

        var shader = VeilRenderSystem.renderer()
                .getShaderManager()
                .getShader(VOID_FLUID_SHADER);

        if (shader == null) {
            return;
        }

        var phaseUniform = shader.getUniform("VoidPhase");

        if (phaseUniform == null) {
            return;
        }

        float seconds = (System.nanoTime() - animationStartNanos)
                / 1_000_000_000.0F;

        phaseUniform.setFloat(seconds * 0.5F);
    }

    public AttunementAltarScreen(
            AttunementAltarMenu menu,
            Inventory inventory,
            Component title) {

        super(menu, inventory, title);

        this.imageWidth = 176;
        this.imageHeight = 166;

        this.titleLabelX = 8;
        this.titleLabelY = 3;

        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {


        int x = this.leftPos;
        int y = this.topPos;

        graphics.blit(
                TEXTURE,
                x, y,
                0, 0,
                this.imageWidth,
                this.imageHeight,
                256, 256
        );


        renderEssence(graphics, partialTick);
    }
    private static final class SodiumCompat {

        private static void markActive(TextureAtlasSprite sprite) {
            net.caffeinemc.mods.sodium.api.texture.SpriteUtil
                    .INSTANCE.markSpriteActive(sprite);
        }

        private static boolean isAnimated(TextureAtlasSprite sprite) {
            return net.caffeinemc.mods.sodium.api.texture.SpriteUtil
                    .INSTANCE.hasAnimation(sprite);
        }
    }


    private void keepEssenceTexturesAnimated(Fluid fluid) {

        if (!ModList.get().isLoaded("sodium")) {
            return;
        }

        IClientFluidTypeExtensions extensions =
                IClientFluidTypeExtensions.of(fluid);

        var atlas = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        ResourceLocation stillTexture =
                extensions.getStillTexture();

        ResourceLocation flowingTexture =
                extensions.getFlowingTexture();

        if (!checkedEssenceAnimation) {

            if (stillTexture != null) {

                TextureAtlasSprite stillSprite =
                        atlas.apply(stillTexture);

                System.out.println(
                        "[Attunement Altar] Still texture: "
                                + stillTexture
                                + " | Animated: "
                                + SodiumCompat.isAnimated(stillSprite)
                );
            }

            if (flowingTexture != null) {

                TextureAtlasSprite flowingSprite =
                        atlas.apply(flowingTexture);

                System.out.println(
                        "[Attunement Altar] Flowing texture: "
                                + flowingTexture
                                + " | Animated: "
                                + SodiumCompat.isAnimated(flowingSprite)
                );
            }

            checkedEssenceAnimation = true;
        }

        if (stillTexture != null) {

            TextureAtlasSprite stillSprite =
                    atlas.apply(stillTexture);

            SodiumCompat.markActive(stillSprite);
        }

        if (flowingTexture != null) {

            TextureAtlasSprite flowingSprite =
                    atlas.apply(flowingTexture);

            SodiumCompat.markActive(flowingSprite);
        }
    }


    private void renderEssence(GuiGraphics graphics, float partialTick) {
        int essence = menu.getEssence();

        if (essence <= 0) {
            return;
        }

        int left = this.leftPos + 55;
        int top = this.topPos + 14;
        int right = this.leftPos + 119;
        int bottom = this.topPos + 68;

        int boxWidth = right - left;
        int boxHeight = bottom - top;

        int filledHeight = Math.round(boxHeight * (essence / 8.0F));
        int fillTop = bottom - filledHeight;

        RenderType renderType = VeilRenderType.get(ESSENCE_RENDER_TYPE);
        if (renderType == null) {
            return;
        }

        Fluid fluid = BuiltInRegistries.FLUID.get(ESSENCE_FLUID);
        if (fluid == Fluids.EMPTY) {
            return;
        }

        ResourceLocation fluidTexture =
                IClientFluidTypeExtensions.of(fluid).getStillTexture();

        if (fluidTexture == null) {
            return;
        }

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(fluidTexture);
        keepEssenceTexturesAnimated(fluid);
        float time = (Minecraft.getInstance().player != null
                ? Minecraft.getInstance().player.tickCount + partialTick
                : partialTick);

        float scroll = (time * 0.6F) % boxHeight;

        graphics.flush();

        updateEssenceShaderPhase();

        graphics.enableScissor(left, fillTop, right, bottom);

        try {
            VertexConsumer vertices = graphics.bufferSource().getBuffer(renderType);
            Matrix4f matrix = graphics.pose().last().pose();

            drawEssenceQuad(vertices, matrix, sprite,
                    left, top - scroll,
                    right, top - scroll + boxHeight);

            drawEssenceQuad(vertices, matrix, sprite,
                    left, top - scroll + boxHeight,
                    right, top - scroll + (boxHeight * 2.0F));

            graphics.flush();
        } finally {
            graphics.disableScissor();
        }
    }

    private void drawEssenceQuad(
            VertexConsumer vertices,
            Matrix4f matrix,
            TextureAtlasSprite sprite,
            float left,
            float top,
            float right,
            float bottom) {

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        vertices.addVertex(matrix, left, top, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u0, v0)
                .setLight(0xF000F0)
                .setNormal(0, 0, 1);

        vertices.addVertex(matrix, left, bottom, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u0, v1)
                .setLight(0xF000F0)
                .setNormal(0, 0, 1);

        vertices.addVertex(matrix, right, bottom, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u1, v1)
                .setLight(0xF000F0)
                .setNormal(0, 0, 1);

        vertices.addVertex(matrix, right, top, 0)
                .setColor(255, 255, 255, 255)
                .setUv(u1, v0)
                .setLight(0xF000F0)
                .setNormal(0, 0, 1);
    }


    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick) {

        this.renderBackground(
                graphics,
                mouseX,
                mouseY,
                partialTick
        );

        super.render(
                graphics,
                mouseX,
                mouseY,
                partialTick
        );

        this.renderTooltip(
                graphics,
                mouseX,
                mouseY
        );
    }
}
