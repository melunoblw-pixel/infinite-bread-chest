package se.modding.infinitebreadchest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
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
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof BreadChestBlockEntity chest)) return InteractionResult.PASS;

        if (player.getItemInHand(hand).is(Items.BREAD)) {
            int amount = player.getItemInHand(hand).getCount();
            chest.addBread(amount);
            if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(amount);
            player.displayClientMessage(Component.literal("Stored bread: " + chest.getBreadCount()), true);
            return InteractionResult.CONSUME;
        }

        if (player.isCrouching()) {
            long amount = chest.removeBread(64);
            if (amount > 0) {
                while (amount > 0) {
                    int stack = (int)Math.min(64, amount);
                    if (!player.getInventory().add(Items.BREAD.getDefaultInstance().copyWithCount(stack))) {
                        player.drop(Items.BREAD.getDefaultInstance().copyWithCount(stack), false);
                    }
                    amount -= stack;
                }
            }
        }
        player.displayClientMessage(Component.literal("Bread stored: " + chest.getBreadCount()
            + " | Hold bread to add, crouch-click to take 64"), true);
        return InteractionResult.CONSUME;
    }
}
