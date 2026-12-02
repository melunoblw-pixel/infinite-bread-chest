package se.modding.infinitebreadchest.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import se.modding.infinitebreadchest.InfiniteBreadChest;
import se.modding.infinitebreadchest.ModMenus;

@Mod.EventBusSubscriber(modid = InfiniteBreadChest.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.BREAD_CHEST.get(), BreadChestScreen::new));
    }
}
