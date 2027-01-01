package com.music.ochord

import com.music.ochord.data.model.ShelfItem
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class GuestRelease(
    val id: String,
    val title: String,
    val subtitle: String,
    val thumbnail: String?,
    val playlist: Boolean,
) {
    fun card() = ShelfItem(title, subtitle, thumbnail, null, id)
    fun matches(other: String) = id.removePrefix("VL") == other.removePrefix("VL")

    fun update(entries: List<GuestRelease>, save: Boolean): List<GuestRelease> {
        val rest = entries.filterNot { matches(it.id) }
        return if (save) listOf(this) + rest else rest
    }

    companion object {
        fun decode(data: String?): List<GuestRelease> =
            runCatching { Json.decodeFromString<List<GuestRelease>>(data ?: "[]") }.getOrDefault(emptyList())
        fun encode(entries: List<GuestRelease>) = Json.encodeToString(entries)
    }
}
