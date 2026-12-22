package com.axedgaming.leadage.client.screen;

import com.axedgaming.leadage.common.network.NetworkHandler;
import com.axedgaming.leadage.common.network.SetStainedGlassPatternPacket;
import com.axedgaming.leadage.common.utils.StainedGlassPattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

import java.util.List;

public class StainedGlassPatternScreen extends Screen {

    private static final int PANEL_W = 224;
    private static final int PANEL_H = 164;

    private static final int GRID_COLS = 4;
    private static final int GRID_ROWS = 3;
    private static final int CELL_SIZE = 24;
    private static final int GRID_X_OFFSET = 12;
    private static final int GRID_Y_OFFSET = 46;

    private final InteractionHand hand;
    private StainedGlassPattern.Category activeCategory;
    private String selectedPatternId;
    private int scrollRow = 0;

    public StainedGlassPatternScreen(InteractionHand hand, String currentPatternId) {
        super(Component.translatable("ui.leadage.pattern.title"));
        this.hand = hand;
        this.selectedPatternId = currentPatternId == null ? "" : currentPatternId;

        StainedGlassPattern current = StainedGlassPattern.byId(this.selectedPatternId);
        this.activeCategory = current != null ? current.getCategory() : StainedGlassPattern.Category.BASIC;
    }

    private int leftPos() {
        return (this.width - PANEL_W) / 2;
    }

    private int topPos() {
        return (this.height - PANEL_H) / 2;
    }

    @Override
    protected void init() {
        rebuildInterface();
    }

    private void rebuildInterface() {
        clearWidgets();

        int x = leftPos();
        int y = topPos();

        // 3 Category tabs at the top
        StainedGlassPattern.Category[] categories = StainedGlassPattern.Category.values();
        int tabWidth = 64;
        for (int i = 0; i < categories.length; i++) {
            StainedGlassPattern.Category cat = categories[i];
            Button tabBtn = Button.builder(Component.translatable(cat.getTranslationKey()), btn -> {
                this.activeCategory = cat;
                this.scrollRow = 0;
                rebuildInterface();
            }).bounds(x + 12 + i * (tabWidth + 4), y + 20, tabWidth, 18).build();
            tabBtn.active = (cat != this.activeCategory);
            addRenderableWidget(tabBtn);
        }

        // Validate & Clear buttons at bottom
        addRenderableWidget(Button.builder(Component.translatable("ui.leadage.validate"), btn -> {
            NetworkHandler.sendToServer(new SetStainedGlassPatternPacket(hand, selectedPatternId));
            onClose();
        }).bounds(x + 12, y + PANEL_H - 28, 96, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("ui.leadage.reset"), btn -> {
            this.selectedPatternId = "";
        }).bounds(x + 116, y + PANEL_H - 28, 96, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        int x = leftPos();
        int y = topPos();

        // Main panel
        graphics.fill(x, y, x + PANEL_W, y + PANEL_H, 0xE6262626);
        graphics.renderOutline(x, y, PANEL_W, PANEL_H, 0xFF5A5A5A);

        // Title
        graphics.drawCenteredString(this.font, this.title, x + PANEL_W / 2, y + 7, 0xFFFFFF);

        // Stonecutter-style pattern grid background
        int gridX = x + GRID_X_OFFSET;
        int gridY = y + GRID_Y_OFFSET;
        int gridW = GRID_COLS * CELL_SIZE;
        int gridH = GRID_ROWS * CELL_SIZE;

        graphics.fill(gridX - 2, gridY - 2, gridX + gridW + 2, gridY + gridH + 2, 0xCC181818);
        graphics.renderOutline(gridX - 2, gridY - 2, gridW + 4, gridH + 4, 0xFF444444);

        List<StainedGlassPattern> list = StainedGlassPattern.byCategory(activeCategory);
        StainedGlassPattern hoveredPattern = null;

        int startIndex = scrollRow * GRID_COLS;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int idx = startIndex + row * GRID_COLS + col;
                if (idx >= list.size()) {
                    continue;
                }

                StainedGlassPattern pattern = list.get(idx);
                int cx = gridX + col * CELL_SIZE;
                int cy = gridY + row * CELL_SIZE;

                boolean selected = pattern.getId().equals(selectedPatternId);
                boolean hovered = mouseX >= cx && mouseX < cx + CELL_SIZE && mouseY >= cy && mouseY < cy + CELL_SIZE;

                int bg = selected ? 0xFF5A4E24 : (hovered ? 0xFF484848 : 0xFF2E2E2E);
                int border = selected ? 0xFFFFD37F : (hovered ? 0xFFAAAAAA : 0xFF555555);

                graphics.fill(cx + 1, cy + 1, cx + CELL_SIZE - 1, cy + CELL_SIZE - 1, bg);
                graphics.renderOutline(cx + 1, cy + 1, CELL_SIZE - 2, CELL_SIZE - 2, border);

                graphics.renderItem(pattern.getPreviewStack(), cx + 4, cy + 4);

                if (hovered) {
                    hoveredPattern = pattern;
                }
            }
        }

        // Right-side preview panel
        int previewX = x + 122;
        int previewY = y + 44;
        int previewW = 90;
        int previewH = 76;

        graphics.fill(previewX, previewY, previewX + previewW, previewY + previewH, 0xCC1B1B1B);
        graphics.renderOutline(previewX, previewY, previewW, previewH, 0xFF4A4A4A);

        StainedGlassPattern selected = StainedGlassPattern.byId(selectedPatternId);
        if (selected != null) {
            graphics.renderItem(selected.getPreviewStack(), previewX + previewW / 2 - 8, previewY + 12);
            graphics.drawCenteredString(this.font,
                    Component.translatable(selected.getTranslationKey()),
                    previewX + previewW / 2, previewY + 38, 0xFFD37F);
            graphics.drawCenteredString(this.font,
                    Component.translatable(selected.getCategory().getTranslationKey()),
                    previewX + previewW / 2, previewY + 52, 0xA0A0A0);
        } else {
            graphics.drawCenteredString(this.font,
                    Component.translatable("ui.leadage.pattern.none"),
                    previewX + previewW / 2, previewY + 32, 0x888888);
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        if (hoveredPattern != null) {
            graphics.renderComponentTooltip(this.font, List.of(
                    Component.translatable(hoveredPattern.getTranslationKey()).withStyle(ChatFormatting.GOLD),
                    Component.translatable(hoveredPattern.getCategory().getTranslationKey()).withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int gridX = leftPos() + GRID_X_OFFSET;
            int gridY = topPos() + GRID_Y_OFFSET;
            List<StainedGlassPattern> list = StainedGlassPattern.byCategory(activeCategory);

            int startIndex = scrollRow * GRID_COLS;
            for (int row = 0; row < GRID_ROWS; row++) {
                for (int col = 0; col < GRID_COLS; col++) {
                    int idx = startIndex + row * GRID_COLS + col;
                    if (idx >= list.size()) {
                        continue;
                    }

                    int cx = gridX + col * CELL_SIZE;
                    int cy = gridY + row * CELL_SIZE;
                    if (mouseX >= cx && mouseX < cx + CELL_SIZE && mouseY >= cy && mouseY < cy + CELL_SIZE) {
                        this.selectedPatternId = list.get(idx).getId();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        List<StainedGlassPattern> list = StainedGlassPattern.byCategory(activeCategory);
        int totalRows = (int) Math.ceil(list.size() / (double) GRID_COLS);
        int maxScroll = Math.max(0, totalRows - GRID_ROWS);

        if (delta < 0 && scrollRow < maxScroll) {
            scrollRow++;
            return true;
        }
        if (delta > 0 && scrollRow > 0) {
            scrollRow--;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
