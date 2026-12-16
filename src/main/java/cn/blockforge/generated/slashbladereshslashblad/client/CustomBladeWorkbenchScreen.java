package cn.blockforge.generated.slashbladereshslashblad.client;

import cn.blockforge.generated.slashbladereshslashblad.BladePartCatalog;
import cn.blockforge.generated.slashbladereshslashblad.SlashArtCatalog;
import cn.blockforge.generated.slashbladereshslashblad.menu.CustomBladeWorkbenchMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 四个外观来源、四区域 RGB 染色与一个 SA 选择栏；所有选择仅需点击，不消耗额外物品。 */
public final class CustomBladeWorkbenchScreen extends AbstractContainerScreen<CustomBladeWorkbenchMenu> {
    private static final String[] PART_KEYS = {"blade", "guard", "sheath", "handle"};
    private static final char[] CHANNEL_LABELS = {'R', 'G', 'B'};
    private static final int[] CHANNEL_COLORS = {0xFFFF6B6B, 0xFF7CE57C, 0xFF6FA8FF};
    /** 滑轨渐变用的纯色：R 条黑到红、G 条黑到绿、B 条黑到蓝。 */
    private static final int[] CHANNEL_GRADIENTS = {0xFF0000, 0x00FF00, 0x0000FF};
    private static final int FIELD_WIDTH = 56;
    private static final int SWATCH_WIDTH = 14;
    /** SA 栏缩短让位给拆分按钮（137 起）；下拉列表宽度不变，名字过长会被省略号截断。 */
    private static final int SA_FIELD_WIDTH = 80;
    private static final int LIST_WIDTH = 116;
    private static final int VISIBLE_ROWS = 7;
    /** 染色面板几何：三根 0～255 滑杆 + 色块预览，所见即最终乘进贴图的 RGB 滤镜。 */
    private static final int EDITOR_WIDTH = 150;
    private static final int EDITOR_HEIGHT = 104;
    private static final int BAR_X = 16;
    private static final int BAR_WIDTH = 84;
    private final int[] scrollOffsets = new int[5];
    private int openDropdown = -1;
    private List<BladePartCatalog.Entry> bladeEntries = List.of();
    private List<SlashArtCatalog.Entry> artEntries = List.of();
    private int previewPart;
    private int dyeEditorPart = -1;
    private final int[] draftChannels = new int[3];
    private int draggingChannel = -1;

    public CustomBladeWorkbenchScreen(CustomBladeWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 334;
        imageHeight = 194;
        inventoryLabelX = 28;
        inventoryLabelY = 99;
    }

    @Override protected void init() {
        super.init();
        if (minecraft != null && minecraft.player != null) {
            bladeEntries = BladePartCatalog.scan(minecraft.player.registryAccess());
            artEntries = SlashArtCatalog.scan(minecraft.player.registryAccess());
        }
        addRenderableWidget(Button.builder(Component.translatable("button.slashbladeresh_slashblad.disassemble"), button -> {
            if (minecraft != null && minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, CustomBladeWorkbenchMenu.DISASSEMBLE_BUTTON);
        }).bounds(leftPos + 137, topPos + 82, 34, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("button.slashbladeresh_slashblad.assemble"), button -> {
            if (minecraft != null && minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, CustomBladeWorkbenchMenu.ASSEMBLE_BUTTON);
        }).bounds(leftPos + 175, topPos + 82, 56, 20).build());
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (dyeEditorPart < 0) {
            drawSwatchTooltips(graphics, mouseX, mouseY);
            drawBladeSlotTooltip(graphics, mouseX, mouseY);
        }
        if (openDropdown >= 0) {
            graphics.flush();
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 350.0F);
            drawOpenDropdown(graphics, openDropdown, mouseX, mouseY);
            graphics.pose().popPose();
            graphics.flush();
        }
        if (dyeEditorPart >= 0) {
            graphics.flush();
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 450.0F);
            drawDyeEditor(graphics, mouseX, mouseY);
            graphics.pose().popPose();
            graphics.flush();
        }
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF241B1B);
        graphics.fill(x + 5, y + 5, x + 241, y + 105, 0xFF4A2D2A);
        graphics.fill(x + 250, y + 5, x + imageWidth - 5, y + imageHeight - 5, 0xFF171717);
        graphics.renderOutline(x + 250, y + 5, imageWidth - 255, imageHeight - 10, 0xFF8BA9B5);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFFB5794E);
        boolean locked = menu.bladeLoaded();
        for (int i = 0; i < 4; i++) {
            int sx = x + (i < 2 ? 27 : 147), sy = y + (i % 2 == 0 ? 33 : 65);
            graphics.fill(sx, sy, sx + 18, sy + 18, locked ? 0xFF150D0D : 0xFF181818);
            graphics.renderOutline(sx, sy, 18, 18, locked ? 0xFF9C4A4A : 0xFFD0A060);
            if (locked && !menu.getSlot(i).hasItem())
                graphics.drawString(font, "×", sx + 6, sy + 5, 0xFFE08A8A, false);
            drawClosedDropdown(graphics, i, fieldX(i), sy);
            drawSwatch(graphics, i, swatchX(i), sy);
        }
        drawClosedDropdown(graphics, CustomBladeWorkbenchMenu.SA_PART,
                fieldX(CustomBladeWorkbenchMenu.SA_PART), fieldY(CustomBladeWorkbenchMenu.SA_PART));
        // 拆分槽底板：位于界面顶部（标题右侧），青色边框与四个橙色材料槽区分。
        graphics.fill(x + 107, y + 7, x + 126, y + 27, 0xFF101418);
        graphics.renderOutline(x + 107, y + 7, 19, 20, 0xFF67D0E4);
        graphics.drawString(font, Component.translatable("tooltip.slashbladeresh_slashblad.blade_slot"),
                x + 130, y + 12, 0xFF9FE8F5, false);
        drawPartPreview(graphics);
    }

    /** 色块按钮：显示该区域当前的染色结果，白块代表未染色。 */
    private void drawSwatch(GuiGraphics graphics, int part, int x, int y) {
        graphics.fill(x, y, x + SWATCH_WIDTH, y + 18, 0xFF0D0D0D);
        graphics.fill(x + 1, y + 1, x + SWATCH_WIDTH - 1, y + 17, 0xFF000000 | effectiveColor(part));
        graphics.renderOutline(x, y, SWATCH_WIDTH, 18, dyeEditorPart == part ? 0xFF67D0E4 : 0xFFD0A060);
    }

    /** 拆分槽悬停提示：说明这把刀当前处于未拆分还是已拆分状态。 */
    private void drawBladeSlotTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int sx = leftPos + 108, sy = topPos + 8;
        if (mouseX < sx || mouseX >= sx + 18 || mouseY < sy || mouseY >= sy + 18) return;
        net.minecraft.world.item.ItemStack blade = menu.bladeInSlot();
        var line1 = Component.translatable("tooltip.slashbladeresh_slashblad.blade_slot").withStyle(s -> s.withColor(0xFFFFD18A));
        var line2 = Component.translatable(blade.isEmpty()
                ? "tooltip.slashbladeresh_slashblad.blade_slot_empty"
                : cn.blockforge.generated.slashbladereshslashblad.BladeData.customDisassembled(blade)
                        ? "tooltip.slashbladeresh_slashblad.blade_slot_open"
                        : "tooltip.slashbladeresh_slashblad.blade_slot_ready").withStyle(s -> s.withColor(0xFFB9C6CC));
        graphics.renderTooltip(font, java.util.List.of(line1, line2), java.util.Optional.empty(), mouseX, mouseY);
    }

    private void drawSwatchTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        for (int i = 0; i < 4; i++) {
            int sx = swatchX(i), sy = fieldY(i);
            if (mouseX < sx || mouseX >= sx + SWATCH_WIDTH || mouseY < sy || mouseY >= sy + 18) continue;
            int rgb = menu.dyeColor(i);
            graphics.renderTooltip(font, java.util.List.of(
                    Component.translatable("tooltip.slashbladeresh_slashblad.dye_swatch").withStyle(s -> s.withColor(0xFFFFD18A)),
                    Component.translatable("tooltip.slashbladeresh_slashblad.dye_color",
                            (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF)),
                    java.util.Optional.empty(), mouseX, mouseY);
            return;
        }
    }

    /** 编辑中显示草稿色（未点完成前预览与色块同步变化），否则显示服务端已记录的颜色。 */
    private int effectiveColor(int part) {
        if (part == dyeEditorPart) return draftRgb();
        return menu.dyeColor(part);
    }

    private int draftRgb() {
        return ((draftChannels[0] & 0xFF) << 16) | ((draftChannels[1] & 0xFF) << 8) | (draftChannels[2] & 0xFF);
    }

    private void drawDyeEditor(GuiGraphics graphics, int mouseX, int mouseY) {
        int px = leftPos + (imageWidth - EDITOR_WIDTH) / 2;
        int py = topPos + 30;
        graphics.fill(px, py, px + EDITOR_WIDTH, py + EDITOR_HEIGHT, 0xF0141010);
        graphics.renderOutline(px, py, EDITOR_WIDTH, EDITOR_HEIGHT, 0xFF67D0E4);
        String partName = Component.translatable("part.slashbladeresh_slashblad." + PART_KEYS[dyeEditorPart]).getString();
        graphics.drawCenteredString(font, Component.translatable("label.slashbladeresh_slashblad.dye_title", partName),
                px + EDITOR_WIDTH / 2, py + 6, 0xFFFFD18A);
        for (int i = 0; i < 3; i++) {
            int rowY = py + 22 + i * 15;
            graphics.drawString(font, String.valueOf(CHANNEL_LABELS[i]), px + 6, rowY + 1, CHANNEL_COLORS[i], false);
            int bx = px + BAR_X, bw = BAR_WIDTH;
            // 滑轨画成该通道纯色从黑到满的 RGB 渐变，滑块是竖线标记。
            for (int s = 0; s < bw; s++) {
                int level = s * 255 / (bw - 1);
                graphics.fill(bx + s, rowY, bx + s + 1, rowY + 7, channelColor(i, level));
            }
            graphics.renderOutline(bx, rowY, bw, 7, 0xFF9AA9B5);
            int knob = bx + Math.clamp(draftChannels[i] * (bw - 1) / 255, 0, bw - 1);
            graphics.fill(knob, rowY - 2, knob + 2, rowY + 9, 0xFFFFFFFF);
            graphics.renderOutline(knob, rowY - 2, 2, 11, 0xFF000000);
            graphics.drawString(font, Integer.toString(draftChannels[i]), bx + bw + 6, rowY + 1, 0xFFE6E6E6, false);
        }
        int previewY = py + 66;
        graphics.renderOutline(px + BAR_X - 1, previewY - 1, 26, 20, 0xFF0D0D0D);
        graphics.fill(px + BAR_X, previewY, px + BAR_X + 24, previewY + 18, 0xFF000000 | draftRgb());
        drawEditorButton(graphics, Component.translatable("button.slashbladeresh_slashblad.dye_reset"),
                px + 46, previewY, 50, 14, mouseX, mouseY, 0);
        drawEditorButton(graphics, Component.translatable("button.slashbladeresh_slashblad.dye_done"),
                px + 100, previewY, 40, 14, mouseX, mouseY, 1);
    }

    /** 滑轨渐变只按本通道纯色：从黑到红/绿/蓝，不再用其他通道做底（那会显示成蓝粉黄）。 */
    private int channelColor(int channel, int level) {
        int base = CHANNEL_GRADIENTS[channel];
        int r = ((base >> 16) & 0xFF) * level / 255;
        int g = ((base >> 8) & 0xFF) * level / 255;
        int b = (base & 0xFF) * level / 255;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private void drawEditorButton(GuiGraphics graphics, Component label, int x, int y, int w, int h,
                                  int mouseX, int mouseY, int index) {
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        graphics.fill(x, y, x + w, y + h, hover ? 0xFF426371 : 0xFF2A2A2A);
        graphics.renderOutline(x, y, w, h, 0xFF8BA9B5);
        graphics.drawCenteredString(font, label, x + w / 2, y + (h - font.lineHeight) / 2, 0xFFFFFFFF);
    }

    private void drawPartPreview(GuiGraphics graphics) {
        int panelX = leftPos + 255, panelY = topPos + 24;
        graphics.enableScissor(panelX, panelY, panelX + 74, topPos + 184);
        if (!bladeEntries.isEmpty()) {
            int selected = Math.clamp(menu.selection(previewPart), 0, bladeEntries.size() - 1);
            CustomBladeRenderer.renderWorkbenchPreview(graphics, bladeEntries.get(selected), previewPart,
                    panelX + 37, topPos + 98, 70, 136, effectiveColor(previewPart));
        }
        graphics.disableScissor();
        graphics.renderOutline(panelX, panelY, 74, 160, 0xFF5D7782);
    }

    private void drawClosedDropdown(GuiGraphics graphics, int part, int x, int y) {
        int width = fieldWidth(part);
        graphics.fill(x, y, x + width, y + 18, 0xFF171717);
        graphics.renderOutline(x, y, width, 18, openDropdown == part ? 0xFF67D0E4 : 0xFF8BA9B5);
        String value = entryCount(part) == 0 ? Component.translatable("label.slashbladeresh_slashblad.no_model").getString()
                : entryName(part, Math.clamp(menu.selection(part), 0, entryCount(part) - 1));
        graphics.drawString(font, fit(value, width - 18), x + 3, y + 5, 0xFFE6E6E6, false);
        graphics.drawString(font, openDropdown == part ? "▲" : "▼", x + width - 11, y + 5, 0xFF67D0E4, false);
    }

    private void drawOpenDropdown(GuiGraphics graphics, int part, int mouseX, int mouseY) {
        int x = fieldX(part), y = fieldY(part) + 18;
        int count = entryCount(part);
        int visible = Math.min(VISIBLE_ROWS, count);
        int offset = Math.clamp(scrollOffsets[part], 0, Math.max(0, count - visible));
        graphics.fill(x - 1, y - 1, x + LIST_WIDTH + 1, y + visible * 14 + 1, 0xFF8BA9B5);
        for (int row = 0; row < visible; row++) {
            int index = offset + row;
            int ry = y + row * 14;
            boolean hover = mouseX >= x && mouseX < x + LIST_WIDTH && mouseY >= ry && mouseY < ry + 14;
            boolean selected = index == Math.clamp(menu.selection(part), 0, Math.max(0, count - 1));
            graphics.fill(x, ry, x + LIST_WIDTH, ry + 14, hover ? 0xFF426371 : selected ? 0xFF304C59 : 0xFF202020);
            graphics.drawString(font, fit(entryName(part, index), LIST_WIDTH - 6), x + 3, ry + 3,
                    selected ? 0xFFFFD18A : 0xFFFFFFFF, false);
        }
        if (count > visible) {
            String amount = (offset + 1) + "-" + (offset + visible) + "/" + count;
            graphics.drawString(font, amount, x + LIST_WIDTH - font.width(amount) - 3, y + 3, 0xFF9FE8F5, false);
        }
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, fit(title.getString(), imageWidth - 16), 8, 7, 0xFFFFFFFF, false);
        for (int i = 0; i < 4; i++) {
            int x = i < 2 ? 8 : 128, y = i % 2 == 0 ? 23 : 55;
            graphics.drawString(font, Component.translatable("part.slashbladeresh_slashblad." + PART_KEYS[i]), x, y, 0xFFFFD18A, false);
        }
        graphics.drawString(font, Component.translatable("part.slashbladeresh_slashblad.sa"), 8, 87, 0xFFFFD18A, false);
        graphics.drawCenteredString(font, Component.translatable("label.slashbladeresh_slashblad.part_preview"), 292, 11, 0xFFFFD18A);
        graphics.drawCenteredString(font, Component.translatable("part.slashbladeresh_slashblad." + PART_KEYS[previewPart]),
                292, 174, 0xFF9FE8F5);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFE8DCC8, false);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (dyeEditorPart >= 0) {
            if (clickDyeEditor(mouseX, mouseY)) return true;
            closeDyeEditor();
            return true;
        }
        // 拆分槽有刀时四个材料槽上锁：点空格给提示；槽里剩的老材料仍可正常取回。
        if (menu.bladeLoaded()) {
            for (int i = 0; i < 4; i++) {
                net.minecraft.world.inventory.Slot part = menu.getSlot(i);
                int sx = leftPos + part.x, sy = topPos + part.y;
                if (!part.hasItem() && mouseX >= sx - 1 && mouseX < sx + 18 && mouseY >= sy - 1 && mouseY < sy + 18) {
                    if (minecraft != null && minecraft.player != null) minecraft.player.displayClientMessage(
                            Component.translatable("msg.slashbladeresh_slashblad.custom_parts_locked"), true);
                    return true;
                }
            }
        }
        if (openDropdown >= 0) {
            int part = openDropdown;
            int x = fieldX(part), y = fieldY(part) + 18;
            int visible = Math.min(VISIBLE_ROWS, entryCount(part));
            for (int row = 0; row < visible; row++) {
                int ry = y + row * 14;
                if (mouseX >= x && mouseX < x + LIST_WIDTH && mouseY >= ry && mouseY < ry + 14) {
                    choose(part, scrollOffsets[part] + row);
                    openDropdown = -1;
                    return true;
                }
            }
        }
        for (int i = 0; i < 4; i++) {
            int sx = swatchX(i), sy = fieldY(i);
            if (mouseX >= sx && mouseX < sx + SWATCH_WIDTH && mouseY >= sy && mouseY < sy + 18) {
                openDyeEditor(i);
                return true;
            }
        }
        for (int i = 0; i <= CustomBladeWorkbenchMenu.SA_PART; i++) {
            int x = fieldX(i), y = fieldY(i);
            if (mouseX >= x && mouseX < x + fieldWidth(i) && mouseY >= y && mouseY < y + 18) {
                openDropdown = openDropdown == i ? -1 : i;
                if (i < CustomBladeWorkbenchMenu.SA_PART) previewPart = i;
                if (openDropdown >= 0) revealSelection(i);
                return true;
            }
        }
        openDropdown = -1;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** 返回 true 表示点击落在面板内部（滑杆或按钮）。 */
    private boolean clickDyeEditor(double mouseX, double mouseY) {
        int px = leftPos + (imageWidth - EDITOR_WIDTH) / 2;
        int py = topPos + 30;
        if (mouseX < px || mouseX >= px + EDITOR_WIDTH || mouseY < py || mouseY >= py + EDITOR_HEIGHT) return false;
        int previewY = py + 66;
        if (hitButton(px + 46, previewY, 50, 14, mouseX, mouseY)) {
            for (int i = 0; i < 3; i++) draftChannels[i] = 255;
            sendDye();
            return true;
        }
        if (hitButton(px + 100, previewY, 40, 14, mouseX, mouseY)) {
            closeDyeEditor();
            return true;
        }
        for (int i = 0; i < 3; i++) {
            int rowY = py + 22 + i * 15;
            int bx = px + BAR_X;
            if (mouseX >= bx - 2 && mouseX <= bx + BAR_WIDTH + 2 && mouseY >= rowY - 4 && mouseY <= rowY + 11) {
                draggingChannel = i;
                setChannelFromMouse(i, mouseX);
                return true;
            }
        }
        return true;
    }

    private boolean hitButton(int x, int y, int w, int h, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dyeEditorPart >= 0 && draggingChannel >= 0) {
            setChannelFromMouse(draggingChannel, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dyeEditorPart >= 0 && draggingChannel >= 0) {
            draggingChannel = -1;
            sendDye();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void setChannelFromMouse(int channel, double mouseX) {
        int px = leftPos + (imageWidth - EDITOR_WIDTH) / 2;
        int bx = px + BAR_X;
        int ratio = (int) Math.clamp((mouseX - bx) * 255.0 / (BAR_WIDTH - 1), 0.0, 255.0);
        draftChannels[channel] = ratio;
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (dyeEditorPart >= 0 && (keyCode == 256 || keyCode == 257)) { // Esc / Enter：先收染色面板
            closeDyeEditor();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void openDyeEditor(int part) {
        openDropdown = -1;
        previewPart = part;
        dyeEditorPart = part;
        int rgb = menu.dyeColor(part);
        draftChannels[0] = (rgb >> 16) & 0xFF;
        draftChannels[1] = (rgb >> 8) & 0xFF;
        draftChannels[2] = rgb & 0xFF;
        draggingChannel = -1;
    }

    private void closeDyeEditor() {
        if (draggingChannel < 0) sendDye();
        dyeEditorPart = -1;
        draggingChannel = -1;
    }

    private void sendDye() {
        if (minecraft != null && minecraft.gameMode != null && dyeEditorPart >= 0)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                    CustomBladeWorkbenchMenu.DYE_BUTTON_BASE + ((dyeEditorPart & 0x3) << 24) + draftRgb());
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (dyeEditorPart >= 0) return true;
        if (openDropdown >= 0 && entryCount(openDropdown) > 0) {
            int count = entryCount(openDropdown);
            int max = Math.max(0, count - Math.min(VISIBLE_ROWS, count));
            scrollOffsets[openDropdown] = Math.clamp(scrollOffsets[openDropdown] + (scrollY < 0 ? 1 : -1), 0, max);
            return true;
        }
        for (int i = 0; i <= CustomBladeWorkbenchMenu.SA_PART; i++) {
            int x = fieldX(i), y = fieldY(i), count = entryCount(i);
            if (mouseX >= x && mouseX < x + fieldWidth(i) && mouseY >= y && mouseY < y + 18 && count > 0) {
                choose(i, Math.floorMod(menu.selection(i) + (scrollY < 0 ? 1 : -1), count));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void revealSelection(int part) {
        int selected = Math.clamp(menu.selection(part), 0, Math.max(0, entryCount(part) - 1));
        if (selected < scrollOffsets[part]) scrollOffsets[part] = selected;
        if (selected >= scrollOffsets[part] + VISIBLE_ROWS) scrollOffsets[part] = selected - VISIBLE_ROWS + 1;
    }

    private void choose(int part, int value) {
        if (minecraft != null && minecraft.gameMode != null && value >= 0 && value < entryCount(part))
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                    CustomBladeWorkbenchMenu.SELECT_BUTTON_BASE + part * 1000 + value);
    }

    private int entryCount(int part) { return part == CustomBladeWorkbenchMenu.SA_PART ? artEntries.size() : bladeEntries.size(); }
    private int fieldWidth(int part) { return part == CustomBladeWorkbenchMenu.SA_PART ? SA_FIELD_WIDTH : FIELD_WIDTH; }
    private int fieldX(int part) {
        if (part == CustomBladeWorkbenchMenu.SA_PART) return leftPos + 49;
        return leftPos + (part < 2 ? 49 : 168);
    }
    private int fieldY(int part) {
        if (part == CustomBladeWorkbenchMenu.SA_PART) return topPos + 83;
        return topPos + (part % 2 == 0 ? 33 : 65);
    }
    private int swatchX(int part) { return fieldX(part) + FIELD_WIDTH + 2; }

    private String entryName(int part, int index) {
        if (part == CustomBladeWorkbenchMenu.SA_PART) {
            SlashArtCatalog.Entry entry = artEntries.get(index);
            String translated = Component.translatable(entry.translationKey()).getString();
            return translated.equals(entry.translationKey()) ? entry.id().getPath() : translated;
        }
        BladePartCatalog.Entry entry = bladeEntries.get(index);
        String translated = Component.translatable(entry.translationKey()).getString();
        return translated.equals(entry.translationKey()) ? entry.shortName() : translated;
    }

    private String fit(String text, int width) {
        if (font.width(text) <= width) return text;
        String ellipsis = "…";
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width(ellipsis))) + ellipsis;
    }
}
