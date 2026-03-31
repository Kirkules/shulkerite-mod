package com.example.shulkeritemod.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class CrystalExtractorRenderState extends BlockEntityRenderState {
    /** Block state of the crank block, or null if absent. */
    public @Nullable BlockState crankBlockState;
    /** Combined light value at the crank position. */
    public int crankLightCoords;
    /** Offset from main block to crank block (always a unit axis vector). */
    public float crankDx, crankDy, crankDz;
    /** World-space rotation axis (unit vector along the shaft). */
    public float axisX, axisY, axisZ;
    /** Rotation angle in degrees; 0 when not cranking. */
    public float crankAngle;
}
