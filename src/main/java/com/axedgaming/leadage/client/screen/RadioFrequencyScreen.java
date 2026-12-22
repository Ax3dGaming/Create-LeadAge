package com.axedgaming.leadage.client.screen;

import com.axedgaming.leadage.common.network.NetworkHandler;
import com.axedgaming.leadage.common.network.SetRadioFrequencyPacket;
import com.axedgaming.leadage.common.utils.RadioChannelHelper;
import com.axedgaming.leadage.common.utils.RadioConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

public class RadioFrequencyScreen extends Screen {

    private final boolean targetBlock;
    private final boolean isAnalyser;
    private final BlockPos pos;
    private final InteractionHand hand;
    private final int initialFrequency;
    private final boolean initialAllFormatting;
    private final boolean initialAllContent;

    private FrequencySlider slider;
    private Checkbox allFormattingCheckbox;
    private Checkbox allContentCheckbox;

    public RadioFrequencyScreen(InteractionHand hand, int currentFrequency) {
        super(Component.translatable("ui.leadage.radio.frequency"));
        this.targetBlock = false;
        this.isAnalyser = false;
        this.pos = BlockPos.ZERO;
        this.hand = hand;
        this.initialFrequency = RadioConstants.clampFrequency(currentFrequency);
        this.initialAllFormatting = true;
        this.initialAllContent = true;
    }

    public RadioFrequencyScreen(BlockPos pos, int currentFrequency) {
        super(Component.translatable("ui.leadage.radio.frequency"));
        this.targetBlock = true;
        this.isAnalyser = false;
        this.pos = pos.immutable();
        this.hand = InteractionHand.MAIN_HAND;
        this.initialFrequency = RadioConstants.clampFrequency(currentFrequency);
        this.initialAllFormatting = true;
        this.initialAllContent = true;
    }

    public RadioFrequencyScreen(BlockPos pos, int currentFrequency, boolean allFormatting, boolean allContent) {
        super(Component.translatable("ui.leadage.radio.frequency"));
        this.targetBlock = true;
        this.isAnalyser = true;
        this.pos = pos.immutable();
        this.hand = InteractionHand.MAIN_HAND;
        this.initialFrequency = RadioConstants.clampFrequency(currentFrequency);
        this.initialAllFormatting = allFormatting;
        this.initialAllContent = allContent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        slider = new FrequencySlider(centerX - 100, centerY - 10, 200, 20, initialFrequency);
        addRenderableWidget(slider);

        int buttonY = centerY + 20;

        if (isAnalyser) {
            allFormattingCheckbox = new Checkbox(
                    centerX - 100,
                    centerY + 18,
                    200,
                    20,
                    Component.translatable("ui.leadage.analyser.all_formatting"),
                    initialAllFormatting
            );
            addRenderableWidget(allFormattingCheckbox);

            allContentCheckbox = new Checkbox(
                    centerX - 100,
                    centerY + 42,
                    200,
                    20,
                    Component.translatable("ui.leadage.analyser.all_content"),
                    initialAllContent
            );
            addRenderableWidget(allContentCheckbox);

            buttonY = centerY + 70;
        }

        addRenderableWidget(Button.builder(Component.translatable("ui.leadage.validate"), button -> {
            boolean allFmt = allFormattingCheckbox == null || allFormattingCheckbox.selected();
            boolean allCnt = allContentCheckbox == null || allContentCheckbox.selected();
            NetworkHandler.sendToServer(new SetRadioFrequencyPacket(targetBlock, pos, hand, slider.getFrequency(), allFmt, allCnt));
            onClose();
        }).bounds(centerX - 102, buttonY, 98, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("ui.leadage.reset"), button -> {
            slider.setFrequency(RadioConstants.DEFAULT_FREQUENCY);
        }).bounds(centerX + 4, buttonY, 98, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        graphics.drawCenteredString(this.font, Component.translatable("ui.leadage.radio.tuning"), centerX, centerY - 42, 0xFFFFFF);
        graphics.drawCenteredString(this.font, RadioChannelHelper.formatFrequency(slider.getFrequency()), centerX, centerY - 28, 0xFFD37F);
        int hintY = isAnalyser ? centerY + 98 : centerY + 48;
        graphics.drawCenteredString(this.font, "Normal: 1.0  |  Shift: 0.1  |  Alt: 5.0", centerX, hintY, 0xA0A0A0);
    }

    private static class FrequencySlider extends AbstractSliderButton {

        private int frequency;

        public FrequencySlider(int x, int y, int width, int height, int frequency) {
            super(x, y, width, height, Component.empty(), toSliderValue(frequency));
            this.frequency = RadioConstants.clampFrequency(frequency);
            this.value = toSliderValue(this.frequency);
            updateMessage();
        }

        public int getFrequency() {
            return frequency;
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