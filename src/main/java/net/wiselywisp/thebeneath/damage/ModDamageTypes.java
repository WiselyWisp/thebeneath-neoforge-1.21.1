
package net.wiselywisp.thebeneath.damage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.wiselywisp.thebeneath.TheBeneath;

public final class ModDamageTypes {

    public static final ResourceKey<DamageType> VOID_CORRUPTION =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(
                            TheBeneath.MOD_ID,
                            "void_corruption"
                    )
            );

    private ModDamageTypes() {
    }
}
