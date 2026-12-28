
package net.wiselywisp.thebeneath.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import net.wiselywisp.thebeneath.TheBeneath;
import net.wiselywisp.thebeneath.item.ModItems;

@EventBusSubscriber(
        modid = TheBeneath.MOD_ID,
        value = Dist.CLIENT
)
public final class HandBellClient {

    // Our existing raised-arm pose.
    private static final HumanoidModel.ArmPose BELL_POSE =
            HumanoidModel.ArmPose.valueOf(
                    "THEBENEATH_HAND_BELL"
            );

    private HandBellClient() {
    }

    @SubscribeEvent
    public static void registerClientExtensions(
            RegisterClientExtensionsEvent event) {

        event.registerItem(
                new IClientItemExtensions() {


                    @Override
                    public HumanoidModel.ArmPose getArmPose(
                            LivingEntity entity,
                            InteractionHand hand,
                            ItemStack stack) {

                        return BELL_POSE;
                    }

                    @Override
                    public boolean applyForgeHandTransform(
                            PoseStack poseStack,
                            LocalPlayer player,
                            HumanoidArm arm,
                            ItemStack itemInHand,
                            float partialTick,
                            float equipProgress,
                            float swingProgress) {

                        float remaining =
                                player.getCooldowns()
                                        .getCooldownPercent(
                                                ModItems.HAND_BELL.get(),
                                                partialTick
                                        );

                        if (remaining > 0.0F) {

                            float progress = 1.0F - remaining;


                            float wave = (float) Math.sin(
                                    progress * Math.PI * 6.0
                            ) * (1.0F - progress);

                            float direction =
                                    arm == HumanoidArm.RIGHT
                                            ? 1.0F
                                            : -1.0F;

                            poseStack.translate(
                                    0.0,
                                    wave * 0.025,
                                    0.0
                            );

                            poseStack.mulPose(
                                    Axis.ZP.rotationDegrees(
                                            wave * 16.0F * direction
                                    )
                            );

                            poseStack.mulPose(
                                    Axis.XP.rotationDegrees(
                                            wave * 5.0F
                                    )
                            );
                        }

                        return false;
                    }
                },

                ModItems.HAND_BELL.get()
        );
    }
}
