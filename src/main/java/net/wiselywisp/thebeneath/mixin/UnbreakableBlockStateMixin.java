
package net.wiselywisp.thebeneath.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import net.wiselywisp.thebeneath.event.EmptyAttunementEvents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class UnbreakableBlockStateMixin {

    @Inject(
            method = "getDestroyProgress",
            at = @At("HEAD"),
            cancellable = true
    )
    private void thebeneath$allowAttunedMining(
            Player player,
            BlockGetter level,
            BlockPos pos,
            CallbackInfoReturnable<Float> cir) {

        BlockState state = (BlockState) (Object) this;

        if (!EmptyAttunementEvents.canMineUnbreakable(
                player, state, level, pos)) {
            return;
        }

        cir.setReturnValue(0.025F);
    }
}
