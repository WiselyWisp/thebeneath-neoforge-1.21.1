
package net.wiselywisp.thebeneath.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.wiselywisp.thebeneath.item.ModItems;

public final class HandBellPoseParameters {

    public static final EnumProxy<HumanoidModel.ArmPose>
            HAND_BELL_POSE = new EnumProxy<>(
            HumanoidModel.ArmPose.class,
            false,
            (IArmPoseTransformer) (model, entity, arm) -> {
                float ring = 0.0F;

                InteractionHand armHand =
                        arm == entity.getMainArm()
                                ? InteractionHand.MAIN_HAND
                                : InteractionHand.OFF_HAND;

                if (entity.swinging
                        && entity.swingingArm == armHand
                        && entity.getItemInHand(armHand)
                        .is(ModItems.HAND_BELL.get())) {

                    float progress = entity.getAttackAnim(0.0F);


                    ring = (float) Math.sin(
                            progress * Math.PI * 4.0
                    ) * (1.0F - progress);
                }
                if (arm == HumanoidArm.RIGHT) {

                    model.rightArm.xRot = -1.15F + ring * 0.18F;
                    model.rightArm.yRot = -0.25F;
                    model.rightArm.zRot = 0.05F + ring * 0.12F;

                } else {

                    model.leftArm.xRot = -1.15F + ring * 0.18F;
                    model.leftArm.yRot = 0.25F;
                    model.leftArm.zRot = -0.05F - ring * 0.12F;
                }
            }
    );

    private HandBellPoseParameters() {
    }
}
