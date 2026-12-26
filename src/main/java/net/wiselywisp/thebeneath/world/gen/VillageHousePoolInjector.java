package net.wiselywisp.thebeneath.world.gen;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import net.wiselywisp.thebeneath.TheBeneath;
import net.wiselywisp.thebeneath.mixin.StructureTemplatePoolAccessor;

import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = TheBeneath.MOD_ID)
public final class VillageHousePoolInjector {

    private static final Logger LOGGER =
            LogUtils.getLogger();

    private static final String[] VILLAGE_TYPES = {
            "plains",
            "desert",
            "savanna",
            "snowy",
            "taiga"
    };

    private static final String HOUSE_ID =
            "thebeneath:village/archaeologist_house";


    private static final int TEST_WEIGHT = 40;

    private VillageHousePoolInjector() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(
            ServerAboutToStartEvent event) {

        Registry<StructureTemplatePool> registry =
                event.getServer()
                        .registryAccess()
                        .registryOrThrow(
                                Registries.TEMPLATE_POOL
                        );

        for (String villageType : VILLAGE_TYPES) {

            ResourceLocation poolId =
                    ResourceLocation.withDefaultNamespace(
                            "village/" + villageType + "/houses"
                    );

            StructureTemplatePool pool =
                    registry.get(poolId);

            if (pool == null) {
                LOGGER.warn(
                        "Could not find village pool: {}",
                        poolId
                );
                continue;
            }

            StructureTemplatePoolAccessor accessor =
                    (StructureTemplatePoolAccessor) pool;


            StructurePoolElement newHouse =
                    StructurePoolElement.legacy(HOUSE_ID)
                            .apply(
                                    StructureTemplatePool.Projection.RIGID
                            );


            List<Pair<StructurePoolElement, Integer>> entries =
                    new ArrayList<>(
                            accessor.getRawTemplates()
                    );

            entries.add(
                    Pair.of(newHouse, TEST_WEIGHT)
            );

            accessor.setRawTemplates(entries);


            for (int i = 0; i < TEST_WEIGHT; i++) {
                accessor.getTemplates().add(newHouse);
            }

            LOGGER.info(
                    "SERVER: Added Archaeologist house to {}. " +
                            "Total selectable entries: {}",
                    poolId,
                    accessor.getTemplates().size()
            );
        }
    }
}
