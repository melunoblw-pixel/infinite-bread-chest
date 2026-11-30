package se.modding.infinitebreadchest;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, InfiniteBreadChest.MOD_ID);

    public static final RegistryObject<BlockEntityType<BreadChestBlockEntity>> BREAD_CHEST =
        BLOCK_ENTITY_TYPES.register("bread_chest", () ->
            BlockEntityType.Builder.of(BreadChestBlockEntity::new, ModBlocks.BREAD_CHEST.get()).build(null));
}
