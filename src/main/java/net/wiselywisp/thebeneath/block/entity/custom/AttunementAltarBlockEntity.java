package net.wiselywisp.thebeneath.block.entity.custom;


import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.wiselywisp.thebeneath.block.entity.ModBlockEntities;
import net.wiselywisp.thebeneath.menu.AttunementAltarMenu;

public class AttunementAltarBlockEntity extends BlockEntity
        implements MenuProvider {

    public static final int MAX_ESSENCE = 8;

    private static final ResourceKey<Enchantment> EMPTY_ATTUNEMENT =
            ResourceKey.create(
                    Registries.ENCHANTMENT,
                    ResourceLocation.fromNamespaceAndPath(
                            "thebeneath", "empty_attunement")
            );

    private int essence = 0;
    private boolean crafting = false;


    private final ItemStackHandler items = new ItemStackHandler(2) {

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.is(Items.BOOK);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 1 ? 1 : 64;
        }

        @Override
        protected void onContentsChanged(int slot) {
            sync();

            if (slot == 0) {
                tryCraft();
            }
        }
    };


    public final ContainerData data = new ContainerData() {

        @Override
        public int get(int index) {
            return index == 0 ? essence : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                essence = Math.max(0,
                        Math.min(MAX_ESSENCE, value));
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public AttunementAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ATTUNEMENTALTAR.get(), pos, state);
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public int getEssence() {
        return essence;
    }

    public boolean addEssence() {
        if (level == null || level.isClientSide
                || essence >= MAX_ESSENCE) {
            return false;
        }

        essence++;
        sync();
        tryCraft();

        return true;
    }

    private void tryCraft() {
        if (crafting || level == null || level.isClientSide) {
            return;
        }

        if (essence < MAX_ESSENCE) {
            return;
        }

        if (!items.getStackInSlot(1).isEmpty()) {
            return;
        }

        ItemStack input = items.getStackInSlot(0);

        if (!input.is(Items.BOOK)) {
            return;
        }

        var enchantment = level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(EMPTY_ATTUNEMENT)
                .orElse(null);

        if (enchantment == null) {
            return;
        }

        ItemStack result = EnchantedBookItem.createForEnchantment(
                new EnchantmentInstance(enchantment, 1)
        );

        crafting = true;

        try {
            ItemStack remaining = input.copy();
            remaining.shrink(1);

            items.setStackInSlot(0, remaining);
            items.setStackInSlot(1, result);

            essence = 0;
            sync();
        } finally {
            crafting = false;
        }
    }

    private void sync() {
        setChanged();

        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    2
            );
        }
    }

    @Override
    protected void saveAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries) {

        super.saveAdditional(tag, registries);

        tag.putInt("Essence", essence);
        tag.put("Inventory", items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries) {

        super.loadAdditional(tag, registries);

        essence = Math.max(0,
                Math.min(MAX_ESSENCE, tag.getInt("Essence")));

        if (tag.contains("Inventory")) {
            items.deserializeNBT(
                    registries,
                    tag.getCompound("Inventory")
            );
        }
    }

    @Override
    public CompoundTag getUpdateTag(
            HolderLookup.Provider registries) {

        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Attunement Altar");
    }

    @Override
    public AbstractContainerMenu createMenu(
            int id, Inventory inventory, Player player) {

        return new AttunementAltarMenu(id, inventory, this);
    }
}
