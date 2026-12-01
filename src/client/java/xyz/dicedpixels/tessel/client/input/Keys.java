package xyz.dicedpixels.tessel.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.system.MemoryStack;

public interface Keys {
    static KeyMapping create(KeyMapping.Category category, String name) {
        return create(category, name, InputConstants.UNKNOWN.getValue());
    }

    static KeyMapping create(KeyMapping.Category category, String name, int key) {
        return new KeyMapping("key." + category.id().getNamespace() + "." + name, InputConstants.Type.KEYBOARD, key,
            category);
    }

    static boolean isDown(KeyMapping key) {
        var bound = KeyMappingHelper.getBoundKeyOf(key);
        var down = false;
        if (bound.getType() == InputConstants.Type.KEYBOARD) {
            down = InputConstants.isKeyDown(bound.getValue());
        } else {
            try (var stack = MemoryStack.stackPush()) {
                var x = stack.floats(0);
                var y = stack.floats(0);
                down = (SDLMouse.SDL_GetMouseState(x, y) & 1 << (bound.getValue() - 1)) != 0;
            }
        }
        return down;
    }

    static void register(KeyMapping key) {
        KeyMappingHelper.registerKeyMapping(key);
    }
}
