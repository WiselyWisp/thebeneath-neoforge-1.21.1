package net.wiselywisp.thebeneath.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.wiselywisp.thebeneath.entity.ModEntities;
import net.wiselywisp.thebeneath.item.custom.*;
import net.wiselywisp.thebeneath.fluid.ModFluids;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.wiselywisp.thebeneath.TheBeneath;
import net.wiselywisp.thebeneath.block.ModBlocks;
import net.wiselywisp.thebeneath.sound.ModSounds;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TheBeneath.MOD_ID);

    public static final DeferredItem<FragileVoidBucket> ESSENCE_BUCKET = ITEMS.register(
            "essence_of_the_void_bucket", () -> new FragileVoidBucket(ModFluids.ESSENCE.get(),
                    new Item.Properties().stacksTo(1)));

    public static final DeferredItem<MysteriousPlushieItem> MYSTERIOUS_PLUSHIE = ITEMS.register(
            "mysterious_plushie", () -> new MysteriousPlushieItem(ModBlocks.MYSTERIOUS_PLUSHIE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> VOID_FLOWER_BULB = ITEMS.registerSimpleBlockItem(ModBlocks.VOID_FLOWER_BULB);
    public static final DeferredItem<BlockItem> VOID_FLOWER_STALK = ITEMS.registerSimpleBlockItem(ModBlocks.VOID_FLOWER_STALK);
    public static final DeferredItem<BlockItem> CRACKED_BEDROCK = ITEMS.registerSimpleBlockItem(ModBlocks.CRACKED_BEDROCK);
    public static final DeferredItem<BlockItem> ANCIENT_LIGHT_ORB = ITEMS.registerSimpleBlockItem(ModBlocks.ANCIENT_LIGHT_ORB);
    public static final DeferredItem<BlockItem> STABLE_VOID_CORE = ITEMS.registerSimpleBlockItem(ModBlocks.STABLE_VOID_CORE);
    public static final DeferredItem<BlockItem> BEDROCK_REMOVER = ITEMS.registerSimpleBlockItem(ModBlocks.BEDROCK_REMOVER);
    public static final DeferredItem<BlockItem> BRITTLE_BEDROCK = ITEMS.registerSimpleBlockItem(ModBlocks.BRITTLE_BEDROCK);
    public static final DeferredItem<BlockItem> ARCHAEOLOGY_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.ARCHAEOLOGY_TABLE);

    public static final DeferredItem<Item> WOZZY_DISC = ITEMS.register("wozzy_disc", () ->
            new Item(new Item.Properties().jukeboxPlayable(ModSounds.WOZZY_KEY).stacksTo(1)));

    public static final DeferredItem<DummyLootItem> EXPLORER_MAP = ITEMS.register("explorer_map", () ->
            new DummyLootItem(new Item.Properties().stacksTo(1),
                    ResourceLocation.fromNamespaceAndPath(TheBeneath.MOD_ID, "map")));

    public static final DeferredItem<Item> ICON_ITEM = ITEMS.register("icon_item", () ->
            new Item(new Item.Properties().stacksTo(1)));


    public static final DeferredItem<OldNoteItem> OLD_NOTE = ITEMS.register("old_note", () ->
            new OldNoteItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<HandBellItem> HAND_BELL = ITEMS.registerItem("hand_bell",HandBellItem::new,
            new Item.Properties().stacksTo(1));


    public static final DeferredItem<BlockItem> ATTUNEMENTALTAR = ITEMS.registerSimpleBlockItem(ModBlocks.ATTUNEMENT_ALTAR);



    private ModItems() {}
}
