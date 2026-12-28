package net.wiselywisp.thebeneath.block.custom;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.wiselywisp.thebeneath.block.entity.custom.VoidGatewayBlockEntity;

public class VoidGatewayBlock extends EndGatewayBlock {

    public static final MapCodec<EndGatewayBlock> CODEC =
            simpleCodec(VoidGatewayBlock::new);

    public VoidGatewayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<EndGatewayBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state) {

        return new VoidGatewayBlockEntity(pos, state);
    }
}