package se.modding.infinitebreadchest;

import java.math.BigInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.ItemHandlerHelper;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.api.proxy.IEMCProxy;

public class BreadChestMenu extends AbstractContainerMenu {
    private final BreadChestBlockEntity chest;
    private final BlockPos pos;
    private final SimpleContainer input = new SimpleContainer(1);
    private long clientBreadCount;
    private long clientStoredEmc;

    public BreadChestMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
        this(containerId, inventory, data.readBlockPos());
    }

    public BreadChestMenu(int containerId, Inventory inventory, BlockPos pos) {
        this(containerId, inventory, pos,
            inventory.player.level().getBlockEntity(pos) instanceof BreadChestBlockEntity be ? be : null);
    }

    public BreadChestMenu(int containerId, Inventory inventory, BlockPos pos, BreadChestBlockEntity chest) {
        super(ModMenus.BREAD_CHEST.get(), containerId);
        this.pos = pos;
        this.chest = chest;

        addSlot(new Slot(input, 0, 27, 43) {
            @Override
            public boolean mayPlace(ItemStack stack) { return stack.is(Items.BREAD); }
            @Override
            public int getMaxStackSize() { return 64; }
        });

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 145 + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 203));
        }

        // DataSlot transmits 16 bits, so split each long into four synchronized pieces.
        for (int part = 0; part < 4; part++) {
            final int shift = part * 16;
            addDataSlot(new DataSlot() {
                @Override public int get() {
                    long value = chest == null ? clientBreadCount : chest.getBreadCount();
                    return (int) ((value >>> shift) & 0xFFFFL);
                }
                @Override public void set(int value) {
                    long mask = 0xFFFFL << shift;
                    clientBreadCount = (clientBreadCount & ~mask) | (((long) value & 0xFFFFL) << shift);
                }
            });
        }
        for (int part = 0; part < 4; part++) {
            final int shift = part * 16;
            addDataSlot(new DataSlot() {
                @Override public int get() {
                    long value = chest == null ? clientStoredEmc : chest.getStoredEmc().longValue();
                    return (int) ((value >>> shift) & 0xFFFFL);
                }
                @Override public void set(int value) {
                    long mask = 0xFFFFL << shift;
                    clientStoredEmc = (clientStoredEmc & ~mask) | (((long) value & 0xFFFFL) << shift);
                }
            });
        }
    }

    // The screen runs on the client. Always read the synchronized DataSlot values here;
    // the client-side block entity itself does not contain the authoritative server counters.
    public long getBreadCount() {
        return clientBreadCount;
    }

    public long getStoredEmc() {
        return clientStoredEmc;
    }

    public int getInputBreadCount() { return input.getItem(0).getCount(); }

    @Override
    public boolean stillValid(Player player) {
        return chest == null || (chest.getBlockPos().equals(pos)
            && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0);
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (chest == null || player.level().isClientSide || !stillValid(player)) return true;

        if (buttonId == 0) {
            ItemStack bread = input.removeItemNoUpdate(0);
            if (!bread.isEmpty()) {
                chest.addBread(bread.getCount());
                broadcastChanges();
            }
            return true;
        }

        // Button IDs 2000..3000 represent 0..1000 tenths of a percent.
        if (buttonId >= 2000 && buttonId <= 3000 && player instanceof ServerPlayer serverPlayer) {
            int fraction = buttonId - 2000;
            if (fraction <= 0) return true;

            long breadValue = IEMCProxy.INSTANCE.getValue(Items.BREAD);
            if (breadValue <= 0) return true;

            player.getCapability(PECapabilities.KNOWLEDGE_CAPABILITY).ifPresent((IKnowledgeProvider knowledge) -> {
                BigInteger balance = knowledge.getEmc();
                BigInteger amount = balance.multiply(BigInteger.valueOf(fraction)).divide(BigInteger.valueOf(1000));
                if (amount.signum() <= 0) return;

                knowledge.setEmc(balance.subtract(amount));
                long created = chest.addEmcAndConvert(amount, breadValue);
                knowledge.syncEmc(serverPlayer);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Deposited " + amount + " EMC; made " + created + " bread."), true);
            });
            broadcastChanges();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return empty;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index == 0) {
            if (!moveItemStackTo(stack, 1, 37, true)) return empty;
        } else {
            if (!stack.is(Items.BREAD) || !moveItemStackTo(stack, 0, 1, false)) return empty;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return empty;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            ItemStack remaining = input.removeItemNoUpdate(0);
            if (!remaining.isEmpty() && !player.getInventory().add(remaining)) {
                player.drop(remaining, false);
            }
        }
    }
}
