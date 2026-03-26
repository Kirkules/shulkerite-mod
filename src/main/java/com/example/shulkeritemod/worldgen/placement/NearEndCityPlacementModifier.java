package com.example.shulkeritemod.worldgen.placement;

import com.example.shulkeritemod.worldgen.ModPlacementModifiers;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Optional;
import java.util.stream.Stream;

public class NearEndCityPlacementModifier extends PlacementModifier {
    public static final NearEndCityPlacementModifier INSTANCE = new NearEndCityPlacementModifier();
    public static final MapCodec<NearEndCityPlacementModifier> CODEC = MapCodec.unit(INSTANCE);

    private static final int CHUNK_RADIUS = 1;

    private NearEndCityPlacementModifier() {}

    @Override
    public Stream<BlockPos> getPositions(PlacementContext ctx, RandomSource random, BlockPos pos) {
        WorldGenLevel level = ctx.getLevel();

        Optional<Structure> endCityOpt = level.registryAccess()
                .lookup(Registries.STRUCTURE)
                .flatMap(reg -> reg.get(BuiltinStructures.END_CITY))
                .map(Holder::value);
        if (endCityOpt.isEmpty()) return Stream.empty();
        Structure endCity = endCityOpt.get();

        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());

        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                ChunkAccess chunk = level.getChunk(chunkX + dx, chunkZ + dz, ChunkStatus.STRUCTURE_STARTS, false);
                if (chunk != null) {
                    StructureStart start = chunk.getStartForStructure(endCity);
                    if (start != null && start.isValid()) {
                        // Keep X/Z from the pipeline (in_square gave us a position
                        // within the current chunk), but override Y to be 2–5 blocks
                        // below the nearest End City's structure base.
                        int targetY = start.getBoundingBox().minY() - random.nextInt(4) - 2;
                        return Stream.of(new BlockPos(pos.getX(), targetY, pos.getZ()));
                    }
                }
            }
        }
        return Stream.empty();
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModPlacementModifiers.NEAR_END_CITY.get();
    }
}
