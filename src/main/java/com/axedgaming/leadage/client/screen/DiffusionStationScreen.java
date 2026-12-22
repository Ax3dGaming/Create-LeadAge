package com.axedgaming.leadage.client.screen;

import com.axedgaming.leadage.common.blocks.entity.DiffusionStationBlockEntity;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionAction;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionContext;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionVariable;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionVariableProvider;
import com.axedgaming.leadage.common.handlers.radio.diffusion.DiffusionVariableRegistry;
import com.axedgaming.leadage.common.menu.DiffusionStationMenu;
import com.axedgaming.leadage.common.network.NetworkHandler;
import com.axedgaming.leadage.common.network.SetDiffusionStationPacket;
import com.axedgaming.leadage.common.utils.RadioChannelHelper;
import com.axedgaming.leadage.common.utils.RadioConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DiffusionStationScreen extends AbstractContainerScreen<DiffusionStationMenu> {

    private static final int VISIBLE_ROWS = 4;
    private static final int ROW_HEIGHT = 20;

    private static final int INFO_BOX_X = 224;
    private static final int INFO_BOX_Y = 4;
    private static final int INFO_BOX_W = 16;
    private static final int INFO_BOX_H = 14;

    private final List<DiffusionAction> editedActions = new ArrayList<>();
    private final List<EditBox> rowInputBoxes = new ArrayList<>();
    private int editedFrequency;
    private int scrollOffset = 0;

    private FrequencySlider frequencySlider;

    public DiffusionStationScreen(DiffusionStationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 248;
        this.imageHeight = 236;

        DiffusionStationBlockEntity be = menu.getBlockEntity();
        if (be != null) {
            this.editedFrequency = be.getFrequency();
            for (DiffusionAction action : be.getActions()) {
                this.editedActions.add(action.copy());
            }
        } else {
            this.editedFrequency = RadioConstants.DEFAULT_FREQUENCY;
        }
    }

    @Override
    protected void init() {
        super.init();
        rebuildInterface();
    }

    private void rebuildInterface() {
        clearWidgets();
        rowInputBoxes.clear();

        int x = this.leftPos;
        int y = this.topPos;

        int maxScroll = Math.max(0, editedActions.size() - VISIBLE_ROWS);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

        // Frequency slider & reset button
        frequencySlider = new FrequencySlider(x + 8, y + 22, 176, 18, editedFrequency, freq -> editedFrequency = freq);
        addRenderableWidget(frequencySlider);

        addRenderableWidget(Button.builder(Component.translatable("ui.leadage.reset"), btn -> {
            editedFrequency = RadioConstants.DEFAULT_FREQUENCY;
            frequencySlider.setFrequency(editedFrequency);
        }).bounds(x + 188, y + 22, 52, 18).build());

        // Visible action rows
        int visibleCount = Math.min(VISIBLE_ROWS, editedActions.size() - scrollOffset);
        for (int i = 0; i < visibleCount; i++) {
            int actionIndex = scrollOffset + i;
            DiffusionAction action = editedActions.get(actionIndex);
            int rowY = y + 46 + i * ROW_HEIGHT;

            // Toggle Wait / Msg
            Component typeLabel = action.getType() == DiffusionAction.Type.WAIT
                    ? Component.translatable("ui.leadage.diffusion.wait")
                    : Component.translatable("ui.leadage.diffusion.msg");

            addRenderableWidget(Button.builder(typeLabel, btn -> {
                action.setType(action.getType() == DiffusionAction.Type.WAIT
                        ? DiffusionAction.Type.SEND_MESSAGE
                        : DiffusionAction.Type.WAIT);
                rebuildInterface();
            }).bounds(x + 26, rowY, 38, 18).build());

            if (action.getType() == DiffusionAction.Type.WAIT) {
                EditBox durationBox = new EditBox(this.font, x + 68, rowY + 1, 52, 16, Component.empty());
                durationBox.setMaxLength(4);
                durationBox.setValue(String.valueOf(action.getDuration()));
                durationBox.setFilter(text -> text.isEmpty() || text.chars().allMatch(Character::isDigit));
                durationBox.setResponder(text -> {
                    if (!text.isEmpty()) {
                        try {
                            action.setDuration(Integer.parseInt(text));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                });
                addRenderableWidget(durationBox);
                rowInputBoxes.add(durationBox);

                Component unitLabel = action.getTimeUnit() == DiffusionAction.TimeUnit.SECONDS
                        ? Component.translatable("ui.leadage.diffusion.sec")
                        : Component.translatable("ui.leadage.diffusion.min");

                addRenderableWidget(Button.builder(unitLabel, btn -> {
                    action.setTimeUnit(action.getTimeUnit() == DiffusionAction.TimeUnit.SECONDS
                            ? DiffusionAction.TimeUnit.MINUTES
                            : DiffusionAction.TimeUnit.SECONDS);
                    rebuildInterface();
                }).bounds(x + 124, rowY, 44, 18).build());
            } else {
                EditBox messageBox = new EditBox(this.font, x + 68, rowY + 1, 136, 16, Component.empty());
                messageBox.setMaxLength(DiffusionAction.MAX_MESSAGE_LENGTH);
                messageBox.setValue(action.getMessage());
                messageBox.setResponder(action::setMessage);
                addRenderableWidget(messageBox);
                rowInputBoxes.add(messageBox);
            }

            // Delete action button
            addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
                editedActions.remove(actionIndex);
                rebuildInterface();
            }).bounds(x + 208, rowY, 18, 18).build());
        }

        // Scroll buttons
        Button scrollUpBtn = Button.builder(Component.literal("^"), btn -> {
            if (scrollOffset > 0) {
                scrollOffset--;
                rebuildInterface();
            }
        }).bounds(x + 229, y + 46, 13, 38).build();
        scrollUpBtn.active = scrollOffset > 0;
        addRenderableWidget(scrollUpBtn);

        Button scrollDownBtn = Button.builder(Component.literal("v"), btn -> {
            if (scrollOffset < editedActions.size() - VISIBLE_ROWS) {
                scrollOffset++;
                rebuildInterface();
            }
        }).bounds(x + 229, y + 86, 13, 38).build();
        scrollDownBtn.active = scrollOffset < editedActions.size() - VISIBLE_ROWS;
        addRenderableWidget(scrollDownBtn);

        // Add Action button
        Button addBtn = Button.builder(Component.translatable("ui.leadage.diffusion.add"), btn -> {
            if (editedActions.size() < DiffusionStationBlockEntity.MAX_ACTIONS) {
                editedActions.add(DiffusionAction.waitAction(5, DiffusionAction.TimeUnit.SECONDS));
                scrollOffset = Math.max(0, editedActions.size() - VISIBLE_ROWS);
                rebuildInterface();
            }
        }).bounds(x + 8, y + 128, 70, 18).build();
        addBtn.active = editedActions.size() < DiffusionStationBlockEntity.MAX_ACTIONS;
        addRenderableWidget(addBtn);

        // Validate / Save button
        addRenderableWidget(Button.builder(Component.translatable("ui.leadage.validate"), btn -> {
            DiffusionStationBlockEntity be = menu.getBlockEntity();
            if (be != null) {
                NetworkHandler.sendToServer(new SetDiffusionStationPacket(
                        be.getBlockPos(),
                        editedFrequency,
                        editedActions
                ));
            }
            onClose();
        }).bounds(x + 168, y + 128, 74, 18).build());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Main panel background
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xE6262626);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF555555);

        // Action list inner background
        graphics.fill(x + 6, y + 44, x + 243, y + 126, 0xCC1A1A1A);
        graphics.renderOutline(x + 6, y + 44, 237, 82, 0xFF444444);

        // Info [?] badge
        boolean infoHovered = isHoveringInfoBox(mouseX, mouseY);
        graphics.fill(x + INFO_BOX_X, y + INFO_BOX_Y, x + INFO_BOX_X + INFO_BOX_W, y + INFO_BOX_Y + INFO_BOX_H,
                infoHovered ? 0xFF5A5A5A : 0xFF3A3A3A);
        graphics.renderOutline(x + INFO_BOX_X, y + INFO_BOX_Y, INFO_BOX_W, INFO_BOX_H, 0xFFAAAAAA);
        graphics.drawCenteredString(this.font, "?", x + INFO_BOX_X + INFO_BOX_W / 2, y + INFO_BOX_Y + 3, 0xFFD37F);

        // 4 Station item slots (2x2)
        for (int i = 0; i < DiffusionStationBlockEntity.SLOT_COUNT; i++) {
            int sx = x + DiffusionStationMenu.STATION_SLOT_START_X + (i % 2) * 18 - 1;
            int sy = y + DiffusionStationMenu.STATION_SLOT_START_Y + (i / 2) * 18 - 1;
            drawSlotBackground(graphics, sx, sy);
        }

        // Player inventory slots (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int sx = x + DiffusionStationMenu.PLAYER_INV_START_X + col * 18 - 1;
                int sy = y + DiffusionStationMenu.PLAYER_INV_START_Y + row * 18 - 1;
                drawSlotBackground(graphics, sx, sy);
            }
        }

        // Player hotbar slots (1x9)
        for (int col = 0; col < 9; col++) {
            int sx = x + DiffusionStationMenu.PLAYER_INV_START_X + col * 18 - 1;
            int sy = y + DiffusionStationMenu.PLAYER_HOTBAR_Y - 1;
            drawSlotBackground(graphics, sx, sy);
        }
    }

    private void drawSlotBackground(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF1E1E1E);
        graphics.renderOutline(x, y, 18, 18, 0xFF666666);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 7, 0xFFFFFF, false);

        // Rotation status indicator
        DiffusionStationBlockEntity be = menu.getBlockEntity();
        boolean rotating = be != null && be.isRotating();
        Component statusText = rotating
                ? Component.translatable("ui.leadage.diffusion.rotating")
                : Component.translatable("ui.leadage.diffusion.no_rotation");
        int statusColor = rotating ? 0x55FF55 : 0xFF5555;
        graphics.drawString(this.font, statusText, 120, 7, statusColor, false);

        // Action row numbers
        int currentIndex = be != null ? be.getCurrentActionIndex() : -1;
        int visibleCount = Math.min(VISIBLE_ROWS, editedActions.size() - scrollOffset);
        for (int i = 0; i < visibleCount; i++) {
            int actionIndex = scrollOffset + i;
            int rowY = 46 + i * ROW_HEIGHT + 5;
            int color = (actionIndex == currentIndex && rotating) ? 0x55FF55 : 0xAAAAAA;
            graphics.drawString(this.font, "#" + (actionIndex + 1), 9, rowY, color, false);
        }

        if (editedActions.isEmpty()) {
            graphics.drawCenteredString(this.font, Component.translatable("ui.leadage.diffusion.empty"), 122, 80, 0x777777);
        }

        graphics.drawString(this.font, Component.translatable("ui.leadage.diffusion.items"), 14, 148, 0xCCCCCC, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHoveringInfoBox(mouseX, mouseY)) {
            renderValidItemsTooltip(graphics, mouseX, mouseY);
        }
    }

    private boolean isHoveringInfoBox(int mouseX, int mouseY) {
        int bx = this.leftPos + INFO_BOX_X;
        int by = this.topPos + INFO_BOX_Y;
        return mouseX >= bx && mouseX <= bx + INFO_BOX_W && mouseY >= by && mouseY <= by + INFO_BOX_H;
    }

    private void renderValidItemsTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("ui.leadage.diffusion.valid_items").withStyle(ChatFormatting.GOLD));

        for (DiffusionVariableProvider provider : DiffusionVariableRegistry.getProviders()) {
            String vars = provider.variables().stream()
                    .map(DiffusionVariable::getToken)
                    .collect(Collectors.joining(", "));
            lines.add(Component.literal("- ")
                    .append(Component.translatable(provider.displayNameKey()).withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" (#" + provider.itemTag().location() + ")").withStyle(ChatFormatting.DARK_GRAY)));
            lines.add(Component.literal("  " + vars).withStyle(ChatFormatting.AQUA));
        }

        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> tooltip = super.getTooltipFromContainerItem(stack);

        List<DiffusionVariable> variables = DiffusionVariableRegistry.getVariablesForStack(stack);
        if (!variables.isEmpty() && this.minecraft != null && this.minecraft.level != null) {
            DiffusionStationBlockEntity be = menu.getBlockEntity();
            BlockPos pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
            DiffusionContext context = new DiffusionContext(this.minecraft.level, pos, stack);

            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("ui.leadage.diffusion.available_options").withStyle(ChatFormatting.GOLD));
            for (DiffusionVariable variable : variables) {
                tooltip.add(Component.literal(variable.getToken()).withStyle(ChatFormatting.AQUA)
                        .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(Component.literal(variable.resolve(context)).withStyle(ChatFormatting.GRAY)));
            }
        }

        return tooltip;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (EditBox box : rowInputBoxes) {
            if (box.isFocused()) {
                if (keyCode == 256) { // ESC
                    return super.keyPressed(keyCode, scanCode, modifiers);
                }
                if (box.keyPressed(keyCode, scanCode, modifiers)) {
                    return true;
                }
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static class FrequencySlider extends AbstractSliderButton {

        private int frequency;
        private final java.util.function.IntConsumer onChange;

        public FrequencySlider(int x, int y, int width, int height, int frequency, java.util.function.IntConsumer onChange) {
            super(x, y, width, height, Component.empty(), toSliderValue(frequency));
            this.frequency = RadioConstants.clampFrequency(frequency);
            this.onChange = onChange;
            this.value = toSliderValue(this.frequency);
            updateMessage();
        }

        public void setFrequency(int frequency) {
            this.frequency = RadioConstants.clampFrequency(frequency);
            this.value = toSliderValue(this.frequency);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(RadioChannelHelper.formatFrequency(frequency)));
        }

        @Override
        protected void applyValue() {
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            updateFromMouse(mouseX);
            return true;
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            updateFromMouse(mouseX);
        }

        private void updateFromMouse(double mouseX) {
            double raw = (mouseX - (this.getX() + 4)) / (double) (this.width - 8);
            raw = Math.max(0.0D, Math.min(1.0D, raw));

            int rawFrequency = fromSliderValue(raw);
            int step = getCurrentStep();

            int snapped = snap(rawFrequency, step);
            this.frequency = RadioConstants.clampFrequency(snapped);
            this.value = toSliderValue(this.frequency);
            updateMessage();
            onChange.accept(this.frequency);
        }

        private int getCurrentStep() {
            if (Screen.hasAltDown()) {
                return RadioConstants.FAST_STEP;
            }
            if (Screen.hasShiftDown()) {
                return RadioConstants.FINE_STEP;
            }
            return RadioConstants.NORMAL_STEP;
        }

        private static int snap(int value, int step) {
            int min = RadioConstants.MIN_FREQUENCY;
            int offset = value - min;
            int snappedOffset = Math.round(offset / (float) step) * step;
            return min + snappedOffset;
        }

        private static double toSliderValue(int frequency) {
            return (RadioConstants.clampFrequency(frequency) - RadioConstants.MIN_FREQUENCY)
                    / (double) (RadioConstants.MAX_FREQUENCY - RadioConstants.MIN_FREQUENCY);
        }

        private static int fromSliderValue(double value) {
            return RadioConstants.MIN_FREQUENCY
                    + (int) Math.round(value * (RadioConstants.MAX_FREQUENCY - RadioConstants.MIN_FREQUENCY));
        }
    }
}
