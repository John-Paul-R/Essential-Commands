package com.fibermc.essentialcommands.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.server.level.ServerPlayer;

public final class CommandUtil {

    private CommandUtil() {}

    public static RequiredArgumentBuilder<CommandSourceStack, EntitySelector> targetPlayerArgument() {
        return NicknameTargetResolver.targetPlayerArgumentNonGreedy();
    }

    public static CommandSyntaxException createSimpleException(Message msg) {
        return new CommandSyntaxException(new SimpleCommandExceptionType(msg), msg);
    }

    public static ServerPlayer getCommandTargetPlayer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            return NicknameTargetResolver.getPlayer(context, "target_player");
        } catch (IllegalArgumentException e) {
            return context.getSource().getPlayer();
        }
    }

}
