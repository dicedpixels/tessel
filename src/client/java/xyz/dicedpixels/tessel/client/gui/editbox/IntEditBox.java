package xyz.dicedpixels.tessel.client.gui.editbox;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public class IntEditBox extends ValidatedEditBox {
    private final IntConsumer listener;
    private final int max;
    private final int min;

    private IntEditBox(Font font, Component label, int value, int min, int max, IntConsumer listener) {
        super(font, label, Integer.toString(value));
        this.min = min;
        this.max = max;
        this.listener = listener;
        setMaxLength(Math.max(Integer.toString(min).length(), Integer.toString(max).length()));
    }

    public static IntEditBox create(Font font, Component label, int value, int min, int max, IntConsumer listener) {
        return new IntEditBox(font, label, value, min, max, listener);
    }

    public void setValue(int value) {
        setValue(Integer.toString(value));
    }

    @Override
    void validate(String text) {
        try {
            var parsed = Integer.parseInt(text.trim());
            if (parsed >= min && parsed <= max) {
                markValid();
                listener.accept(parsed);
            } else {
                markInvalid();
            }
        } catch (NumberFormatException exception) {
            markInvalid();
        }
    }
}
