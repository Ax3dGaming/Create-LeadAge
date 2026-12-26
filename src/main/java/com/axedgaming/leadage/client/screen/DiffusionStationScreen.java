package com.axedgaming.leadage.client.screen;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.ModItems;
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
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class DiffusionStationScreen extends AbstractContainerScreen<DiffusionStationMenu> {

    private static final ResourceLocation TEXTURE =
            LeadAge.asResource("textures/gui/diffusion_station_gui.png");
    private static final ResourceLocation RADIO_TEXTURE =
            LeadAge.asResource("textures/gui/radio_gui.png");

    private static final int TEX_W = 340;
    private static final int TEX_H = 156;

    private static final int PANEL_W = 168;
    private static final int PANEL_H = 156;

    // Cursor sprite reused from radio_gui.png
    private static final int RADIO_TEX_W = 176;
    private static final int RADIO_TEX_H = 71;
    private static final int CURSOR_U = 171;
    private static final int CURSOR_V = 21;
    private static final int CURSOR_W = 5;
    private static final int CURSOR_H = 15;
    private static final int CURSOR_Y = 16;

    // Frequency tick bar hitbox
    private static final int BAR_X = 54;
    private static final int BAR_Y = 17;
    private static final int BAR_W = 95;
    private static final int BAR_H = 14;
    private static final int[] ANCHOR_FREQS = {760, 800, 900, 1000, 1080};
    private static final int[] ANCHOR_X = {59, 71, 97, 123, 143};

    // Action row overlays in diffusion_station_gui.png
    private static final int OVERLAY_U = 176;
    private static final int OVERLAY_W = 144;
    private static final int OVERLAY_H = 20;
    private static final int OVERLAY_X = 3;
    private static final int OVERLAY_WAIT_V = 36;
    private static final int OVERLAY_REDSTONE_V = 58;
    private static final int OVERLAY_EMPTY_V = 80;

    private static final int[] ROW_Y = {36, 58, 80, 102};

    // Bottom bar controls
    private static final int MAGNIFIER_X = 2;
    private static final int MAGNIFIER_Y = 133;
    private static final int MAGNIFIER_W = 14;
    private static final int MAGNIFIER_H = 16;

    private static final int PLUS_X = 107;
    private static final int PLUS_Y = 132;
    private static final int PLUS_W = 18;
    private static final int PLUS_H = 18;

    private static final int CONFIRM_X = 135;
    private static final int CONFIRM_Y = 132;
    private static final int CONFIRM_W = 18;
    private static final int CONFIRM_H = 18;

    private final List<DiffusionAction> editedActions = new ArrayList<>();
    private final EditBox[] messageBoxes = new EditBox[DiffusionStationBlockEntity.MAX_ACTIONS];
    private int editedFrequency;
    private boolean draggingBar = false;

    public DiffusionStationScreen(DiffusionStationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 168;
        this.imageHeight = 268;

        DiffusionStationBlockEntity be = menu.getBlockEntity();
        if (be != null) {
            this.editedFrequency = be.getFrequency();
            for (DiffusionAction action : be.getActions()) {
                this.editedActions.add(action.copy());
            }
        } else {
            this.editedFrequency = RadioConstants.DEFAULT_FREQUENCY;
        }

        ensureValidActions();
    }

    private void ensureValidActions() {
        if (editedActions.isEmpty()) {
            editedActions.add(DiffusionAction.sendMessageAction(""));
            editedActions.add(DiffusionAction.waitAction(1, DiffusionAction.TimeUnit.SECONDS));
            return;
        }
        while (editedActions.size() > DiffusionStationBlockEntity.MAX_ACTIONS) {
            editedActions.remove(editedActions.size() - 1);
        }
        DiffusionAction last = editedActions.get(editedActions.size() - 1);
        if (last.getType() != DiffusionAction.Type.WAIT) {
            if (editedActions.size() < DiffusionStationBlockEntity.MAX_ACTIONS) {
                editedActions.add(DiffusionAction.waitAction(1, DiffusionAction.TimeUnit.SECONDS));
            } else {
                editedActions.set(editedActions.size() - 1, DiffusionAction.waitAction(1, DiffusionAction.TimeUnit.SECONDS));
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        rebuildMessageBoxes();
    }

    private void rebuildMessageBoxes() {
        clearWidgets();
        for (int i = 0; i < messageBoxes.length; i++) {
            messageBoxes[i] = null;
        }

        int x = this.leftPos;
        int y = this.topPos;

        for (int i = 0; i < editedActions.size(); i++) {
            DiffusionAction action = editedActions.get(i);
            if (action.getType() == DiffusionAction.Type.SEND_MESSAGE) {
                EditBox box = new EditBox(this.font, x + 62, y + ROW_Y[i] + 5, 80, 12, Component.empty());
                box.setBordered(false);
                box.setTextColor(0xFFFFFF);
                box.setMaxLength(DiffusionAction.MAX_MESSAGE_LENGTH);
                box.setValue(action.getMessage());
                box.setResponder(action::setMessage);
                addRenderableWidget(box);
                messageBoxes[i] = box;
            }
        }
    }

    private void playScrollSound(float pitch) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(AllSoundEvents.SCROLL_VALUE.getMainEvent(), pitch)
        );
    }

    private void setFrequencyWithSound(int newFrequency) {
        int clamped = RadioConstants.clampFrequency(newFrequency);
        if (clamped != this.editedFrequency) {
            this.editedFrequency = clamped;
            float ratio = (clamped - RadioConstants.MIN_FREQUENCY)
                    / (float) (RadioConstants.MAX_FREQUENCY - RadioConstants.MIN_FREQUENCY);
            playScrollSound(1.5F + 0.15F * ratio);
        }
    }

    private static int snapToWholeMHz(int raw) {
        int min = RadioConstants.MIN_FREQUENCY;
        int step = RadioConstants.NORMAL_STEP;
        int offset = raw - min;
        int snapped = Math.round(offset / (float) step) * step;
        return RadioConstants.clampFrequency(min + snapped);
    }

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
        if (localX <= ANCHOR_X[0]) return ANCHOR_FREQS[0];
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

    private boolean isInRect(double mx, double my, int rx, int ry, int rw, int rh) {
        int x = this.leftPos + rx;
        int y = this.topPos + ry;
        return mx >= x && mx <= x + rw && my >= y && my <= y + rh;
    }

    private void cycleActionType(int index, int dir) {
        // Last slot is always WAIT (>= 1s)
        if (index == editedActions.size() - 1) {
            return;
        }
        DiffusionAction action = editedActions.get(index);
        DiffusionAction.Type[] types = DiffusionAction.Type.values();
        int next = (action.getType().ordinal() + dir + types.length) % types.length;
        action.setType(types[next]);
        playScrollSound(1.6F);
        rebuildMessageBoxes();
    }

    private void confirmAndClose() {
        ensureValidActions();
        DiffusionStationBlockEntity be = menu.getBlockEntity();
        if (be != null) {
            NetworkHandler.sendToServer(new SetDiffusionStationPacket(
                    be.getBlockPos(),
                    editedFrequency,
                    editedActions
            ));
        }
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        onClose();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Main Diffusion Station Create-style panel
        graphics.blit(TEXTURE, x, y, 0, 0, PANEL_W, PANEL_H, TEX_W, TEX_H);

        // 2. Action row overlays (Send Message is already drawn on the base panel)
        for (int i = 0; i < DiffusionStationBlockEntity.MAX_ACTIONS; i++) {
            int rowY = y + ROW_Y[i];
            if (i >= editedActions.size()) {
                graphics.blit(TEXTURE, x + OVERLAY_X, rowY, OVERLAY_U, OVERLAY_EMPTY_V, OVERLAY_W, OVERLAY_H, TEX_W, TEX_H);
            } else {
                DiffusionAction.Type type = editedActions.get(i).getType();
                if (type == DiffusionAction.Type.WAIT) {
                    graphics.blit(TEXTURE, x + OVERLAY_X, rowY, OVERLAY_U, OVERLAY_WAIT_V, OVERLAY_W, OVERLAY_H, TEX_W, TEX_H);
                } else if (type == DiffusionAction.Type.AWAIT_POWERED || type == DiffusionAction.Type.AWAIT_PULSE) {
                    graphics.blit(TEXTURE, x + OVERLAY_X, rowY, OVERLAY_U, OVERLAY_REDSTONE_V, OVERLAY_W, OVERLAY_H, TEX_W, TEX_H);
                }
            }
        }

        // 3. Frequency slider cursor (from radio_gui.png)
        int cursorCenterX = frequencyToCursorCenterX(editedFrequency);
        graphics.blit(RADIO_TEXTURE, x + cursorCenterX - (CURSOR_W / 2), y + CURSOR_Y,
                CURSOR_U, CURSOR_V, CURSOR_W, CURSOR_H, RADIO_TEX_W, RADIO_TEX_H);

        // 4. Button hover / disabled overlays
        if (editedActions.size() >= DiffusionStationBlockEntity.MAX_ACTIONS) {
            graphics.fill(x + PLUS_X + 1, y + PLUS_Y + 1, x + PLUS_X + PLUS_W - 1, y + PLUS_Y + PLUS_H - 1, 0x66000000);
        } else if (isInRect(mouseX, mouseY, PLUS_X, PLUS_Y, PLUS_W, PLUS_H)) {
            graphics.fill(x + PLUS_X + 1, y + PLUS_Y + 1, x + PLUS_X + PLUS_W - 1, y + PLUS_Y + PLUS_H - 1, 0x33FFFFFF);
        }

        if (isInRect(mouseX, mouseY, CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H)) {
            graphics.fill(x + CONFIRM_X + 1, y + CONFIRM_Y + 1, x + CONFIRM_X + CONFIRM_W - 1, y + CONFIRM_Y + CONFIRM_H - 1, 0x33FFFFFF);
        }

        // 5. Create Player Inventory panel centered below
        AllGuiTextures.PLAYER_INVENTORY.render(graphics, x - 4, y + 160);
        graphics.drawString(this.font, this.playerInventoryTitle, x + 4, y + 166, 0x404040, false);

        // 6. 3D Diffusion Station block display next to the pointer arrow
        GuiGameElement.of(ModItems.DIFFUSION_STATION.asStack())
                .<GuiGameElement.GuiRenderBuilder>at(x + PANEL_W + 6, y + PANEL_H - 38, 100)
                .scale(2.8)
                .render(graphics);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // Title in gold header (no shadow, Create style)
        int titleWidth = this.font.width(this.title);
        graphics.drawString(this.font, this.title, 80 - titleWidth / 2, 4, 0x3D3D3D, false);

        // Frequency readout inside left dark box (left of "MHz")
        String numberText = (editedFrequency % 10 == 0)
                ? String.valueOf(editedFrequency / 10)
                : String.format(Locale.ROOT, "%.1f", editedFrequency / 10.0D);
        int textWidth = this.font.width(numberText);
        if (textWidth <= 17) {
            graphics.drawString(this.font, numberText, 29 - textWidth, 20, 0xFFD37F, false);
        } else {
            graphics.pose().pushPose();
            float scale = 17.0F / textWidth;
            graphics.pose().translate(12, 21, 0);
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.drawString(this.font, numberText, 0, 0, 0xFFD37F, false);
            graphics.pose().popPose();
        }

        // Labels inside each active action row
        DiffusionStationBlockEntity be = menu.getBlockEntity();
        int currentIndex = be != null && be.isRotating() ? be.getCurrentActionIndex() : -1;

        for (int i = 0; i < editedActions.size(); i++) {
            DiffusionAction action = editedActions.get(i);
            int rowY = ROW_Y[i];
            int textY = rowY + 6;
            boolean isLast = (i == editedActions.size() - 1);

            if (i == currentIndex) {
                graphics.fill(14, rowY + 7, 17, rowY + 10, 0xFF55FF55);
            }

            switch (action.getType()) {
                case SEND_MESSAGE -> {
                    drawCenteredNoShadow(graphics, Component.translatable("ui.leadage.diffusion.msg"), 44, textY, 0xFFFFFF);
                }
                case WAIT -> {
                    int labelColor = isLast ? 0xFFE6A0 : 0xFFFFFF;
                    drawCenteredNoShadow(graphics, Component.translatable("ui.leadage.diffusion.wait"), 44, textY, labelColor);
                    drawCenteredNoShadow(graphics, Component.literal(String.valueOf(action.getDuration())), 74, textY, 0xFFFFFF);
                    Component unit = action.getTimeUnit() == DiffusionAction.TimeUnit.SECONDS
                            ? Component.translatable("ui.leadage.diffusion.sec")
                            : Component.translatable("ui.leadage.diffusion.min");
                    drawCenteredNoShadow(graphics, unit, 104, textY, 0xFFFFFF);
                }
                case AWAIT_POWERED -> {
                    drawCenteredNoShadow(graphics, Component.translatable("ui.leadage.diffusion.powered"), 59, textY, 0xFFFFFF);
                }
                case AWAIT_PULSE -> {
                    drawCenteredNoShadow(graphics, Component.translatable("ui.leadage.diffusion.pulse"), 59, textY, 0xFFFFFF);
                }
            }
        }
    }

    private void drawCenteredNoShadow(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        int w = this.font.width(text);
        graphics.drawString(this.font, text, centerX - w / 2, y, color, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isInRect(mouseX, mouseY, MAGNIFIER_X, MAGNIFIER_Y, MAGNIFIER_W, MAGNIFIER_H)) {
            renderValidItemsTooltip(graphics, mouseX, mouseY);
        } else if (isInRect(mouseX, mouseY, BAR_X, BAR_Y, BAR_W, BAR_H)) {
            graphics.renderComponentTooltip(this.font, List.of(
                    Component.literal(RadioChannelHelper.formatFrequency(editedFrequency)).withStyle(ChatFormatting.GOLD),
                    Component.literal("Scroll or drag: 1.0 MHz").withStyle(ChatFormatting.GRAY),
                    Component.literal("Left / Right arrows: 0.1 MHz").withStyle(ChatFormatting.DARK_GRAY)
            ), mouseX, mouseY);
        } else if (isInRect(mouseX, mouseY, PLUS_X, PLUS_Y, PLUS_W, PLUS_H)) {
            graphics.renderTooltip(this.font, Component.translatable("ui.leadage.diffusion.add_hint"), mouseX, mouseY);
        } else {
            renderActionHoverTooltip(graphics, mouseX, mouseY);
        }
    }

    private void renderActionHoverTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        for (int i = 0; i < editedActions.size(); i++) {
            int rowY = ROW_Y[i];
            DiffusionAction action = editedActions.get(i);
            boolean isLast = (i == editedActions.size() - 1);

            if (action.getType() == DiffusionAction.Type.WAIT) {
                if (isInRect(mouseX, mouseY, 31, rowY + 2, 26, 16)) {
                    List<Component> tip = new ArrayList<>();
                    tip.add(Component.translatable("ui.leadage.diffusion.wait").withStyle(ChatFormatting.GOLD));
                    if (isLast) {
                        tip.add(Component.translatable("ui.leadage.diffusion.last_locked").withStyle(ChatFormatting.GRAY));
                    } else {
                        tip.add(Component.translatable("ui.leadage.diffusion.cycle_hint").withStyle(ChatFormatting.GRAY));
                    }
                    graphics.renderComponentTooltip(this.font, tip, mouseX, mouseY);
                    return;
                }
                if (isInRect(mouseX, mouseY, 61, rowY + 2, 26, 16)) {
                    graphics.renderTooltip(this.font, Component.translatable("ui.leadage.diffusion.duration_hint"), mouseX, mouseY);
                    return;
                }
                if (isInRect(mouseX, mouseY, 91, rowY + 2, 26, 16)) {
                    graphics.renderTooltip(this.font, Component.translatable("ui.leadage.diffusion.unit_hint"), mouseX, mouseY);
                    return;
                }
            } else if (action.getType() == DiffusionAction.Type.SEND_MESSAGE) {
                if (isInRect(mouseX, mouseY, 31, rowY + 2, 26, 16)) {
                    graphics.renderTooltip(this.font, Component.translatable("ui.leadage.diffusion.cycle_hint"), mouseX, mouseY);
                    return;
                }
            } else {
                if (isInRect(mouseX, mouseY, 31, rowY + 2, 56, 16)) {
                    Component desc = action.getType() == DiffusionAction.Type.AWAIT_POWERED
                            ? Component.translatable("ui.leadage.diffusion.powered_desc")
                            : Component.translatable("ui.leadage.diffusion.pulse_desc");
                    graphics.renderComponentTooltip(this.font, List.of(
                            desc.copy().withStyle(ChatFormatting.GOLD),
                            Component.translatable("ui.leadage.diffusion.cycle_hint").withStyle(ChatFormatting.GRAY)
                    ), mouseX, mouseY);
                    return;
                }
            }
        }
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (isInRect(mouseX, mouseY, CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H)) {
                confirmAndClose();
                return true;
            }
            if (isInRect(mouseX, mouseY, PLUS_X, PLUS_Y, PLUS_W, PLUS_H)) {
                if (editedActions.size() < DiffusionStationBlockEntity.MAX_ACTIONS) {
                    // Insert new Send Message right before the final WAIT action
                    editedActions.add(editedActions.size() - 1, DiffusionAction.sendMessageAction(""));
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1F));
                    rebuildMessageBoxes();
                }
                return true;
            }
            if (isInRect(mouseX, mouseY, BAR_X, BAR_Y, BAR_W, BAR_H)) {
                draggingBar = true;
                int raw = mouseXToFrequency(mouseX - this.leftPos);
                setFrequencyWithSound(snapToWholeMHz(raw));
                return true;
            }
        }

        // Action row interactions (left-click to cycle/adjust, right-click on non-last row to delete)
        for (int i = 0; i < editedActions.size(); i++) {
            int rowY = ROW_Y[i];
            DiffusionAction action = editedActions.get(i);
            boolean isLast = (i == editedActions.size() - 1);

            if (button == 1 && !isLast && isInRect(mouseX, mouseY, 31, rowY + 2, 114, 16)) {
                editedActions.remove(i);
                ensureValidActions();
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.85F));
                rebuildMessageBoxes();
                return true;
            }

            if (button == 0) {
                if (action.getType() == DiffusionAction.Type.WAIT) {
                    if (isInRect(mouseX, mouseY, 31, rowY + 2, 26, 16)) {
                        cycleActionType(i, 1);
                        return true;
                    }
                    if (isInRect(mouseX, mouseY, 61, rowY + 2, 26, 16)) {
                        int step = Screen.hasShiftDown() ? 5 : 1;
                        int next = action.getDuration() + step;
                        if (next > DiffusionAction.MAX_DURATION) next = DiffusionAction.MIN_DURATION;
                        action.setDuration(next);
                        playScrollSound(1.5F + 0.15F * (next / 60.0F));
                        return true;
                    }
                    if (isInRect(mouseX, mouseY, 91, rowY + 2, 26, 16)) {
                        action.setTimeUnit(action.getTimeUnit() == DiffusionAction.TimeUnit.SECONDS
                                ? DiffusionAction.TimeUnit.MINUTES
                                : DiffusionAction.TimeUnit.SECONDS);
                        playScrollSound(1.6F);
                        return true;
                    }
                } else if (action.getType() == DiffusionAction.Type.SEND_MESSAGE) {
                    if (isInRect(mouseX, mouseY, 31, rowY + 2, 26, 16)) {
                        cycleActionType(i, 1);
                        return true;
                    }
                } else {
                    if (isInRect(mouseX, mouseY, 31, rowY + 2, 56, 16)) {
                        cycleActionType(i, 1);
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingBar && button == 0) {
            int raw = mouseXToFrequency(mouseX - this.leftPos);
            setFrequencyWithSound(snapToWholeMHz(raw));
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
        int dir = delta > 0 ? 1 : -1;

        // Scroll frequency bar
        if (isInRect(mouseX, mouseY, BAR_X, BAR_Y, BAR_W, BAR_H)
                || isInRect(mouseX, mouseY, 11, 17, 36, 14)) {
            setFrequencyWithSound(snapToWholeMHz(this.editedFrequency + dir * RadioConstants.NORMAL_STEP));
            return true;
        }

        // Scroll action row boxes
        for (int i = 0; i < editedActions.size(); i++) {
            int rowY = ROW_Y[i];
            DiffusionAction action = editedActions.get(i);

            if (action.getType() == DiffusionAction.Type.WAIT) {
                if (isInRect(mouseX, mouseY, 31, rowY + 2, 26, 16)) {
                    cycleActionType(i, dir);
                    return true;
                }
                if (isInRect(mouseX, mouseY, 61, rowY + 2, 26, 16)) {
                    int step = Screen.hasShiftDown() ? 5 : 1;
                    int next = Math.max(DiffusionAction.MIN_DURATION,
                            Math.min(DiffusionAction.MAX_DURATION, action.getDuration() + dir * step));
                    if (next != action.getDuration()) {
                        action.setDuration(next);
                        playScrollSound(1.5F + 0.15F * (next / 60.0F));
                    }
                    return true;
                }
                if (isInRect(mouseX, mouseY, 91, rowY + 2, 26, 16)) {
                    action.setTimeUnit(action.getTimeUnit() == DiffusionAction.TimeUnit.SECONDS
                            ? DiffusionAction.TimeUnit.MINUTES
                            : DiffusionAction.TimeUnit.SECONDS);
                    playScrollSound(1.6F);
                    return true;
                }
            } else if (action.getType() == DiffusionAction.Type.SEND_MESSAGE) {
                if (isInRect(mouseX, mouseY, 31, rowY + 2, 26, 16)) {
                    cycleActionType(i, dir);
                    return true;
                }
            } else {
                if (isInRect(mouseX, mouseY, 31, rowY + 2, 56, 16)) {
                    cycleActionType(i, dir);
                    return true;
                }
            }
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (EditBox box : messageBoxes) {
            if (box != null && box.isFocused()) {
                if (keyCode == 256) { // ESC
                    return super.keyPressed(keyCode, scanCode, modifiers);
                }
                if (box.keyPressed(keyCode, scanCode, modifiers)) {
                    return true;
                }
                return true;
            }
        }
        if (keyCode == 263) { // Left arrow: -0.1 MHz
            setFrequencyWithSound(this.editedFrequency - RadioConstants.FINE_STEP);
            return true;
        }
        if (keyCode == 262) { // Right arrow: +0.1 MHz
            setFrequencyWithSound(this.editedFrequency + RadioConstants.FINE_STEP);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
