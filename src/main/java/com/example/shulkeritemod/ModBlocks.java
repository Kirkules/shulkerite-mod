package com.example.shulkeritemod;

import com.example.shulkeritemod.block.CrystalExtractorBlock;
import com.example.shulkeritemod.block.CrystalExtractorCrankBlock;
import com.example.shulkeritemod.block.ShulkeriteOreBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ShulkeriteMod.MODID);

    public static final DeferredBlock<ShulkeriteOreBlock> SHULKERITE_ORE = BLOCKS.registerBlock(
            "shulkerite_ore",
            props -> new ShulkeriteOreBlock(UniformInt.of(3, 7), props),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5f, 1200.0f)
                    .sound(SoundType.STONE)
    );

    public static final DeferredBlock<CrystalExtractorBlock> CRYSTAL_EXTRACTOR = BLOCKS.registerBlock(
            "crystal_extractor",
            CrystalExtractorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
    );

    /** Not obtainable as an item — placed automatically alongside the main body. */
    public static final DeferredBlock<CrystalExtractorCrankBlock> CRYSTAL_EXTRACTOR_CRANK = BLOCKS.registerBlock(
            "crystal_extractor_crank",
            CrystalExtractorCrankBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.5f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
    );
}
