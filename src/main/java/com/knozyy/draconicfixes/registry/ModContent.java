package com.knozyy.draconicfixes.registry;

import com.knozyy.draconicfixes.DraconicFixes;
import com.knozyy.draconicfixes.altar.ChaosAltarBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModContent {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DraconicFixes.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DraconicFixes.MOD_ID);

    public static final RegistryObject<ChaosAltarBlock> CHAOS_ALTAR = BLOCKS.register("chaos_altar", ChaosAltarBlock::new);
    public static final RegistryObject<BlockItem> CHAOS_ALTAR_ITEM = ITEMS.register("chaos_altar",
            () -> new BlockItem(CHAOS_ALTAR.get(), new Item.Properties().rarity(Rarity.EPIC)));

    private ModContent() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(ModContent::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(CHAOS_ALTAR_ITEM);
        }
    }
}
