package com.example.shulkeritemod.worldgen;

import com.example.shulkeritemod.ShulkeriteMod;
import com.example.shulkeritemod.worldgen.placement.ExactEndCityPlacementModifier;
import com.example.shulkeritemod.worldgen.placement.NearEndCityPlacementModifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModPlacementModifiers {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES =
            DeferredRegister.create(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, ShulkeriteMod.MODID);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<NearEndCityPlacementModifier>>
            NEAR_END_CITY = PLACEMENT_MODIFIER_TYPES.register(
                    "near_end_city",
                    () -> () -> NearEndCityPlacementModifier.CODEC
            );

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<ExactEndCityPlacementModifier>>
            EXACT_END_CITY = PLACEMENT_MODIFIER_TYPES.register(
                    "exact_end_city",
                    () -> () -> ExactEndCityPlacementModifier.CODEC
            );
}
