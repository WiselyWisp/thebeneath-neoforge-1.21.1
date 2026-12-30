package net.wiselywisp.thebeneath.client;


import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.wiselywisp.thebeneath.menu.ModMenuTypes;


@EventBusSubscriber(modid = "thebeneath", value = Dist.CLIENT)
public class AttunementAltarClientEvents {

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {

        event.register(
                ModMenuTypes.ATTUNEMENTALTAR.get(),
                AttunementAltarScreen::new
        );
    }
}
