package xyz.dicedpixels.tessel.command;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public interface Messages {
    static DynamicCommandExceptionType dynamicErrorType(String key, String fallback) {
        return new DynamicCommandExceptionType(arg -> Component.translatableWithFallback(key, fallback, arg));
    }

    static SimpleCommandExceptionType errorType(String key, String fallback) {
        return new SimpleCommandExceptionType(Component.translatableWithFallback(key, fallback));
    }

    static void send(CommandSourceStack source, String key, String fallback, Object... args) {
        source.sendSystemMessage(Component.translatableWithFallback(key, fallback, args));
    }

    static void success(CommandSourceStack source, String key, String fallback, Object... args) {
        source.sendSuccess(() -> Component.translatableWithFallback(key, fallback, args), true);
    }
}
