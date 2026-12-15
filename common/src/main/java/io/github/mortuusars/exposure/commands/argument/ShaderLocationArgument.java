package io.github.mortuusars.exposure.commands.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;

public class ShaderLocationArgument implements SerializableArgument.ContextFree<Identifier> {
    public static final Type<ShaderLocationArgument> TYPE = SerializableArgument.singletonType(new ShaderLocationArgument());

    @Override
    public Type<ShaderLocationArgument> type() {
        return TYPE;
    }

    @Override
    public Identifier parse(StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggestResource(context.getSource().availablePostEffects(), builder);
    }
}
