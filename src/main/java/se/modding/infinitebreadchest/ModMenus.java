package se.modding.infinitebreadchest;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, InfiniteBreadChest.MOD_ID);

    public static final RegistryObject<MenuType<BreadChestMenu>> BREAD_CHEST =
        MENUS.register("bread_chest", () -> IForgeMenuType.create(BreadChestMenu::new));
}
