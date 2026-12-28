package net.wiselywisp.thebeneath.block.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class VoidGatewayBlockEntity
        extends TheEndGatewayBlockEntity {

    public VoidGatewayBlockEntity(
            BlockPos pos,
            BlockState state) {

        super(pos, state);
    }


    @Override
    public float getSpawnPercent(float partialTicks) {
        return 0.0F;
    }

    @Override
    public float getCooldownPercent(float partialTicks) {
        return 0.0F;
    }
}