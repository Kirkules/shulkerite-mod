package com.example.shulkeritemod;

import com.example.shulkeritemod.block.entity.CrystalExtractorBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, ShulkeriteMod.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystalExtractorBlockEntity>>
            CRYSTAL_EXTRACTOR = BLOCK_ENTITY_TYPES.register("crystal_extractor",
                    () -> new BlockEntityType<>(
                            CrystalExtractorBlockEntity::new,
                            ModBlocks.CRYSTAL_EXTRACTOR.get()));
}
