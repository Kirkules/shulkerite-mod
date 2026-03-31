package com.example.shulkeritemod.block;

import com.example.shulkeritemod.ModBlocks;
import com.example.shulkeritemod.block.entity.CrystalExtractorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class CrystalExtractorCrankBlock extends Block {
    /** Direction from the crank toward the main body. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CrystalExtractorCrankBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Always invisible in the chunk mesh — the main block entity's BER renders it. */
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    // ── Interaction ───────────────────────────────────────────────────────────

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level,
                                               BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockPos bodyPos = pos.relative(state.getValue(FACING));
            BlockEntity be = level.getBlockEntity(bodyPos);
            if (be instanceof CrystalExtractorBlockEntity cebe) {
                cebe.startCranking(player.getUUID(), pos);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // ── Destruction ───────────────────────────────────────────────────────────

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos bodyPos = pos.relative(state.getValue(FACING));
            BlockState bodyState = level.getBlockState(bodyPos);
            if (bodyState.is(ModBlocks.CRYSTAL_EXTRACTOR.get())) {
                // Drop inventory from the main body block entity
                BlockEntity be = level.getBlockEntity(bodyPos);
                if (be instanceof CrystalExtractorBlockEntity cebe) {
                    Containers.dropContents(level, bodyPos, cebe);
                }
                level.removeBlock(bodyPos, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
