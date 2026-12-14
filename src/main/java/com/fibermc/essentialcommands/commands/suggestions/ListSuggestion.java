package com.fibermc.essentialcommands.commands.suggestions;

import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class ListSuggestion {
    private ListSuggestion() {}

    public static CompletableFuture<Suggestions> buildSuggestions(SuggestionsBuilder builder, Collection<String> suggestionCollection) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);

        if (suggestionCollection.isEmpty()) { // If the list is empty then return no suggestions
            return Suggestions.empty(); // No suggestions
        }

        for (String str : suggestionCollection) { // Iterate through the supplied list
            if (str.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                builder.suggest(str); // Add every single entry to suggestions list.
            }
        }
        return builder.buildFuture(); // Create the CompletableFuture containing all the suggestions
    }

    @Contract(pure = true)
    public static @NotNull SuggestionProvider<CommandSourceStack> of(Supplier<Collection<String>> suggestionCollection) {
        return SuggestionProviders.serverOnly((server, context, builder)
            -> buildSuggestions(builder, suggestionCollection.get()));
    }

    @Contract(pure = true)
    public static @NotNull SuggestionProvider<CommandSourceStack> ofContext(ContextFunction<CommandContext<CommandSourceStack>, Collection<String>> suggestionCollection) {
        return SuggestionProviders.serverOnly((server, context, builder)
            -> buildSuggestions(builder, suggestionCollection.apply(withSourceStack(server, context))));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static CommandContext<CommandSourceStack> withSourceStack(MinecraftServer server, CommandContext<? extends SuggestionContext> context) {
        var source = context.getSource().entity() instanceof ServerPlayer player
            ? player.createCommandSourceStack()
            : server.createCommandSourceStack();
        return ((CommandContext) context).copyFor(source);
    }

}
