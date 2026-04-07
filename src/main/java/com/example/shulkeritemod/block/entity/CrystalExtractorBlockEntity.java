package com.example.shulkeritemod.block.entity;

import com.example.shulkeritemod.ModBlockEntityTypes;
import com.example.shulkeritemod.ModItems;
import com.example.shulkeritemod.ModSounds;
import com.example.shulkeritemod.block.CrystalExtractorBlock;
import com.example.shulkeritemod.menu.CrystalExtractorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class CrystalExtractorBlockEntity extends BaseContainerBlockEntity {
    public static final int SLOT_INPUT  = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int PROCESSING_TICKS = 100;

    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);

    private int ticksProcessed = 0;
    boolean cranking = false;          // package-visible for BER
    private @Nullable UUID crankerId  = null;
    private @Nullable BlockPos crankPos = null;
    private int soundTick = 0;

    /** Syncs progress (index 0) to the open menu on the client. */
    public final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int i)            { return i == 0 ? ticksProcessed : 0; }
        @Override public void set(int i, int v)    { if (i == 0) ticksProcessed = v; }
        @Override public int getCount()            { return 1; }
    };

    public CrystalExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.CRYSTAL_EXTRACTOR.get(), pos, state);
    }

    // ── Public accessors (used by BER) ────────────────────────────────────────

    public boolean isCranking()      { return cranking; }
    public int getTicksProcessed()   { return ticksProcessed; }

    // ── Tick ──────────────────────────────────────────────────────────────────

    public static void tick(Level level, BlockPos pos, BlockState state,
                            CrystalExtractorBlockEntity be) {
        if (!be.cranking || be.crankerId == null || be.crankPos == null) return;

        Player player = level.getPlayerByUUID(be.crankerId);
        if (!(player instanceof ServerPlayer sp)) {
            be.setCranking(false, level, pos, state);
            return;
        }

        // Allow cranking to continue while the Crystal Extractor GUI is open
        // (so the progress bar is visible); otherwise require looking at crank.
        boolean hasGuiOpen = sp.containerMenu instanceof CrystalExtractorMenu;
        if (!hasGuiOpen && !isLookingAt(sp, be.crankPos)) {
            be.setCranking(false, level, pos, state);
            return;
        }

        ItemStack input = be.items.get(SLOT_INPUT);
        if (input.isEmpty() || !input.is(ModItems.RAW_SHULKERITE.get())) {
            be.ticksProcessed = 0;
            return;
        }

        // ── Sounds ────────────────────────────────────────────────────────────
        be.soundTick++;
        if (be.soundTick % 20 == 0) {
            level.playSound(null, pos, ModSounds.CRYSTAL_EXTRACTOR_CRANKING.get(),
                    SoundSource.BLOCKS, 0.6f, 1.0f);
        }
        if (be.soundTick % 8 == 0) {
            level.playSound(null, pos, SoundEvents.WOOD_HIT,
                    SoundSource.BLOCKS, 0.4f, 0.85f + level.getRandom().nextFloat() * 0.3f);
        }

        // ── Progress ──────────────────────────────────────────────────────────
        be.ticksProcessed++;
        if (be.ticksProcessed >= PROCESSING_TICKS) {
            input.shrink(1);
            ItemStack output = be.items.get(SLOT_OUTPUT);
            if (output.isEmpty()) {
                be.items.set(SLOT_OUTPUT, new ItemStack(ModItems.CRUSHED_SHULKERITE_CRYSTAL.get()));
            } else if (output.is(ModItems.CRUSHED_SHULKERITE_CRYSTAL.get())
                    && output.getCount() < output.getMaxStackSize()) {
                output.grow(1);
            }
            be.ticksProcessed = 0;
            be.setChanged();
            level.playSound(null, pos, ModSounds.CRYSTAL_EXTRACTOR_COMPLETE.get(),
                    SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }

    private void setCranking(boolean value, Level level, BlockPos pos, BlockState state) {
        if (cranking != value) {
            cranking = value;
            if (!value) crankerId = null;
            setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isLookingAt(ServerPlayer player, BlockPos target) {
        double reach = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 1.0;
        HitResult hit = player.pick(reach, 1.0f, false);
        return hit.getType() == HitResult.Type.BLOCK
                && ((BlockHitResult) hit).getBlockPos().equals(target);
    }

    // ── Crank control (called from CrystalExtractorCrankBlock) ───────────────

    public void startCranking(UUID playerId, BlockPos crank) {
        if (!cranking) {
            cranking    = true;
            crankerId   = playerId;
            crankPos    = crank;
            soundTick   = 0;
            setChanged();
            if (level != null)
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // ── Container ─────────────────────────────────────────────────────────────

    @Override protected Component getDefaultName() {
        return Component.translatable("container.shulkeritemod.crystal_extractor");
    }

    @Override public int getContainerSize() { return items.size(); }

    @Override protected NonNullList<ItemStack> getItems() { return items; }

    @Override protected void setItems(NonNullList<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) items.set(i, list.get(i));
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT && stack.is(ModItems.RAW_SHULKERITE.get());
    }

    // ── Menu ──────────────────────────────────────────────────────────────────

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory playerInv) {
        return new CrystalExtractorMenu(id, playerInv, this,
                ContainerLevelAccess.create(level, worldPosition));
    }

    // ── Persistence ──────────────────────────────────────────────────────────

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, items);
        ticksProcessed = input.getIntOr("ticksProcessed", 0);
        cranking       = input.getBooleanOr("cranking", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("ticksProcessed", ticksProcessed);
        output.putBoolean("cranking", cranking);
    }

    // ── Client sync ───────────────────────────────────────────────────────────

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
