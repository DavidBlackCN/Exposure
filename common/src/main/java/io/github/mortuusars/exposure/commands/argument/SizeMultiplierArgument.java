package io.github.mortuusars.exposure.commands.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.mortuusars.exposure.data.export.ExportSize;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class SizeMultiplierArgument implements SerializableArgument.ContextFree<ExportSize> {
    public static final Type<SizeMultiplierArgument> TYPE = SerializableArgument.singletonType(new SizeMultiplierArgument());

    @Override
    public Type<SizeMultiplierArgument> type() {
        return TYPE;
    }

    @Override
    public ExportSize parse(StringReader reader) throws CommandSyntaxException {
        String string = reader.readString();
        @Nullable ExportSize size = ExportSize.byName(string);

        if (size == null)
            throw new SimpleCommandExceptionType(Component.translatable("argument.enum.invalid", string)).create();

        return size;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Arrays.stream(ExportSize.values())
                .map(ExportSize::getSerializedName), builder);
    }

    public static ExportSize getSize(final CommandContext<?> context, final String name) {
        return context.getArgument(name, ExportSize.class);
    }
}
