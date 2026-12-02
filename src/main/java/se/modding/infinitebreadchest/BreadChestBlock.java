package se.modding.infinitebreadchest;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

public class BreadChestBlock extends BaseEntityBlock {
    public BreadChestBlock(Properties properties) { super(properties); }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BreadChestBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof BreadChestBlockEntity chest)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        // Preserve the quick action: sneak-click deposits every bread item in the inventory.
        if (player.isCrouching()) {
            long deposited = 0L;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.is(Items.BREAD)) {
                    deposited += stack.getCount();
                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                }
            }

            ItemStack offhand = player.getOffhandItem();
            if (offhand.is(Items.BREAD)) {
                deposited += offhand.getCount();
                player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }

            if (deposited > 0) {
                chest.addBread(deposited);
                player.displayClientMessage(Component.literal("Added " + deposited
                    + " bread. Total stored: " + chest.getBreadCount()), true);
            } else {
                long amount = chest.removeBread(64);
                if (amount > 0) {
                    while (amount > 0) {
                        int stackSize = (int) Math.min(64, amount);
                        ItemStack bread = Items.BREAD.getDefaultInstance().copyWithCount(stackSize);
                        if (!player.getInventory().add(bread)) player.drop(bread, false);
                        amount -= stackSize;
                    }
                }
                player.displayClientMessage(Component.literal("Bread stored: " + chest.getBreadCount()), true);
            }
            return InteractionResult.CONSUME;
        }

        // Normal click opens the GUI; bread is inserted through the dedicated input slot.
        if (player instanceof ServerPlayer serverPlayer) {
            MenuProvider provider = new SimpleMenuProvider(
                (id, inventory, p) -> new BreadChestMenu(id, inventory, pos, chest),
                Component.translatable("container.infinitebreadchest.bread_chest"));
            NetworkHooks.openScreen(serverPlayer, provider, buffer -> buffer.writeBlockPos(pos));
        }
        return InteractionResult.CONSUME;
    }
}
