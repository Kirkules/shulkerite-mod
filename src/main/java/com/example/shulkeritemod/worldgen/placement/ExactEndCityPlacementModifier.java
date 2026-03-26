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

/**
 * Passes only if the current chunk itself contains an End City structure start.
 * Used to guarantee exactly one ore vein per End City chunk.
 */
public class ExactEndCityPlacementModifier extends PlacementModifier {
    public static final ExactEndCityPlacementModifier INSTANCE = new ExactEndCityPlacementModifier();
    public static final MapCodec<ExactEndCityPlacementModifier> CODEC = MapCodec.unit(INSTANCE);

    private ExactEndCityPlacementModifier() {}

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

        ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.STRUCTURE_STARTS, false);
        if (chunk != null) {
            StructureStart start = chunk.getStartForStructure(endCity);
            if (start != null && start.isValid()) {
                // Override X/Z to be within 3 blocks of the End City's chunk centre,
                // keeping Y from the height_range modifier.
                int baseX = start.getChunkPos().getMiddleBlockX();
                int baseZ = start.getChunkPos().getMiddleBlockZ();
                int offsetX = random.nextInt(7) - 3;  // [-3, 3]
                int offsetZ = random.nextInt(7) - 3;
                // Place 2–5 blocks below the structure's lowest bounding-box Y
                // (the base of the End City sits on End Stone, so minY ≈ surface + 1)
                int targetY = start.getBoundingBox().minY() - random.nextInt(4) - 2;
                return Stream.of(new BlockPos(baseX + offsetX, targetY, baseZ + offsetZ));
            }
        }
        return Stream.empty();
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModPlacementModifiers.EXACT_END_CITY.get();
    }
}
