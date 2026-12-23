package com.axedgaming.leadage.client.screen;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.common.network.NetworkHandler;
import com.axedgaming.leadage.common.network.SetRadioFrequencyPacket;
import com.axedgaming.leadage.common.utils.RadioChannelHelper;
import com.axedgaming.leadage.common.utils.RadioConstants;
import com.simibubi.create.AllSoundEvents;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

public class RadioFrequencyScreen extends Screen {

    private static final ResourceLocation TEXTURE =
            LeadAge.asResource("textures/gui/radio_gui.png");

    private static final int TEX_W = 176;
    private static final int TEX_H = 71;

    // Main panel region (includes the bottom-right pointer arrow, excludes cursor at x=171..175)
    private static final int PANEL_W = 168;
    private static final int PANEL_H = 71;

    // Cursor sprite in radio_gui.png
    private static final int CURSOR_U = 171;
    private static final int CURSOR_V = 21;
    private static final int CURSOR_W = 5;
    private static final int CURSOR_H = 15;
    private static final int CURSOR_Y = 20;

    // Frequency tick bar hitbox
    private static final int BAR_X = 54;
    private static final int BAR_Y = 21;
    private static final int BAR_W = 95;
    private static final int BAR_H = 14;

    // Confirm checkmark button hitbox
    private static final int CONFIRM_X = 135;
    private static final int CONFIRM_Y = 47;
    private static final int CONFIRM_W = 18;
    private static final int CONFIRM_H = 18;

    // Exact anchor positions for the 5 wide markers in radio_gui.png (76, 80, 90, 100, 108 MHz)
    private static final int[] ANCHOR_FREQS = {760, 800, 900, 1000, 1080};
    private static final int[] ANCHOR_X = {59, 71, 97, 123, 143};

    private final boolean targetBlock;
    private final boolean isAnalyser;
    private final BlockPos pos;
    private final InteractionHand hand;
    private final ItemStack displayItem;
    private final boolean initialAllFormatting;
    private final boolean initialAllContent;

    private int frequency;
    private boolean draggingBar = false;

    private Checkbox allFormattingCheckbox;
    private Checkbox allContentCheckbox;

    public RadioFrequencyScreen(InteractionHand hand, int currentFrequency, ItemStack displayItem) {
        super(Component.translatable("ui.leadage.radio.tuning"));
        this.targetBlock = false;
        this.isAnalyser = false;
        this.pos = BlockPos.ZERO;
        this.hand = hand;
        this.displayItem = displayItem != null && !displayItem.isEmpty() ? displayItem : ModItems.RADIO.asStack();
        this.frequency = RadioConstants.clampFrequency(currentFrequency);
        this.initialAllFormatting = true;
        this.initialAllContent = true;
    }

    public RadioFrequencyScreen(BlockPos pos, int currentFrequency, ItemStack displayItem) {
        super(Component.translatable("ui.leadage.radio.tuning"));
        this.targetBlock = true;
        this.isAnalyser = false;
        this.pos = pos.immutable();
        this.hand = InteractionHand.MAIN_HAND;
        this.displayItem = displayItem != null && !displayItem.isEmpty() ? displayItem : ModItems.RADIO.asStack();
        this.frequency = RadioConstants.clampFrequency(currentFrequency);
        this.initialAllFormatting = true;
        this.initialAllContent = true;
    }

    public RadioFrequencyScreen(BlockPos pos, int currentFrequency, boolean allFormatting, boolean allContent, ItemStack displayItem) {
        super(Component.translatable("ui.leadage.radio.tuning"));
        this.targetBlock = true;
        this.isAnalyser = true;
        this.pos = pos.immutable();
        this.hand = InteractionHand.MAIN_HAND;
        this.displayItem = displayItem != null && !displayItem.isEmpty() ? displayItem : ModItems.RADIO_ANALYSER.asStack();
        this.frequency = RadioConstants.clampFrequency(currentFrequency);
        this.initialAllFormatting = allFormatting;
        this.initialAllContent = allContent;
    }

    private int guiLeft() {
        return (this.width - PANEL_W) / 2 - 14;
    }

    private int guiTop() {
        return (this.height - PANEL_H) / 2 - (isAnalyser ? 20 : 0);
    }

    @Override
    protected void init() {
        if (isAnalyser) {
            int x = guiLeft();
            int y = guiTop();

            allFormattingCheckbox = new Checkbox(
                    x + 6,
                    y + PANEL_H + 6,
                    156,
                    20,
                    Component.translatable("ui.leadage.analyser.all_formatting"),
                    initialAllFormatting
            );
            addRenderableWidget(allFormattingCheckbox);

            allContentCheckbox = new Checkbox(
                    x + 6,
                    y + PANEL_H + 30,
                    156,
                    20,
                    Component.translatable("ui.leadage.analyser.all_content"),
                    initialAllContent
            );
            addRenderableWidget(allContentCheckbox);
        }
    }

    private void confirmAndClose() {
        boolean allFmt = allFormattingCheckbox == null || allFormattingCheckbox.selected();
        boolean allCnt = allContentCheckbox == null || allContentCheckbox.selected();
        NetworkHandler.sendToServer(new SetRadioFrequencyPacket(targetBlock, pos, hand, frequency, allFmt, allCnt));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        onClose();
    }

    private void setFrequencyWithSound(int newFrequency) {
        int clamped = RadioConstants.clampFrequency(newFrequency);
        if (clamped != this.frequency) {
            this.frequency = clamped;
            float ratio = (clamped - RadioConstants.MIN_FREQUENCY)
                    / (float) (RadioConstants.MAX_FREQUENCY - RadioConstants.MIN_FREQUENCY);
            Minecraft.getInstance().getSoundManager().play(
                    SimpleSoundInstance.forUI(AllSoundEvents.SCROLL_VALUE.getMainEvent(), 1.5F + 0.15F * ratio)
            );
        }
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

    private static int snapFrequency(int raw, int step) {
        int min = RadioConstants.MIN_FREQUENCY;
        int offset = raw - min;
        int snapped = Math.round(offset / (float) step) * step;
        return RadioConstants.clampFrequency(min + snapped);
    }

    /**
     * Maps frequency (760..1080) to the exact pixel center X on radio_gui.png,
     * aligning 76, 80, 90, 100, and 108 MHz dead-center on the wide 5px markers.
     */
    private static int frequencyToCursorCenterX(int freq) {
        int f = RadioConstants.clampFrequency(freq);
        for (int i = 0; i < ANCHOR_FREQS.length - 1; i++) {
            int f0 = ANCHOR_FREQS[i];
            int f1 = ANCHOR_FREQS[i + 1];
            if (f <= f1) {
                double t = (f - f0) / (double) (f1 - f0);
                return (int) Math.round(ANCHOR_X[i] + t * (ANCHOR_X[i + 1] - ANCHOR_X[i]));
            }
        }
        return ANCHOR_X[ANCHOR_X.length - 1];
    }

    private static int mouseXToFrequency(double localX) {
        if (localX <= ANCHOR_X[0]) {
            return ANCHOR_FREQS[0];
        }
        for (int i = 0; i < ANCHOR_X.length - 1; i++) {
            int x0 = ANCHOR_X[i];
            int x1 = ANCHOR_X[i + 1];
            if (localX <= x1) {
                double t = (localX - x0) / (double) (x1 - x0);
                return (int) Math.round(ANCHOR_FREQS[i] + t * (ANCHOR_FREQS[i + 1] - ANCHOR_FREQS[i]));
            }
        }
        return ANCHOR_FREQS[ANCHOR_FREQS.length - 1];
    }

    private boolean isHoveringBar(double mouseX, double mouseY) {
        int bx = guiLeft() + BAR_X;
        int by = guiTop() + BAR_Y;
        return mouseX >= bx && mouseX <= bx + BAR_W && mouseY >= by && mouseY <= by + BAR_H;
    }

    private boolean isHoveringConfirm(double mouseX, double mouseY) {
        int bx = guiLeft() + CONFIRM_X;
        int by = guiTop() + CONFIRM_Y;
        return mouseX >= bx && mouseX <= bx + CONFIRM_W && mouseY >= by && mouseY <= by + CONFIRM_H;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (isHoveringConfirm(mouseX, mouseY)) {
                confirmAndClose();
                return true;
            }
            if (isHoveringBar(mouseX, mouseY)) {
                draggingBar = true;
                int raw = mouseXToFrequency(mouseX - guiLeft());
                setFrequencyWithSound(snapFrequency(raw, getCurrentStep()));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingBar && button == 0) {
            int raw = mouseXToFrequency(mouseX - guiLeft());
            setFrequencyWithSound(snapFrequency(raw, getCurrentStep()));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingBar) {
            draggingBar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int step = getCurrentStep();
        int direction = delta > 0 ? 1 : -1;
        setFrequencyWithSound(snapFrequency(this.frequency + direction * step, step));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) { // Enter
            confirmAndClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int x = guiLeft();
        int y = guiTop();

        // 1. Main Create-style radio GUI background
        graphics.blit(TEXTURE, x, y, 0, 0, PANEL_W, PANEL_H, TEX_W, TEX_H);

        // 2. Title in the top gold banner (no drop shadow, Create style)
        int titleWidth = this.font.width(this.title);
        graphics.drawString(this.font, this.title, x + 80 - titleWidth / 2, y + 4, 0x3D3D3D, false);

        // 3. Frequency numeric readout inside the left dark box (left of the drawn "MHz")
        String numberText = (frequency % 10 == 0)
                ? String.valueOf(frequency / 10)
                : String.format(Locale.ROOT, "%.1f", frequency / 10.0D);

        int textWidth = this.font.width(numberText);
        if (textWidth <= 17) {
            graphics.drawString(this.font, numberText, x + 29 - textWidth, y + 24, 0xFFD37F, false);
        } else {
            graphics.pose().pushPose();
            float scale = 17.0F / textWidth;
            graphics.pose().translate(x + 12, y + 25, 0);
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.drawString(this.font, numberText, 0, 0, 0xFFD37F, false);
            graphics.pose().popPose();
        }

        // 4. Slider cursor sprite aligned on the tick bar
        int cursorCenterX = frequencyToCursorCenterX(frequency);
        graphics.blit(TEXTURE, x + cursorCenterX - (CURSOR_W / 2), y + CURSOR_Y,
                CURSOR_U, CURSOR_V, CURSOR_W, CURSOR_H, TEX_W, TEX_H);

        // 5. Subtle hover highlight on the checkmark confirm button
        if (isHoveringConfirm(mouseX, mouseY)) {
            graphics.fill(x + CONFIRM_X + 1, y + CONFIRM_Y + 1,
                    x + CONFIRM_X + CONFIRM_W - 1, y + CONFIRM_Y + CONFIRM_H - 1, 0x33FFFFFF);
        }

        // 6. Subtle step hint in the bottom-left grey bar
        graphics.drawString(this.font, "Shift: 0.1 | Alt: 5.0", x + 10, y + 52, 0x606060, false);

        // 7. 3D block/item display in the corner (Create style, next to the pointer arrow)
        GuiGameElement.of(displayItem)
                .<GuiGameElement.GuiRenderBuilder>at(x + PANEL_W + 6, y + PANEL_H - 38, 100)
                .scale(2.8)
                .render(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);

        // Tooltip when hovering the frequency bar
        if (isHoveringBar(mouseX, mouseY)) {
            graphics.renderComponentTooltip(this.font, List.of(
                    Component.literal(RadioChannelHelper.formatFrequency(frequency)).withStyle(ChatFormatting.GOLD),
                    Component.literal("Scroll or drag to tune").withStyle(ChatFormatting.GRAY),
                    Component.literal("Shift: 0.1 MHz | Alt: 5.0 MHz").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
