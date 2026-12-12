package com.example.model

enum class ReelMusicCategory(val id: String, val label: String, val emoji: String) {
    SILENT("silent", "Silent", "🔇"),
    DEVOTIONAL("devotional", "Devotional (भक्ति)", "🪔"),
    CELEBRATORY("celebratory", "Celebratory (उत्सव)", "🎉"),
    CUSTOM("custom", "My Audio", "🎵")
}

enum class ReelMusicTrack(
    val id: String,
    val label: String,
    val subtitle: String,
    val emoji: String,
    val category: ReelMusicCategory
) {
    NONE(
        id = "none",
        label = "No Music",
        subtitle = "Silent Video",
        emoji = "🔇",
        category = ReelMusicCategory.SILENT
    ),
    AARTI_BELLS(
        id = "aarti_bells",
        label = "Temple Aarti & Bells",
        subtitle = "Devotional Ghanti & Shankh",
        emoji = "🔔",
        category = ReelMusicCategory.DEVOTIONAL
    ),
    BHAJAN_TANPURA(
        id = "bhajan_tanpura",
        label = "Bhajan Tanpura",
        subtitle = "Peaceful Bhakti Drone",
        emoji = "🪔",
        category = ReelMusicCategory.DEVOTIONAL
    ),
    DEVOTIONAL_BANSURI(
        id = "devotional_bansuri",
        label = "Bansuri Morning",
        subtitle = "Raag Bhupali Flute",
        emoji = "🪈",
        category = ReelMusicCategory.DEVOTIONAL
    ),
    UTSAV_SHEHNAI(
        id = "utsav_shehnai",
        label = "Utsav Shehnai",
        subtitle = "Diwali & Festival Celebration",
        emoji = "🎺",
        category = ReelMusicCategory.CELEBRATORY
    ),
    SHUBH_VIVAH_BEAT(
        id = "shubh_vivah_beat",
        label = "Shubh Vivah Dhol",
        subtitle = "Wedding & Sangeet Beat",
        emoji = "🥁",
        category = ReelMusicCategory.CELEBRATORY
    ),
    CELEBRATION_JOY(
        id = "celebration_joy",
        label = "Happy Celebration",
        subtitle = "Birthday, Offer & Party Joy",
        emoji = "🎉",
        category = ReelMusicCategory.CELEBRATORY
    ),
    CUSTOM_AUDIO(
        id = "custom_audio",
        label = "Custom Audio File",
        subtitle = "Pick MP3 / M4A from Phone",
        emoji = "🎵",
        category = ReelMusicCategory.CUSTOM
    );

    companion object {
        fun fromId(id: String?): ReelMusicTrack =
            entries.firstOrNull { it.id == id } ?: NONE

        val devotionalTracks: List<ReelMusicTrack>
            get() = entries.filter { it.category == ReelMusicCategory.DEVOTIONAL }

        val celebratoryTracks: List<ReelMusicTrack>
            get() = entries.filter { it.category == ReelMusicCategory.CELEBRATORY }
    }
}

enum class VoiceOverMode(
    val id: String,
    val label: String,
    val hindiLabel: String,
    val emoji: String
) {
    NONE("none", "No Voice", "वॉइस-ओवर नहीं", "🚫"),
    AI_SPOKEN_GREETING("tts", "Auto Voice Greeting", "ऑटो बोलकर बधाई (AI वॉइस)", "🗣️"),
    MIC_RECORDING("mic", "Record My Voice", "माइक से अपनी आवाज़ रिकॉर्ड करें", "🎙️"),
    CUSTOM_VOICE_FILE("file", "Pick Voice Clip", "फ़ोन से आवाज़ फ़ाइल चुनें", "📁");

    companion object {
        fun fromId(id: String?): VoiceOverMode =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class ParticleDensity(
    val id: String,
    val label: String,
    val multiplier: Float,
    val emoji: String
) {
    GENTLE("gentle", "Gentle", 0.65f, "✨"),
    FESTIVE("festive", "Festive", 1.0f, "🎆"),
    GRAND("grand", "Grand Glow", 1.45f, "🌟");

    companion object {
        fun fromId(id: String?): ParticleDensity =
            entries.firstOrNull { it.id == id } ?: FESTIVE
    }
}
