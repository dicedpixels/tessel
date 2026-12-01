package xyz.dicedpixels.tessel.client.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class Buttons {
    private static final int DONE_WIDTH = 100;
    private static final int ON_WIDTH = 40;
    private static final int RESET_WIDTH = 50;

    private Buttons() {
    }

    private static Button create(String key, int width, Runnable action) {
        return Button.builder(Component.translatable(key), _ -> action.run()).width(width).build();
    }

    public static Button createDone(Runnable action) {
        return create("tessel.gui.done", DONE_WIDTH, action);
    }

    public static Button createOff(Runnable action) {
        return create("tessel.gui.off", ON_WIDTH, action);
    }

    public static Button createOn(Runnable action) {
        return create("tessel.gui.on", ON_WIDTH, action);
    }

    public static Button createReset(Runnable action) {
        return create("tessel.gui.reset", RESET_WIDTH, action);
    }
}
