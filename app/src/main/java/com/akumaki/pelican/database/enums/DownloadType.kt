package com.akumaki.pelican.database.enums

enum class DownloadType {
    auto, audio, video, command;

    companion object {
        /** Case-insensitive lookup that returns null for a missing or unknown name. */
        fun fromName(name: String?): DownloadType? {
            val trimmed = name?.trim().orEmpty()
            if (trimmed.isEmpty()) return null
            return entries.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        }
    }
}
