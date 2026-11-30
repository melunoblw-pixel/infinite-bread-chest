package se.modding.infinitebreadchest;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, InfiniteBreadChest.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, InfiniteBreadChest.MOD_ID);

    public static final RegistryObject<Block> BREAD_CHEST = BLOCKS.register("bread_chest",
        () -> new BreadChestBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
            .strength(2.5F).sound(SoundType.WOOD)));

    public static final RegistryObject<Item> BREAD_CHEST_ITEM = ITEMS.register("bread_chest",
        () -> new BlockItem(BREAD_CHEST.get(), new Item.Properties()));
}
