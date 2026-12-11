package com.knozyy.draconicfixes.registry;

import com.knozyy.draconicfixes.DraconicFixes;
import com.knozyy.draconicfixes.altar.ChaosAltarBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModContent {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, DraconicFixes.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, DraconicFixes.MOD_ID);

    public static final DeferredHolder<Block, ChaosAltarBlock> CHAOS_ALTAR = BLOCKS.register("chaos_altar", ChaosAltarBlock::new);
    public static final DeferredHolder<Item, BlockItem> CHAOS_ALTAR_ITEM = ITEMS.register("chaos_altar",
            () -> new BlockItem(CHAOS_ALTAR.get(), new Item.Properties().rarity(Rarity.EPIC)));

    private ModContent() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(ModContent::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(CHAOS_ALTAR_ITEM.get());
        }
    }
}
