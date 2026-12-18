package me.owdding.lib.utils.suggestions

import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.commands.suggestions.SuggestionContext
import tech.thatgravyboat.skyblockapi.utils.extentions.sanitizeForCommandInput


public interface MeowddingSuggestionProvider : SuggestionProvider<FabricClientCommandSource> {

    public fun suggest(builder: SuggestionsBuilder, name: String) {
        val filtered = name.sanitizeForCommandInput()
        if (SuggestionContext.matchesSubStr(builder.remaining.lowercase(), filtered.lowercase())) {
            builder.suggest(filtered)
        }
    }

}
