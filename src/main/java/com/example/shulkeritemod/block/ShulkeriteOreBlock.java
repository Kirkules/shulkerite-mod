package com.example.shulkeritemod.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ShulkeriteOreBlock extends DropExperienceBlock {
    public ShulkeriteOreBlock(UniformInt xpRange, BlockBehaviour.Properties properties) {
        super(xpRange, properties);
    }
}
