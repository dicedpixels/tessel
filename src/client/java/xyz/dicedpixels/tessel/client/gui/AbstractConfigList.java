package xyz.dicedpixels.tessel.client.gui;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import xyz.dicedpixels.tessel.client.gui.editbox.ValidatedEditBox;

public abstract class AbstractConfigList extends ContainerObjectSelectionList<AbstractConfigList.Row> {
    public static final int CATEGORY_HEIGHT = 24;
    public static final int COLUMN_SPACING = 4;
    public static final int COLUMN_WIDTH = 160;
    public static final int INPUT_WIDTH = ValidatedEditBox.WIDTH;
    public static final int LABEL_WIDTH = COLUMN_WIDTH * 2 - INPUT_WIDTH;
    public static final int WIDGET_HEIGHT = ValidatedEditBox.HEIGHT;
    private static final int ROW_WIDTH = 324;
    private static final int SCROLLBAR_BACKGROUND = ARGB.color(0x4D, CommonColors.BLACK);
    private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("widget/scroller");
    private final String modId;

    protected AbstractConfigList(String modId, Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
        this.modId = modId;
    }

    protected static Row createCategoryRow(Font font, Component title) {
        var text = title.copy().withStyle(ChatFormatting.GRAY);
        return new Row(0, new StringWidget(ROW_WIDTH, font.lineHeight, text, font));
    }

    public void addCategory(String id) {
        var title = Component.translatable(modId + ".gui.config.category." + id);
        addEntry(createCategoryRow(minecraft.font, title), CATEGORY_HEIGHT);
    }

    public void addRow(AbstractWidget... widgets) {
        addEntry(new Row(COLUMN_SPACING, widgets));
    }

    public StringWidget createLabel(String key) {
        return new StringWidget(LABEL_WIDTH, WIDGET_HEIGHT, Component.translatable(key), minecraft.font);
    }

    @Override
    protected void extractScrollbar(GuiGraphicsExtractor graphics) {
        if (scrollable()) {
            var scrollbarX = scrollBarX();
            graphics.fill(scrollbarX, getY(), scrollbarX + scrollbarWidth(), getBottom(), SCROLLBAR_BACKGROUND);
            graphics.blitSprite(GuiPipeline.TEXTURED, SCROLLER_SPRITE, scrollbarX, scrollBarY(), scrollbarWidth(),
                scrollerHeight());
            if (isOverScrollbar(graphics.mouseX(), graphics.mouseY())) {
                graphics.requestCursor(isDragging() ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND);
            }
        }
    }

    @Override
    public int getRowWidth() {
        return ROW_WIDTH;
    }

    public static class Row extends Entry<Row> {
        private final int spacing;
        private final List<AbstractWidget> widgets;

        public Row(int spacing, AbstractWidget... widgets) {
            this.spacing = spacing;
            this.widgets = List.of(widgets);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return widgets;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            var x = getX();
            for (var widget : widgets) {
                widget.setX(x);
                widget.setY(getY() + (getHeight() - widget.getHeight()) / 2);
                widget.extractRenderState(graphics);
                x += widget.getWidth() + spacing;
            }
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return widgets;
        }
    }
}
