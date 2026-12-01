package xyz.dicedpixels.tessel.client.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public record ConfigValue(String modId, String key, boolean value, Consumer<Boolean> setter) {
    public CycleButton<Boolean> create(int width) {
        return create(width, 20);
    }

    public CycleButton<Boolean> create(int width, int height) {
        var id = modId + ".config." + key;
        return ToggleButtons.create(width, height, Component.translatable(id), value,
            Tooltip.create(Component.translatable(id + ".tooltip")), setter);
    }
}
