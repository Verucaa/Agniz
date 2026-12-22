package com.agniz.shared.backup

import com.agniz.shared.constants.ArtistNameAliasesJsonKey
import com.agniz.shared.settings.ArtistNameAliases
import com.agniz.shared.settings.PortableSetting
import com.agniz.shared.settings.PortableSettings
import com.agniz.shared.settings.SettingType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun PortableSettings?.withLegacyArtistNameAliases(serialized: String): PortableSettings {
    val aliases = ArtistNameAliases.deserialize(serialized)
    val settings = this ?: PortableSettings(entries = emptyList())
    return settings.copy(
        entries =
            settings.entries.filterNot { it.key == ArtistNameAliasesJsonKey } +
                PortableSetting(ArtistNameAliasesJsonKey, SettingType.STRING, Json.encodeToString(aliases)),
    )
}
