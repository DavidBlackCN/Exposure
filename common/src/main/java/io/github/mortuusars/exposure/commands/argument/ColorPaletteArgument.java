package io.github.mortuusars.exposure.commands.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.mortuusars.exposure.Exposure;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.concurrent.CompletableFuture;

public class ColorPaletteArgument implements SerializableArgument.ContextFree<Identifier> {
    public static final Type<ColorPaletteArgument> TYPE = SerializableArgument.singletonType(new ColorPaletteArgument());

    @Override
    public Type<ColorPaletteArgument> type() {
        return TYPE;
    }

    @Override
    public Identifier parse(StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        var keys = context.getSource().holderLookups().lookupOrThrow(Exposure.Registries.COLOR_PALETTE)
                .listElementIds().map(ResourceKey::identifier);
        return SuggestionContext.suggestResource(keys, builder);
    }
}
