package com.example.shulkeritemod.menu;

import com.example.shulkeritemod.ModBlocks;
import com.example.shulkeritemod.ModMenuTypes;
import com.example.shulkeritemod.block.entity.CrystalExtractorBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CrystalExtractorMenu extends AbstractContainerMenu {

    private final Container blockInventory;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** Client-side network constructor (called by MenuType factory). */
    public CrystalExtractorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(2),
                new SimpleContainerData(1), ContainerLevelAccess.NULL);
    }

    /** Server-side constructor (called from the block entity). */
    public CrystalExtractorMenu(int containerId, Inventory playerInventory,
                                CrystalExtractorBlockEntity be,
                                ContainerLevelAccess access) {
        this(containerId, playerInventory, be, be.dataAccess, access);
    }

    private CrystalExtractorMenu(int containerId, Inventory playerInventory,
                                 Container blockInventory, ContainerData data,
                                 ContainerLevelAccess access) {
        super(ModMenuTypes.CRYSTAL_EXTRACTOR.get(), containerId);
        this.blockInventory = blockInventory;
        this.data = data;
        this.access = access;

        checkContainerSize(blockInventory, 2);

        // Block slots
        addSlot(new Slot(blockInventory, CrystalExtractorBlockEntity.SLOT_INPUT,  56, 35));
        addSlot(new Slot(blockInventory, CrystalExtractorBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });

        // Player inventory (3 rows)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Player hotbar
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public int getProgress() { return data.get(0); }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player, ModBlocks.CRYSTAL_EXTRACTOR.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return result;

        ItemStack stack = slot.getItem();
        result = stack.copy();

        // From block inventory → player inventory
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;
        }
        // From player inventory → input slot
        else {
            if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        return result;
    }
}
