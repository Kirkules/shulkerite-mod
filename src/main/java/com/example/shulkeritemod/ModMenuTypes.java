package com.example.shulkeritemod;

import com.example.shulkeritemod.menu.CrystalExtractorMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(BuiltInRegistries.MENU, ShulkeriteMod.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<CrystalExtractorMenu>>
            CRYSTAL_EXTRACTOR = MENU_TYPES.register("crystal_extractor",
                    () -> new MenuType<>(CrystalExtractorMenu::new, FeatureFlags.DEFAULT_FLAGS));
}
