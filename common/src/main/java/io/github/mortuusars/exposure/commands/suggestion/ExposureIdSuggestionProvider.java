package io.github.mortuusars.exposure.commands.suggestion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.mortuusars.exposure.ExposureServer;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ExposureIdSuggestionProvider implements ServerOnlyCustomSuggestion {
    @Override
    public CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        List<String> ids = ExposureServer.exposureRepository().getAllIds();
        // I wanted to add ID sorting by gameTime, but suggestions are sorted alphabetically down the line anyway.
        // It can be done probably, but it's not worth the hassle
        return SuggestionContext.suggest(ids, builder);
    }
}
