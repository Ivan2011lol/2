package com.example.improvedbugspray;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ImprovedBugSpray.MODID)
public class ImprovedBugSpray {
    public static final String MODID = "improvedbugspray";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> IMPROVED_BUG_SPRAY = ITEMS.registerItem(
            "improved_bug_spray",
            ImprovedBugSprayItem::new,
            new Item.Properties().stacksTo(1).fireResistant());

    public ImprovedBugSpray(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(IMPROVED_BUG_SPRAY);
        }
    }
}
