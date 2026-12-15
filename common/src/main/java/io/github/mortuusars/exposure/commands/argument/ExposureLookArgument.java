package io.github.mortuusars.exposure.commands.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.mortuusars.exposure.data.export.ExportLook;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class ExposureLookArgument implements SerializableArgument.ContextFree<ExportLook> {
    public static final Type<ExposureLookArgument> TYPE = SerializableArgument.singletonType(new ExposureLookArgument());

    @Override
    public Type<ExposureLookArgument> type() {
        return TYPE;
    }

    @Override
    public ExportLook parse(StringReader reader) throws CommandSyntaxException {
        String string = reader.readString();
        @Nullable ExportLook look = ExportLook.byName(string);
        if (look == null)
            throw new SimpleCommandExceptionType(Component.translatable("argument.enum.invalid", string)).create();

        return look;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Arrays.stream(ExportLook.values())
                .filter(l -> l != ExportLook.REGULAR)
                .map(ExportLook::getSerializedName), builder);
    }

    public static ExportLook getLook(final CommandContext<?> context, final String name) {
        return context.getArgument(name, ExportLook.class);
    }
}
