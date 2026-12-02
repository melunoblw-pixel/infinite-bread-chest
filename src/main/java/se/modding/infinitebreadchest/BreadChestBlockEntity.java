package se.modding.infinitebreadchest;

import java.math.BigInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BreadChestBlockEntity extends BlockEntity {
    private long breadCount = 0L;
    private BigInteger storedEmc = BigInteger.ZERO;
    private BigInteger totalEmcDeposited = BigInteger.ZERO;

    public BreadChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREAD_CHEST.get(), pos, state);
    }

    public long getBreadCount() { return breadCount; }

    public BigInteger getStoredEmc() { return storedEmc; }

    public long getTotalEmcDeposited() {
        return totalEmcDeposited.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0
            ? Long.MAX_VALUE : totalEmcDeposited.longValue();
    }

    public void addBread(long amount) {
        if (amount <= 0) return;
        breadCount = breadCount > Long.MAX_VALUE - amount ? Long.MAX_VALUE : breadCount + amount;
        setChanged();
    }

    /**
     * Adds EMC to this chest and immediately converts as much as possible into bread.
     * Any EMC that cannot yet make a whole bread remains stored in this chest.
     *
     * @return the number of breads created
     */
    public long addEmcAndConvert(BigInteger amount, long breadEmcValue) {
        if (amount == null || amount.signum() <= 0 || breadEmcValue <= 0) return 0L;

        storedEmc = storedEmc.add(amount);
        totalEmcDeposited = totalEmcDeposited.add(amount);
        long room = Long.MAX_VALUE - breadCount;
        if (room <= 0) {
            setChanged();
            return 0L;
        }

        BigInteger cost = BigInteger.valueOf(breadEmcValue);
        BigInteger possible = storedEmc.divide(cost);
        long created = possible.compareTo(BigInteger.valueOf(room)) > 0
            ? room : possible.longValue();

        if (created > 0) {
            breadCount += created;
            storedEmc = storedEmc.subtract(cost.multiply(BigInteger.valueOf(created)));
        }

        setChanged();
        return created;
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
        tag.putString("StoredEmc", storedEmc.toString());
        tag.putString("TotalEmcDeposited", totalEmcDeposited.toString());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        breadCount = Math.max(0L, tag.getLong("BreadCount"));
        String emc = tag.getString("StoredEmc");
        String total = tag.getString("TotalEmcDeposited");
        try {
            totalEmcDeposited = total.isEmpty() ? BigInteger.ZERO : new BigInteger(total).max(BigInteger.ZERO);
        } catch (NumberFormatException ignored) {
            totalEmcDeposited = BigInteger.ZERO;
        }
        try {
            storedEmc = emc.isEmpty() ? BigInteger.ZERO : new BigInteger(emc).max(BigInteger.ZERO);
        } catch (NumberFormatException ignored) {
            storedEmc = BigInteger.ZERO;
        }
    }
}
