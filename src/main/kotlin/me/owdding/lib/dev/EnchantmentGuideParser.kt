package me.owdding.lib.dev

import me.owdding.ktmodules.Module
import me.owdding.lib.events.MeowddingLibRegisterCommandsEvent
import me.owdding.lib.generated.CodecUtils
import me.owdding.lib.generated.MeowddingLibCodecs
import me.owdding.lib.repo.EnchantmentRepoData
import me.owdding.lib.repo.EnchantmentRepoData.PassthroughRequirement
import me.owdding.lib.utils.sendWithPrefix
import net.minecraft.world.item.Items
import tech.thatgravyboat.repolib.api.RepoAPI
import tech.thatgravyboat.skyblockapi.api.datatype.DataType
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.datatype.getData
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.screen.InventoryChangeEvent
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.extentions.cleanName
import tech.thatgravyboat.skyblockapi.utils.extentions.contains
import tech.thatgravyboat.skyblockapi.utils.extentions.getRawLore
import tech.thatgravyboat.skyblockapi.utils.extentions.parseRomanOrArabic
import tech.thatgravyboat.skyblockapi.utils.json.Json.toJson
import tech.thatgravyboat.skyblockapi.utils.json.Json.toPrettyString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.send
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.onClick

@Module
//~ if >= 26.4 'public' -> 'internal'
internal object EnchantmentGuideParser {

    private val enabled by debugToggle("enchantment_guide_parser", "Parses Enchantment Data from the Enchantment Guide")

    private val maxLevelOverwrites = mapOf<String, Int>()

    private val itemMaxLevelOverwrites = mapOf(
        "Efficiency" to mapOf(
            SkyBlockId.item("stonk_pickaxe") to 6,
            SkyBlockId.item("promising_axe") to 5,
        ),
        "Feather Falling" to mapOf(
            SkyBlockId.item("spring_boots") to 20,
        ),
    )

    private val enchantments = mutableSetOf<EnchantmentRepoData.ParsedEnchantmentData>()

    private data class LoreReader(val content: List<String>) {
        private var index = 0

        fun canRead(): Boolean = index < content.size
        fun peek(): String = content[index]
        fun read(): String = content[index++]
        fun skip() = index++
        fun reset() {
            index = 0
        }

        val isTitle: Boolean get() = this.canRead() && !this.peek().startsWith(" ")
    }

    @Subscription
    private fun itemChangeEvent(event: InventoryChangeEvent) {
        if (!enabled) return
        if (!event.title.endsWith("Enchantment Guide")) return
        if (!event.isInMainPart) return
        if (event.item !in Items.ENCHANTED_BOOK) return

        val lore = LoreReader(event.item.getRawLore())
        while (lore.canRead() && lore.peek() != "") lore.skip()
        lore.skip()

        val map: MutableMap<String, List<String>> = mutableMapOf()

        while (lore.canRead()) {
            if (!lore.isTitle) lore.skip()
            val title = lore.read()
            val list = mutableListOf<String>()
            while (lore.canRead() && lore.peek().startsWith(" - ")) {
                list.add(lore.read())
            }
            map[title] = list
            while (lore.canRead() && lore.peek().isBlank()) lore.skip()
        }

        val name = event.item.cleanName.substringBeforeLast(" ")
        val maxLevel = event.item.cleanName.substringAfterLast(" ").trim().toInt()
        val sources = parseSources(map.getOrDefault("Sources:", map.getOrDefault("Source:", emptyList())))

        val minLevel = sources.minOf { it.min }

        val enchantId = RepoAPI.enchantments()?.enchantments()?.toList()?.find { it.second.name == name }?.first ?: run {
            Text.of("Enchant without Id found: ${event.item.cleanName}").sendWithPrefix()
            return
        }

        enchantments.add(
            EnchantmentRepoData.ParsedEnchantmentData(
                enchantId,
                name,
                minLevel,
                maxLevelOverwrites[name] ?: maxLevel,
                //? if < 27.1
               itemMaxLevelOverwrites[name] ?: emptyMap(),
                event.item.getRawLore().contains("You can only have 1 Ultimate"),
                sources,
                map.getOrDefault("Conflicts:", emptyList()).removeListElements(),
                map.getOrDefault("Applied To:", emptyList()).removeListElements(),
                map.getOrDefault("Requirements:", emptyList()).removeListElements().map(::PassthroughRequirement),
                itemMaxLevelOverwrites[name]?.map { (key, value) -> EnchantmentRepoData.OverrideInstance.Specific(key, value) } ?: emptyList()
            ),
        )
    }

    private fun List<String>.removeListElements() = this.map { it.removePrefix(" -").trim() }

    private val sourceRegex = Regex(" - (?<name>.*?) \\((?:(?<min>[IVX]+)-)?(?<max>[IVX]+)\\)")
    private fun parseSources(sources: List<String>): MutableList<EnchantmentRepoData.EnchantmentSource> = buildList {
        sources.forEach {
            val match = sourceRegex.matchEntire(it) ?: return@forEach
            val name = match.groups["name"]!!.value
            val max = match.groups["max"]!!.value.parseRomanOrArabic()
            val min = match.groups["min"]?.value?.parseRomanOrArabic() ?: max
            add(EnchantmentRepoData.EnchantmentSource(name, min, max))
        }
    }.toMutableList()

    @Subscription
    internal fun commandRegisterEvent(event: MeowddingLibRegisterCommandsEvent) {
        event.registerWithCallback("dev serialize_enchantments") {
            Text.of("Click to copy max enchantments!") {
                onClick { McClient.clipboard = enchantments.toJson(CodecUtils.mutableSet(MeowddingLibCodecs.getCodec())).toPrettyString() }
            }.send()
        }
    }

}
