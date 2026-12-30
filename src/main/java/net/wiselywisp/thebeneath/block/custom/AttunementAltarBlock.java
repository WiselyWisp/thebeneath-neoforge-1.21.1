package net.wiselywisp.thebeneath.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.wiselywisp.thebeneath.block.entity.custom.AttunementAltarBlockEntity;
import net.wiselywisp.thebeneath.item.ModItems;

public class AttunementAltarBlock extends Block implements EntityBlock {

    public AttunementAltarBlock(Properties properties) {
        super(properties);
    }
    public static final MapCodec<AttunementAltarBlock> CODEC = simpleCodec(AttunementAltarBlock::new);


    private static final VoxelShape BASE = Block.box(4, 0, 4, 12, 2, 12);
    private static final VoxelShape CRYSTAL = Block.box(5, 3, 5, 11, 9, 11);
    private static final VoxelShape SHAPE = Shapes.or(BASE, CRYSTAL);
    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }


    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult) {

        // Use your actual registered bucket name here.
        if (!stack.is(ModItems.ESSENCE_BUCKET.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide
                && level.getBlockEntity(pos)
                instanceof AttunementAltarBlockEntity altar) {

            if (!altar.addEssence()) {
                return ItemInteractionResult.FAIL;
            }

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);

                ItemStack emptyBucket = new ItemStack(Items.BUCKET);

                if (stack.isEmpty()) {
                    player.setItemInHand(hand, emptyBucket);
                } else if (!player.getInventory().add(emptyBucket)) {
                    player.drop(emptyBucket, false);
                }
            }
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult) {

        if (!level.isClientSide
                && player instanceof ServerPlayer serverPlayer) {

            MenuProvider provider = getMenuProvider(state, level, pos);

            if (provider != null) {
                serverPlayer.openMenu(provider);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public MenuProvider getMenuProvider(
            BlockState state, Level level, BlockPos pos) {

        if (level.getBlockEntity(pos)
                instanceof AttunementAltarBlockEntity altar) {
            return altar;
        }

        return null;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AttunementAltarBlockEntity(pos, state);
    }

}
