
package net.wiselywisp.thebeneath.villager;

import com.google.common.collect.ImmutableSet;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.wiselywisp.thebeneath.TheBeneath;
import net.wiselywisp.thebeneath.block.ModBlocks;

import java.util.Set;

public final class ModVillagers {


    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(
                    Registries.POINT_OF_INTEREST_TYPE,
                    TheBeneath.MOD_ID
            );


    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(
                    Registries.VILLAGER_PROFESSION,
                    TheBeneath.MOD_ID
            );


    private static final ResourceKey<PoiType> ARCHAEOLOGY_POI_KEY =
            ResourceKey.create(
                    Registries.POINT_OF_INTEREST_TYPE,
                    ResourceLocation.fromNamespaceAndPath(
                            TheBeneath.MOD_ID,
                            "archaeology_table"
                    )
            );


    public static final DeferredHolder<PoiType, PoiType>
            ARCHAEOLOGY_POI = POI_TYPES.register(
            "archaeology_table",
            () -> new PoiType(
                    Set.copyOf(
                            ModBlocks.ARCHAEOLOGY_TABLE.get()
                                    .getStateDefinition()
                                    .getPossibleStates()
                    ),
                    1,
                    1
            )
    );


    public static final DeferredHolder<
            VillagerProfession,
            VillagerProfession> ARCHAEOLOGIST =
            PROFESSIONS.register(
                    "archaeologist",
                    () -> new VillagerProfession(
                            "archaeologist",


                            holder -> holder.is(
                                    ARCHAEOLOGY_POI_KEY
                            ),


                            holder -> holder.is(
                                    ARCHAEOLOGY_POI_KEY
                            ),

                            ImmutableSet.of(),
                            ImmutableSet.of(),

                            // Temporary work sound.
                            SoundEvents.VILLAGER_WORK_CARTOGRAPHER
                    )
            );

    private ModVillagers() {
    }
}
