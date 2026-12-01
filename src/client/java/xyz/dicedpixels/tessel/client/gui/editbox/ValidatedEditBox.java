package xyz.dicedpixels.tessel.client.gui.editbox;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

// game rule screen style validation: text turns red while the input does not parse
public abstract class ValidatedEditBox extends EditBox {
    public static final int HEIGHT = 18;
    public static final int WIDTH = 96;
    private boolean valid = true;

    ValidatedEditBox(Font font, Component label, String initial) {
        super(font, WIDTH, HEIGHT, label);
        setValue(initial);
        setResponder(this::validate);
    }

    public boolean isValid() {
        return valid;
    }

    void markInvalid() {
        valid = false;
        setTextColor(CommonColors.RED);
    }

    void markValid() {
        valid = true;
        setTextColor(DEFAULT_TEXT_COLOR);
    }

    abstract void validate(String text);
}
