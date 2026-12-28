package me.owdding.lib.utils.codecs

import com.google.gson.JsonPrimitive
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.JsonOps
import me.owdding.ktcodecs.IncludedCodec
import me.owdding.lib.repo.EnchantmentRepoData
import tech.thatgravyboat.skyblockapi.api.data.SkyBlockCategory
import tech.thatgravyboat.skyblockapi.api.remote.api.SkyBlockId

@Suppress("WHEN_SUBJECT_CAN_BE_NULL_IN_JAVA")
internal object EnchantmentOverrideCodec : Codec<List<EnchantmentRepoData.OverrideInstance>> {
    @IncludedCodec(named = "enchantment_override_list")
    val CODEC: Codec<List<EnchantmentRepoData.OverrideInstance>> = this

    override fun <T> encode(
        input: List<EnchantmentRepoData.OverrideInstance>,
        ops: DynamicOps<T>,
        prefix: T,
    ): DataResult<T> {

        val map = mutableMapOf<T, T>()
        input.forEach {
            when (it) {
                is Specific -> {
                    map[ops.createString(it.id.id)] = ops.createInt(it.level)
                }
                is Tag -> {
                    map[ops.createString("#${it.category.name.lowercase()}")] = ops.createInt(it.level)
                }
            }
        }

        return DataResult.success(ops.createMap(map))
    }

    override fun <T> decode(
        ops: DynamicOps<T>,
        input: T,
    ): DataResult<Pair<List<EnchantmentRepoData.OverrideInstance>, T>> {
        fun <A, B> DataResult.Error<A>.mapError(): DataResult<B> = this.flatMap { DataResult.error<B> { "" } }

        val map = ops.getMap(input).let {
            when (it) {
                is DataResult.Error -> return it.mapError()
                is Success -> it.value()
            }
        }

        val list = mutableListOf<EnchantmentRepoData.OverrideInstance>()

        for (pair: Pair<T, T> in map.entries()) {
            val key = ops.getStringValue(pair.first).let {
                when (it) {
                    is DataResult.Error -> return it.mapError()
                    is Success -> it.value()
                }
            }
            val value = ops.getNumberValue(pair.second).let {
                when (it) {
                    is DataResult.Error -> return it.mapError()
                    is Success -> it.value()
                }
            }.toInt()

            when {
                key.startsWith("#") -> {
                    list.add(EnchantmentRepoData.OverrideInstance.Tag(SkyBlockCategory.create(key.removePrefix("#")), value))
                }
                else -> {
                    val id = SkyBlockId.CODEC.parse(JsonOps.INSTANCE, JsonPrimitive(key)).let {
                        when (it) {
                            is DataResult.Error -> return it.mapError()
                            is Success -> it.value()
                        }
                    }
                    list.add(EnchantmentRepoData.OverrideInstance.Specific(id, value))
                }
            }
        }

        return DataResult.success(Pair.of(list.toList(), input))
    }
}
