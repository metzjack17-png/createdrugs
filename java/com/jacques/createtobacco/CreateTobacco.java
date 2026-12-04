package com.jacques.createtobacco;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.*;

@Mod(CreateTobacco.ID)
public class CreateTobacco {
    public static final String ID = "createtobacco";
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);

    public static final DeferredBlock<TobaccoCropBlock> CROP = BLOCKS.register("tobacco_crop",
        () -> new TobaccoCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)));
    public static final DeferredItem<ItemNameBlockItem> SEEDS = ITEMS.register("tobacco_seeds",
        () -> new ItemNameBlockItem(CROP.get(), new Item.Properties()));

    public CreateTobacco(IEventBus bus) {
        for (String name : new String[] {"tobacco_leaf", "cured_tobacco_leaf", "shredded_tobacco", "filter",
                "incomplete_cigarette", "incomplete_cigar"}) {
            ITEMS.registerSimpleItem(name);
        }
        ITEMS.register("cigarette", () -> new SmokeItem(false));
        ITEMS.register("cigar", () -> new SmokeItem(true));
        for (String flavor : new String[] {"earth", "cedar", "coffee", "cocoa", "honey"}) {
            ITEMS.register(flavor + "_cigar", () -> new SmokeItem(true));
            ITEMS.registerSimpleItem("incomplete_" + flavor + "_cigar");
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::tabs);
        NeoForge.EVENT_BUS.register(SmokingHealth.class);
    }

    private void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            ITEMS.getEntries().stream()
                .filter(e -> !e.getId().getPath().startsWith("incomplete_"))
                .forEach(e -> event.accept(e.get()));
        }
    }
}
