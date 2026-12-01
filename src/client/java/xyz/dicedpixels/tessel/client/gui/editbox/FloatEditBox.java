package xyz.dicedpixels.tessel.client.gui.editbox;

import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public class FloatEditBox extends ValidatedEditBox {
    private final Consumer<Float> listener;
    private final float max;
    private final float min;

    private FloatEditBox(Font font, Component label, float value, float min, float max, Consumer<Float> listener) {
        super(font, label, Float.toString(value));
        this.min = min;
        this.max = max;
        this.listener = listener;
    }

    public static FloatEditBox create(Font font, Component label, float value, float min, float max,
        Consumer<Float> listener) {
        return new FloatEditBox(font, label, value, min, max, listener);
    }

    public void setValue(float value) {
        setValue(Float.toString(value));
    }

    @Override
    void validate(String text) {
        try {
            var parsed = Float.parseFloat(text.trim());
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
