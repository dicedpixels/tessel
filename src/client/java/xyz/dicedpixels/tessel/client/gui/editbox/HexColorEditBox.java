package xyz.dicedpixels.tessel.client.gui.editbox;

import java.util.OptionalInt;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

public class HexColorEditBox extends ValidatedEditBox {
    private static final int MAX_LENGTH = 10;
    private static final int SWATCH_GAP = 4;
    private final IntConsumer colorListener;
    private int color;

    private HexColorEditBox(Font font, Component label, int color, IntConsumer colorListener) {
        super(font, label, format(color));
        this.color = color;
        this.colorListener = colorListener;
        setMaxLength(MAX_LENGTH);
    }

    public static HexColorEditBox create(Font font, Component label, int color, IntConsumer colorListener) {
        return new HexColorEditBox(font, label, color, colorListener);
    }

    private static String format(int color) {
        return (color & 0xFF000000) == 0xFF000000 ? String.format("#%06X", color & 0xFFFFFF)
            : String.format("#%08X", color);
    }

    private static OptionalInt parse(String text) {
        var trimmed = text.trim();
        OptionalInt parsed;
        if (trimmed.startsWith("#")) {
            parsed = parseHex(trimmed.substring(1));
        } else {
            parsed = parseHex(trimmed);
            if (parsed.isEmpty()) {
                try {
                    parsed = OptionalInt.of(Integer.parseUnsignedInt(trimmed));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return parsed;
    }

    private static OptionalInt parseHex(String hex) {
        var parsed = OptionalInt.empty();
        if (hex.length() == 6 || hex.length() == 8) {
            try {
                var value = Long.parseLong(hex, 16);
                parsed = OptionalInt.of(hex.length() == 6 ? (int) value | 0xFF000000 : (int) value);
            } catch (NumberFormatException ignored) {
            }
        }
        return parsed;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        isHovered = isHovered && isOverText(graphics.mouseX());
        var x = getX();
        var y = getY();
        var width = getWidth();
        var swatchSize = getHeight();
        graphics.fill(x, y, x + swatchSize, y + swatchSize, CommonColors.LIGHT_GRAY);
        graphics.fill(x + 1, y + 1, x + swatchSize - 1, y + swatchSize - 1, color);
        setWidth(width - swatchSize - SWATCH_GAP);
        setX(x + swatchSize + SWATCH_GAP);
        super.extractWidgetRenderState(graphics);
        setWidth(width);
        setX(x);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return super.isMouseOver(mouseX, mouseY) && isOverText(mouseX);
    }

    private boolean isOverText(double mouseX) {
        return mouseX >= getX() + getHeight() + SWATCH_GAP;
    }

    public void setColor(int color) {
        setValue(format(color));
    }

    @Override
    void validate(String text) {
        var parsed = parse(text);
        if (parsed.isPresent()) {
            color = parsed.getAsInt();
            markValid();
            colorListener.accept(color);
        } else {
            markInvalid();
        }
    }
}
