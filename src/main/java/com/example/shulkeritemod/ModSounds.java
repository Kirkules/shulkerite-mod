package com.example.shulkeritemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, ShulkeriteMod.MODID);

    /** Minecart-rolling component of the cranking ambient loop. */
    public static final DeferredHolder<SoundEvent, SoundEvent> CRYSTAL_EXTRACTOR_CRANKING =
            SOUND_EVENTS.register("block.crystal_extractor.cranking",
                    () -> SoundEvent.createVariableRangeEvent(
                            Identifier.fromNamespaceAndPath(ShulkeriteMod.MODID, "block.crystal_extractor.cranking")));

    /** Plays once when a Crushed Shulkerite Crystal is produced. */
    public static final DeferredHolder<SoundEvent, SoundEvent> CRYSTAL_EXTRACTOR_COMPLETE =
            SOUND_EVENTS.register("block.crystal_extractor.complete",
                    () -> SoundEvent.createVariableRangeEvent(
                            Identifier.fromNamespaceAndPath(ShulkeriteMod.MODID, "block.crystal_extractor.complete")));
}
