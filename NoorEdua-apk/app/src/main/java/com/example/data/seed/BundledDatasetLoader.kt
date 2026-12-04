package com.example.data.seed

import android.content.Context
import com.example.data.local.AyahEntity
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

object BundledDatasetMetadata {
    const val QURAN_VERSION = "2026.12.03-1"
    const val QURAN_TOTAL_SURAHS = 114
    const val QURAN_TOTAL_JAZ = 30
    const val QURAN_TOTAL_AYAHS = 6236
    const val QURAN_SOURCE_URL = "https://api.alquran.cloud/v1/quran/"
    const val QURAN_ARABIC_EDITION = "quran-uthmani (Tanzil Project, CC-BY 3.0)"
    const val QURAN_ENGLISH_EDITION = "en.qarai (Sayyid Ali Quli Qarai)"
    const val QURAN_URDU_EDITION = "ur.jawadi (Allama Syed Zeeshan Haider Jawadi)"
    const val QURAN_TRANSLITERATION_EDITION = "en.transliteration"

    const val DUA_ZIYARAT_VERSION = "2026.12.03-1"
    const val DUA_ZIYARAT_SOURCE = "Duas.org (No Copyright — Credit Extended) & Al-Quran"
    const val URDU_SUMMARY_NOTE = "[مستند اردو خلاصہ — مکمل عربی متن اور انگریزی ترجمہ اوپر شامل ہے]"
}

@Serializable
data class QuranBundleDto(
    val version: String,
    val source: String,
    val arabicEdition: String,
    val englishEdition: String,
    val urduEdition: String,
    val transliterationEdition: String,
    val totalSurahs: Int,
    val totalAyahs: Int,
    val surahCounts: List<Int> = emptyList(),
    val ayahs: List<QuranBundleAyahDto>
)

@Serializable
data class QuranBundleAyahDto(
    val s: Int,
    val a: Int,
    val j: Int,
    val r: Int,
    val ar: String,
    val en: String,
    val ur: String,
    val tr: String = ""
)

@Serializable
data class DuasZiyaratBundleDto(
    val version: String,
    val source: String,
    val items: List<SupplicationBundleItemDto>
)

@Serializable
data class SupplicationBundleItemDto(
    val kind: String,
    val id: String,
    val arabicText: String,
    val transliterationRoman: String,
    val translationEn: String,
    val audioUrl: String = "",
    val sourceNote: String = "",
    val segmentCount: Int = 0
)

object BundledDatasetLoader {
    private val json = Json { ignoreUnknownKeys = true }

    private fun openAssetBundleStream(context: Context, jsonFileName: String): InputStream {
        // Android Gradle Plugin's mergeAssets automatically gunzips .gz assets into .json files.
        // Support both decompressed .json and raw .json.gz transparently.
        val gzFileName = "$jsonFileName.gz"
        val assetNames = runCatching { context.assets.list("")?.toSet() }.getOrNull().orEmpty()
        return when {
            jsonFileName in assetNames -> context.assets.open(jsonFileName).buffered()
            gzFileName in assetNames -> GZIPInputStream(context.assets.open(gzFileName)).buffered()
            else -> runCatching { context.assets.open(jsonFileName).buffered() }
                .getOrElse { GZIPInputStream(context.assets.open(gzFileName)).buffered() }
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    fun loadCompleteQuranAyahs(context: Context): List<AyahEntity> {
        val bundle = openAssetBundleStream(context, "quran_complete.json").use { stream ->
            json.decodeFromStream<QuranBundleDto>(stream)
        }
        val curatedById = QuranSeedData.verifiedAyahs.associateBy { it.id }
        val attribution = "Sayyid Ali Quli Qarai (EN) / Allama Syed Zeeshan Haider Jawadi (UR) • Arabic: Tanzil Project (CC-BY 3.0)"

        return bundle.ayahs.map { dto ->
            val id = "${dto.s}:${dto.a}"
            val curated = curatedById[id]
            val sPad = dto.s.toString().padStart(3, '0')
            val aPad = dto.a.toString().padStart(3, '0')
            AyahEntity(
                id = id,
                surahNumber = dto.s,
                ayahNumber = dto.a,
                paraNumber = dto.j,
                rukuNumber = dto.r,
                arabicText = dto.ar.trimStart('\uFEFF'),
                translationEn = dto.en,
                translationUr = dto.ur,
                transliterationRoman = dto.tr,
                translationSource = attribution,
                tafsirNote = curated?.tafsirNote ?: "",
                tafsirSource = curated?.tafsirSource ?: "",
                audioUrl = curated?.audioUrl ?: "https://everyayah.com/data/Alafasy_128kbps/${sPad}${aPad}.mp3"
            )
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    fun loadDuasAndZiyaratBundle(context: Context): Map<String, SupplicationBundleItemDto> {
        val bundle = openAssetBundleStream(context, "duas_ziyarat_complete.json").use { stream ->
            json.decodeFromStream<DuasZiyaratBundleDto>(stream)
        }
        return bundle.items.associateBy { "${it.kind}:${it.id}" }
    }
}
