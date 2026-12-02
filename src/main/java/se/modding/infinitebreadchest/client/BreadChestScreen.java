package se.modding.infinitebreadchest.client;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.client.Minecraft;
import se.modding.infinitebreadchest.BreadChestMenu;

public class BreadChestScreen extends AbstractContainerScreen<BreadChestMenu> {
    private int emcPercent = 1000;

    public BreadChestScreen(BreadChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 230;
        imageHeight = 232;
        inventoryLabelY = 132;
    }

    @Override
    protected void init() {
        super.init();

        AbstractSliderButton slider = new AbstractSliderButton(
            leftPos + 68, topPos + 78, 145, 20,
            Component.empty(), emcPercent / 1000.0) {
            @Override
            protected void updateMessage() {
                setMessage(Component.literal("EMC: " + Math.round(value * 1000) / 10.0 + "%"));
            }

            @Override
            protected void applyValue() {
                emcPercent = (int) Math.round(value * 1000);
            }
        };
        addRenderableWidget(slider);

        addRenderableWidget(Button.builder(Component.translatable("gui.infinitebreadchest.deposit_bread"),
            button -> Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, 0))
            .bounds(leftPos + 68, topPos + 48, 145, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.infinitebreadchest.deposit_emc"),
            button -> Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, 2000 + emcPercent))
            .bounds(leftPos + 68, topPos + 105, 145, 20).build());
    }

    @Override
    protected void renderBg(net.minecraft.client.gui.GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF292929);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + imageHeight - 4, 0xFF3B3B3B);
        graphics.fill(leftPos + 24, topPos + 40, leftPos + 48, topPos + 64, 0xFF171717);
        graphics.fill(leftPos + 66, topPos + 76, leftPos + 215, topPos + 100, 0xFF171717);
        graphics.fill(leftPos + 7, topPos + 144, leftPos + 223, topPos + 220, 0xFF242424);
    }

    @Override
    protected void renderLabels(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 8, 0xFFFFFF, false);
        graphics.drawString(font,
            Component.translatable("gui.infinitebreadchest.stored_bread", menu.getBreadCount()),
            8, 25, 0xFFE7A94B, false);
        graphics.drawString(font,
            Component.translatable("gui.infinitebreadchest.stored_emc", menu.getStoredEmc()),
            8, 68, 0xFFB6A8E8, false);
        graphics.drawString(font,
            Component.translatable("container.inventory"),
            inventoryLabelX, inventoryLabelY, 0xFFFFFF, false);
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
