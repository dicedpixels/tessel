package xyz.dicedpixels.tessel.client.command;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public interface ClientMessages {
    static DynamicCommandExceptionType dynamicErrorType(String key, String fallback) {
        return new DynamicCommandExceptionType(arg -> Component.translatableWithFallback(key, fallback, arg));
    }

    static void error(FabricClientCommandSource source, String key, String fallback, Object... args) {
        source.sendError(Component.translatableWithFallback(key, fallback, args));
    }

    static SimpleCommandExceptionType errorType(String key, String fallback) {
        return new SimpleCommandExceptionType(Component.translatableWithFallback(key, fallback));
    }

    static void send(FabricClientCommandSource source, String key, String fallback, Object... args) {
        source.sendFeedback(Component.translatableWithFallback(key, fallback, args));
    }

    static void send(String key, String fallback, Object... args) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.sendSystemMessage(Component.translatableWithFallback(key, fallback, args));
        }
    }
}
