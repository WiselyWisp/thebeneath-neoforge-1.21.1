

package net.wiselywisp.thebeneath.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GameMasterBlock;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.EquipmentSlot;

@EventBusSubscriber(modid = "thebeneath")
public class EmptyAttunementEvents {

    private static final ResourceKey<Enchantment> EMPTY_ATTUNEMENT =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(
                            "thebeneath", "empty_attunement"
                    )
            );

    private static final Map<ServerLevel, BreakCache> CACHES =
            new WeakHashMap<>();

    private static class PendingBreak {

        final BlockPos minedPos;
        final Block block;
        final ItemStack result;
        final long tick;

        boolean dropped = false;

        PendingBreak(
                BlockPos minedPos,
                Block block,
                ItemStack result,
                long tick) {

            this.minedPos = minedPos.immutable();
            this.block = block;
            this.result = result;
            this.tick = tick;
        }
    }
    private static final Map<ServerLevel, List<PendingSpawnerRestore>>
            PENDING_SPAWNERS = new WeakHashMap<>();

    private record PendingSpawnerRestore(
            BlockPos pos,
            CompoundTag data
    ) {}

    public static boolean canMineUnbreakable(
            Player player,
            BlockState state,
            BlockGetter level,
            BlockPos pos) {

        if (!(level instanceof Level world)) {
            return false;
        }


        if (player.isCreative()
                || player.isSpectator()
                || !player.getAbilities().mayBuild) {
            return false;
        }

        ItemStack tool = player.getMainHandItem();

        if (!tool.is(ItemTags.PICKAXES)) {
            return false;
        }

        if (state.getDestroySpeed(level, pos) >= 0.0F) {
            return false;
        }

        if (state.getBlock() instanceof GameMasterBlock) {
            return false;
        }

        if (state.getBlock().asItem() == Items.AIR) {
            return false;
        }

        Holder<Enchantment> enchantment =
                world.registryAccess()
                        .registryOrThrow(Registries.ENCHANTMENT)
                        .getHolder(EMPTY_ATTUNEMENT)
                        .orElse(null);

        if (enchantment == null) {
            return false;
        }

        return tool.getEnchantmentLevel(enchantment) >= 2;
    }

    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {

        if (canMineUnbreakable(
                event.getEntity(),
                event.getTargetBlock(),
                event.getLevel(),
                event.getPos())) {

            event.setCanHarvest(true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        List<PendingSpawnerRestore> pending =
                PENDING_SPAWNERS.remove(level);

        if (pending == null || pending.isEmpty()) {
            return;
        }

        for (PendingSpawnerRestore restore : pending) {

            BlockPos pos = restore.pos();

            if (!level.getBlockState(pos).is(Blocks.SPAWNER)) {
                continue;
            }

            if (!(level.getBlockEntity(pos)
                    instanceof SpawnerBlockEntity spawner)) {
                continue;
            }

            spawner.loadWithComponents(
                    restore.data().copy(),
                    level.registryAccess()
            );

            spawner.setChanged();

            level.sendBlockUpdated(
                    pos,
                    level.getBlockState(pos),
                    level.getBlockState(pos),
                    3
            );

            System.out.println(
                    "[Empty Attunement] Restored spawner at " + pos
            );
        }
    }

    @SubscribeEvent
    public static void onSpawnerPlaced(BlockEvent.EntityPlaceEvent event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!event.getPlacedBlock().is(Blocks.SPAWNER)) {
            return;
        }

        ItemStack stack = ItemStack.EMPTY;

        for (ItemStack held : new ItemStack[]{
                player.getMainHandItem(),
                player.getOffhandItem()
        }) {

            if (!held.is(Items.SPAWNER)) {
                continue;
            }

            CustomData marker = held.get(DataComponents.CUSTOM_DATA);

            if (marker != null
                    && marker.copyTag().getBoolean(
                    "thebeneath:attuned_spawner")) {

                stack = held;
                break;
            }
        }

        if (stack.isEmpty()) {
            return;
        }

        CustomData savedData =
                stack.get(DataComponents.BLOCK_ENTITY_DATA);

        if (savedData == null || savedData.isEmpty()) {
            return;
        }

        PENDING_SPAWNERS
                .computeIfAbsent(level, ignored -> new ArrayList<>())
                .add(new PendingSpawnerRestore(
                        event.getPos().immutable(),
                        savedData.copyTag()
                ));
    }

    private static class BreakCache {

        long tick = Long.MIN_VALUE;

        final Map<BlockPos, PendingBreak> positions =
                new HashMap<>();

        void update(ServerLevel level) {
            if (tick != level.getGameTime()) {
                tick = level.getGameTime();
                positions.clear();
            }
        }
    }

    private static BreakCache getCache(ServerLevel level) {
        BreakCache cache = CACHES.computeIfAbsent(
                level, ignored -> new BreakCache()
        );

        cache.update(level);
        return cache;
    }

    public static boolean isPreserving(
            ServerLevel level,
            BlockPos pos) {

        return getCache(level).positions.containsKey(pos);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        if (event.isCanceled() || player.isCreative()) {
            return;
        }

        ItemStack tool = player.getMainHandItem();

        if (!tool.is(ItemTags.PICKAXES)) {
            return;
        }

        Holder<Enchantment> enchantment =
                level.registryAccess()
                        .registryOrThrow(Registries.ENCHANTMENT)
                        .getHolder(EMPTY_ATTUNEMENT)
                        .orElse(null);

        if (enchantment == null
                || tool.getEnchantmentLevel(enchantment) <= 0) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState state = event.getState();

        if (state.getBlock().asItem() == Items.AIR) {
            return;
        }

        ItemStack result =
                new ItemStack(state.getBlock().asItem(), 1);

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity != null) {

            blockEntity.saveToItem(
                    result,
                    level.registryAccess()
            );
            if (blockEntity instanceof SpawnerBlockEntity) {

                CustomData.update(
                        DataComponents.CUSTOM_DATA,
                        result,
                        tag -> tag.putBoolean(
                                "thebeneath:attuned_spawner",
                                true
                        )
                );
            }
            if (blockEntity instanceof Container container
                    && !(blockEntity instanceof ShulkerBoxBlockEntity)) {

                container.clearContent();
            }

            System.out.println(
                    "[Empty Attunement] Saved block entity data: "
                            + result.get(DataComponents.BLOCK_ENTITY_DATA)
            );
        }

        PendingBreak pending = new PendingBreak(
                pos,
                state.getBlock(),
                result,
                level.getGameTime()
        );

        BreakCache cache = getCache(level);

        cache.positions.put(pos.immutable(), pending);

        BlockPos other = getOtherHalf(state, pos);

        if (other != null) {
            cache.positions.put(other.immutable(), pending);
        }
    }

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {

        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();

        PendingBreak pending = getCache(level).positions.get(pos);

        if (pending == null) {
            return;
        }

        if (pending.tick != level.getGameTime()
                || event.getState().getBlock() != pending.block) {
            return;
        }

        event.getDrops().clear();
        event.setDroppedExperience(0);

        if (!pos.equals(pending.minedPos)) {
            return;
        }

        if (pending.dropped) {
            return;
        }

        pending.dropped = true;

        if (event.getBreaker() instanceof ServerPlayer player
                && canMineUnbreakable(
                player,
                event.getState(),
                level,
                pos)) {

            ItemStack pickaxe = player.getMainHandItem();

            if (pickaxe.isDamageableItem()) {

                int durabilityCost = Math.max(
                        1,
                        (int) Math.ceil(
                                pickaxe.getMaxDamage() * 0.10D
                        )
                );

                int newDamage =
                        pickaxe.getDamageValue() + durabilityCost;

                if (newDamage >= pickaxe.getMaxDamage()) {

                    player.onEquippedItemBroken(
                            pickaxe.getItem(),
                            EquipmentSlot.MAINHAND
                    );

                    pickaxe.shrink(1);

                } else {

                    pickaxe.setDamageValue(newDamage);
                }
            }
        }


        ItemEntity drop = new ItemEntity(
                level,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                pending.result.copy()
        );

        event.getDrops().add(drop);

        System.out.println(
                "[Empty Attunement] Dropped one: "
                        + pending.result.getItem()
        );
    }


    private static BlockPos getOtherHalf(
            BlockState state,
            BlockPos pos) {

        if (state.getBlock() instanceof DoorBlock) {

            return state.getValue(DoorBlock.HALF)
                    == DoubleBlockHalf.LOWER
                    ? pos.above()
                    : pos.below();
        }

        if (state.getBlock() instanceof DoublePlantBlock) {

            return state.getValue(DoublePlantBlock.HALF)
                    == DoubleBlockHalf.LOWER
                    ? pos.above()
                    : pos.below();
        }

        if (state.getBlock() instanceof BedBlock) {

            return state.getValue(BedBlock.PART)
                    == BedPart.FOOT
                    ? pos.relative(state.getValue(BedBlock.FACING))
                    : pos.relative(
                    state.getValue(BedBlock.FACING)
                            .getOpposite()
            );
        }

        return null;
    }
}
