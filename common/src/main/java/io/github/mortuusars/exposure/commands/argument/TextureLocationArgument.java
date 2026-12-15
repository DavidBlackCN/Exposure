package io.github.mortuusars.exposure.commands.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class TextureLocationArgument implements SerializableArgument.ContextFree<Identifier> {
    public static final Type<TextureLocationArgument> TYPE = SerializableArgument.singletonType(new TextureLocationArgument());

    @Override
    public Type<TextureLocationArgument> type() {
        return TYPE;
    }

    @Override
    public Identifier parse(StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        if (context.getSource().server() != null) return builder.buildFuture();
        return SuggestionContext.suggestResource(getTextureLocations(), builder);
    }

    private static Stream<Identifier> getTextureLocations() {
        return Minecraft.getInstance().getResourceManager()
                .listResources("textures", rl -> true)
                .keySet()
                .stream();
    }
}
