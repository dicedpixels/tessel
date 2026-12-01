package xyz.dicedpixels.tessel.client.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public final class ToggleButtons {
    private ToggleButtons() {
    }

    public static CycleButton<Boolean> create(int width, int height, Component label, boolean value,
        Consumer<Boolean> listener) {
        return CycleButton.booleanBuilder(Component.translatable("tessel.gui.on"),
                Component.translatable("tessel.gui.off"), value)
            .create(0, 0, width, height, label, (_, newValue) -> listener.accept(newValue));
    }

    public static CycleButton<Boolean> create(int width, int height, Component label, boolean value, Tooltip tooltip,
        Consumer<Boolean> listener) {
        return CycleButton.booleanBuilder(Component.translatable("tessel.gui.on"),
                Component.translatable("tessel.gui.off"), value).withTooltip(_ -> tooltip)
            .create(0, 0, width, height, label, (_, newValue) -> listener.accept(newValue));
    }

    public static CycleButton<Boolean> createValueOnly(int width, int height, Component label, boolean value,
        Consumer<Boolean> listener) {
        return CycleButton.booleanBuilder(Component.translatable("tessel.gui.on"),
                Component.translatable("tessel.gui.off"), value).displayOnlyValue()
            .create(0, 0, width, height, label, (_, newValue) -> listener.accept(newValue));
    }
}
