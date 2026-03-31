package com.example.shulkeritemod.block;

import com.example.shulkeritemod.ModBlocks;
import com.example.shulkeritemod.ModBlockEntityTypes;
import com.example.shulkeritemod.block.entity.CrystalExtractorBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CrystalExtractorBlock extends BaseEntityBlock {
    public static final MapCodec<CrystalExtractorBlock> CODEC = simpleCodec(CrystalExtractorBlock::new);

    /** Direction from the main body toward the crank. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CrystalExtractorBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public MapCodec<CrystalExtractorBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // ── Placement ─────────────────────────────────────────────────────────────

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection();
        Direction crankDir = facing.getClockWise();
        BlockPos crankPos = ctx.getClickedPos().relative(crankDir);
        if (!ctx.getLevel().getBlockState(crankPos).canBeReplaced(ctx)) return null;
        return defaultBlockState().setValue(FACING, crankDir);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            BlockPos crankPos = pos.relative(facing);
            level.setBlockAndUpdate(crankPos,
                    ModBlocks.CRYSTAL_EXTRACTOR_CRANK.get().defaultBlockState()
                            .setValue(CrystalExtractorCrankBlock.FACING, facing.getOpposite()));
        }
    }

    // ── Interaction ───────────────────────────────────────────────────────────

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level,
                                               BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CrystalExtractorBlockEntity cebe) {
                player.openMenu(cebe);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // ── Destruction ───────────────────────────────────────────────────────────

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            // Drop inventory contents
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CrystalExtractorBlockEntity cebe) {
                Containers.dropContents(level, pos, cebe);
            }
            // Remove companion crank block
            BlockPos crankPos = pos.relative(state.getValue(FACING));
            if (level.getBlockState(crankPos).is(ModBlocks.CRYSTAL_EXTRACTOR_CRANK.get())) {
                level.removeBlock(crankPos, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    // ── Block entity ──────────────────────────────────────────────────────────

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrystalExtractorBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntityTypes.CRYSTAL_EXTRACTOR.get(),
                CrystalExtractorBlockEntity::tick);
    }
}
