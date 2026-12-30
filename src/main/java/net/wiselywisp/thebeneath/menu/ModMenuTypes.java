package net.wiselywisp.thebeneath.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    Registries.MENU,
                    "thebeneath"
            );

    public static final Supplier<MenuType<AttunementAltarMenu>>
            ATTUNEMENTALTAR = MENUS.register(
            "attunementaltar",
            () -> new MenuType<>(
                    AttunementAltarMenu::new,
                    FeatureFlags.DEFAULT_FLAGS
            )
    );
}