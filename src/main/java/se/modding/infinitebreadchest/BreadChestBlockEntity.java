package se.modding.infinitebreadchest;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BreadChestBlockEntity extends BlockEntity {
    private long breadCount = 0L;

    public BreadChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREAD_CHEST.get(), pos, state);
    }

    public long getBreadCount() { return breadCount; }

    public void addBread(long amount) {
        if (amount <= 0) return;
        breadCount = breadCount > Long.MAX_VALUE - amount ? Long.MAX_VALUE : breadCount + amount;
        setChanged();
    }

    public long removeBread(long amount) {
        if (amount <= 0) return 0;
        long removed = Math.min(amount, breadCount);
        breadCount -= removed;
        setChanged();
        return removed;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("BreadCount", breadCount);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        breadCount = Math.max(0L, tag.getLong("BreadCount"));
    }
}
