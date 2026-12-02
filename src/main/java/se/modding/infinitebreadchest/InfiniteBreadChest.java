package se.modding.infinitebreadchest;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(InfiniteBreadChest.MOD_ID)
public class InfiniteBreadChest {
    public static final String MOD_ID = "infinitebreadchest";

    public InfiniteBreadChest() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(bus);
        ModMenus.MENUS.register(bus);
    }
}
