package com.example.shulkeritemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ShulkeriteMod.MODID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShulkeriteMod.MODID);

    public static final DeferredItem<BlockItem> SHULKERITE_ORE_ITEM =
            ITEMS.registerItem("shulkerite_ore", props -> new BlockItem(ModBlocks.SHULKERITE_ORE.get(), props));

    public static final DeferredItem<Item> RAW_SHULKERITE =
            ITEMS.registerSimpleItem("raw_shulkerite", Item.Properties::new);

    public static final DeferredItem<Item> CRUSHED_SHULKERITE_CRYSTAL =
            ITEMS.registerSimpleItem("crushed_shulkerite_crystal", Item.Properties::new);

    public static final DeferredItem<BlockItem> CRYSTAL_EXTRACTOR_ITEM =
            ITEMS.registerItem("crystal_extractor",
                    props -> new BlockItem(ModBlocks.CRYSTAL_EXTRACTOR.get(), props));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SHULKERITE_TAB =
            CREATIVE_MODE_TABS.register("shulkerite_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.shulkeritemod"))
                    .icon(() -> RAW_SHULKERITE.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(SHULKERITE_ORE_ITEM.get());
                        output.accept(RAW_SHULKERITE.get());
                        output.accept(CRUSHED_SHULKERITE_CRYSTAL.get());
                        output.accept(CRYSTAL_EXTRACTOR_ITEM.get());
                    })
                    .build());
}
