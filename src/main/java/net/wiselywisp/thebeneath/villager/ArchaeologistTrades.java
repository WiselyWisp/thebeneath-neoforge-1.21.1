package net.wiselywisp.thebeneath.villager;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import net.wiselywisp.thebeneath.TheBeneath;
import net.wiselywisp.thebeneath.item.ModItems;

import java.util.Optional;

@EventBusSubscriber(modid = TheBeneath.MOD_ID)
public final class ArchaeologistTrades {

    private ArchaeologistTrades() {
    }

    @SubscribeEvent
    public static void registerTrades(VillagerTradesEvent event) {

        if (event.getType()
                != ModVillagers.ARCHAEOLOGIST.get()) {
            return;
        }


        event.getTrades().get(1).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 2),
                        new ItemStack(Items.BRUSH),
                        12,
                        1,
                        0.05F
                )
        );

        event.getTrades().get(1).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 1),
                        new ItemStack(Items.IRON_NUGGET, 7),
                        12,
                        1,
                        0.05F
                )
        );


        event.getTrades().get(1).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.CLAY_BALL, 16),
                        new ItemStack(Items.EMERALD),
                        16,
                        1,
                        0.05F
                )
        );


        event.getTrades().get(2).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 4),
                        new ItemStack(Items.DECORATED_POT),
                        12,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(2).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.BRICK, 8),
                        new ItemStack(Items.EMERALD),
                        16,
                        10,
                        0.05F
                )
        );


        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.ANGLER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.ARCHER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.ARMS_UP_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.BLADE_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.BREWER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.BURN_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.DANGER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.FLOW_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.EXPLORER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.FRIEND_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.GUSTER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.HEART_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.HEARTBREAK_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.HOWL_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.MINER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.MOURNER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.PLENTY_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.PRIZE_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.SCRAPE_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.SHEAF_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.SHELTER_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.SKULL_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(3).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 8),
                        new ItemStack(Items.SNORT_POTTERY_SHERD),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(4).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 12),
                        new ItemStack(Items.NAUTILUS_SHELL),
                        16,
                        10,
                        0.05F
                )
        );

        event.getTrades().get(4).add(
                (trader, random) -> {

                    Item skull = random.nextFloat() < 0.10F
                            ? Items.WITHER_SKELETON_SKULL
                            : Items.SKELETON_SKULL;

                    return new MerchantOffer(
                            new ItemCost(Items.EMERALD, 12),
                            Optional.of(new ItemCost(Items.BONE, 16)),
                            new ItemStack(skull),
                            16,
                            10,
                            0.05F
                    );
                }
        );

        event.getTrades().get(5).add(
                (trader, random) -> new MerchantOffer(
                        new ItemCost(Items.EMERALD, 12),
                        Optional.of(new ItemCost(Items.MAP)),
                        new ItemStack(ModItems.EXPLORER_MAP.get()),
                        16,
                        10,
                        0.05F
                )
        );
    }
}