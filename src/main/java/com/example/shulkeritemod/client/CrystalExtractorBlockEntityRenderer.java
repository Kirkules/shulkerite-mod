package com.example.shulkeritemod.client;

import com.example.shulkeritemod.block.CrystalExtractorBlock;
import com.example.shulkeritemod.block.entity.CrystalExtractorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public class CrystalExtractorBlockEntityRenderer
        implements BlockEntityRenderer<CrystalExtractorBlockEntity, CrystalExtractorRenderState> {

    public CrystalExtractorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public CrystalExtractorRenderState createRenderState() {
        return new CrystalExtractorRenderState();
    }

    @Override
    public void extractRenderState(CrystalExtractorBlockEntity be,
                                   CrystalExtractorRenderState rs,
                                   float partialTick,
                                   Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, rs, partialTick, cameraPos, breakProgress);

        Level level = be.getLevel();
        if (level == null) { rs.crankBlockState = null; return; }

        // Direction from main body toward the crank
        Direction towardCrank = be.getBlockState().getValue(CrystalExtractorBlock.FACING);
        BlockPos crankPos = be.getBlockPos().relative(towardCrank);

        BlockState crankState = level.getBlockState(crankPos);
        rs.crankBlockState = crankState;
        rs.crankLightCoords = LevelRenderer.getLightColor(level, crankPos);

        // Crank block offset from main BE origin
        rs.crankDx = towardCrank.getStepX();
        rs.crankDy = towardCrank.getStepY();
        rs.crankDz = towardCrank.getStepZ();

        // Rotation axis = shaft direction (from crank toward main body)
        Direction shaftDir = towardCrank.getOpposite();
        rs.axisX = shaftDir.getStepX();
        rs.axisY = shaftDir.getStepY();
        rs.axisZ = shaftDir.getStepZ();

        // Crank angle: 6°/tick → ~1 full rotation per second of cranking
        if (be.isCranking()) {
            rs.crankAngle = (be.getTicksProcessed() + partialTick) * 6.0f % 360.0f;
        } else {
            rs.crankAngle = 0.0f;
        }
    }

    @Override
    public void submit(CrystalExtractorRenderState rs,
                       PoseStack poseStack,
                       SubmitNodeCollector nodeCollector,
                       CameraRenderState cameraState) {
        if (rs.crankBlockState == null) return;

        poseStack.pushPose();

        // Move to the crank block's local origin
        poseStack.translate(rs.crankDx, rs.crankDy, rs.crankDz);

        // Rotate around shaft axis through the block centre
        if (rs.crankAngle != 0.0f) {
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(Axis.of(new Vector3f(rs.axisX, rs.axisY, rs.axisZ))
                    .rotationDegrees(rs.crankAngle));
            poseStack.translate(-0.5, -0.5, -0.5);
        }

        nodeCollector.submitBlock(poseStack, rs.crankBlockState,
                rs.crankLightCoords, OverlayTexture.NO_OVERLAY, -1);

        poseStack.popPose();
    }

    /** Expand the culling AABB to include the adjacent crank block position. */
    @Override
    public AABB getRenderBoundingBox(CrystalExtractorBlockEntity be) {
        BlockPos pos = be.getBlockPos();
        BlockPos crankPos = pos.relative(be.getBlockState().getValue(CrystalExtractorBlock.FACING));
        return new AABB(pos).minmax(new AABB(crankPos));
    }
}
