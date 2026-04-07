package com.example.shulkeritemod.client;

import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jspecify.annotations.Nullable;

public class CrystalExtractorRenderState extends BlockEntityRenderState {
    /** Moving-block render state for the crank, or null if the crank block is absent. */
    public @Nullable MovingBlockRenderState crankMovingBlock;
    /** Combined light value at the crank position. */
    public int crankLightCoords;
    /** Offset from main block to crank block (always a unit axis vector). */
    public float crankDx, crankDy, crankDz;
    /** World-space rotation axis (unit vector along the shaft). */
    public float axisX, axisY, axisZ;
    /** Rotation angle in degrees; 0 when not cranking. */
    public float crankAngle;
}
