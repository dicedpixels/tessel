package xyz.dicedpixels.tessel.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

public interface Arguments {
    static <S, T, B extends ArgumentBuilder<S, B>> B optionalArgument(B node, String name, ArgumentType<T> type,
        Command<S> with, Command<S> without) {
        return node.then(RequiredArgumentBuilder.<S, T>argument(name, type).executes(with)).executes(without);
    }
}
