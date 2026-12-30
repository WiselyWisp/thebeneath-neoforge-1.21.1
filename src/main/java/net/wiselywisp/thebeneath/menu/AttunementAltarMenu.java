package net.wiselywisp.thebeneath.menu;


import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.wiselywisp.thebeneath.block.entity.custom.AttunementAltarBlockEntity;

public class AttunementAltarMenu extends AbstractContainerMenu {

    private final ContainerData data;
    private final ContainerLevelAccess access;

    public AttunementAltarMenu(int id, Inventory playerInventory) {
        this(id, playerInventory,
                new ItemStackHandler(2),
                new SimpleContainerData(1),
                ContainerLevelAccess.NULL);
    }

    public AttunementAltarMenu(
            int id,
            Inventory playerInventory,
            AttunementAltarBlockEntity altar) {

        this(id, playerInventory, altar.getItems(), altar.data,
                ContainerLevelAccess.create(
                        altar.getLevel(), altar.getBlockPos()));
    }

    private AttunementAltarMenu(
            int id,
            Inventory playerInventory,
            ItemStackHandler items,
            ContainerData data,
            ContainerLevelAccess access) {

        super(ModMenuTypes.ATTUNEMENTALTAR.get(), id);

        this.data = data;
        this.access = access;


        addSlot(new SlotItemHandler(items, 0, 20, 33));

        addSlot(new SlotItemHandler(items, 1, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });


        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory,
                        column + row * 9 + 9,
                        8 + column * 18,
                        84 + row * 18
                ));
            }
        }


        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(
                    playerInventory,
                    column,
                    8 + column * 18,
                    142
            ));
        }

        addDataSlots(data);
    }

    public int getEssence() {
        return data.get(0);
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) ->
                level.getBlockEntity(pos)
                        instanceof AttunementAltarBlockEntity
                        && player.distanceToSqr(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5
                ) <= 64.0, true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack original = ItemStack.EMPTY;

        Slot slot = slots.get(index);

        if (!slot.hasItem()) {
            return original;
        }

        ItemStack stack = slot.getItem();
        original = stack.copy();

        if (index < 2) {
            if (!moveItemStackTo(stack, 2, 38, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(Items.BOOK)) {
            if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < 29) {
            if (!moveItemStackTo(stack, 29, 38, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 2, 29, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return original;
    }
}
