package com.example.data.model

data class ChamGlyph(
    val glyph: String,
    val latin: String,
    val category: ChamGlyphCategory,
    val note: String = ""
)

enum class ChamGlyphCategory(val title: String) {
    CONSONANTS("Phụ âm (Akhar Mâ)"),
    VOWELS("Nguyên âm & Dấu (Sra)"),
    FINALS_NUMBERS("Âm cuối & Số Chăm"),
    PHRASES("Mẫu câu Karaoke")
}

object ChamAlphabetCatalog {
    val consonants = listOf(
        ChamGlyph("\uAA06", "ka", ChamGlyphCategory.CONSONANTS, "Phụ âm đầu K"),
        ChamGlyph("\uAA07", "kha", ChamGlyphCategory.CONSONANTS, "Kh bật hơi"),
        ChamGlyph("\uAA08", "ga", ChamGlyphCategory.CONSONANTS, "Phụ âm G"),
        ChamGlyph("\uAA0A", "ngâ", ChamGlyphCategory.CONSONANTS, "Ng mũi"),
        ChamGlyph("\uAA0B", "nga", ChamGlyphCategory.CONSONANTS, "Ng"),
        ChamGlyph("\uAA0C", "ca", ChamGlyphCategory.CONSONANTS, "Ch"),
        ChamGlyph("\uAA0E", "ja", ChamGlyphCategory.CONSONANTS, "J"),
        ChamGlyph("\uAA11", "nya", ChamGlyphCategory.CONSONANTS, "Nh"),
        ChamGlyph("\uAA13", "ta", ChamGlyphCategory.CONSONANTS, "T"),
        ChamGlyph("\uAA14", "tha", ChamGlyphCategory.CONSONANTS, "Th"),
        ChamGlyph("\uAA15", "da", ChamGlyphCategory.CONSONANTS, "Đ"),
        ChamGlyph("\uAA18", "na", ChamGlyphCategory.CONSONANTS, "N"),
        ChamGlyph("\uAA1A", "pa", ChamGlyphCategory.CONSONANTS, "P"),
        ChamGlyph("\uAA1C", "pha", ChamGlyphCategory.CONSONANTS, "Ph"),
        ChamGlyph("\uAA1D", "ba", ChamGlyphCategory.CONSONANTS, "B"),
        ChamGlyph("\uAA20", "ma", ChamGlyphCategory.CONSONANTS, "M"),
        ChamGlyph("\uAA22", "ya", ChamGlyphCategory.CONSONANTS, "Y / D"),
        ChamGlyph("\uAA23", "ra", ChamGlyphCategory.CONSONANTS, "R"),
        ChamGlyph("\uAA24", "la", ChamGlyphCategory.CONSONANTS, "L"),
        ChamGlyph("\uAA25", "wa", ChamGlyphCategory.CONSONANTS, "W / V"),
        ChamGlyph("\uAA26", "sa", ChamGlyphCategory.CONSONANTS, "S"),
        ChamGlyph("\uAA27", "ha", ChamGlyphCategory.CONSONANTS, "H")
    )

    val vowels = listOf(
        ChamGlyph("\uAA00", "a", ChamGlyphCategory.VOWELS, "Nguyên âm độc lập A"),
        ChamGlyph("\uAA01", "i", ChamGlyphCategory.VOWELS, "Nguyên âm độc lập I"),
        ChamGlyph("\uAA02", "u", ChamGlyphCategory.VOWELS, "Nguyên âm độc lập U"),
        ChamGlyph("\uAA03", "e", ChamGlyphCategory.VOWELS, "Nguyên âm độc lập E"),
        ChamGlyph("\uAA04", "ai", ChamGlyphCategory.VOWELS, "Nguyên âm độc lập Ai"),
        ChamGlyph("\uAA05", "o", ChamGlyphCategory.VOWELS, "Nguyên âm độc lập O"),
        ChamGlyph("\uAA29", "-aa", ChamGlyphCategory.VOWELS, "Dấu nguyên âm AA"),
        ChamGlyph("\uAA2A", "-i", ChamGlyphCategory.VOWELS, "Dấu nguyên âm I"),
        ChamGlyph("\uAA2B", "-ii", ChamGlyphCategory.VOWELS, "Dấu nguyên âm II"),
        ChamGlyph("\uAA2C", "-ei", ChamGlyphCategory.VOWELS, "Dấu nguyên âm EI"),
        ChamGlyph("\uAA2D", "-ai", ChamGlyphCategory.VOWELS, "Dấu nguyên âm AI"),
        ChamGlyph("\uAA2E", "-o", ChamGlyphCategory.VOWELS, "Dấu nguyên âm O"),
        ChamGlyph("\uAA2F", "-au", ChamGlyphCategory.VOWELS, "Dấu nguyên âm AU"),
        ChamGlyph("\uAA31", "-u", ChamGlyphCategory.VOWELS, "Dấu nguyên âm U"),
        ChamGlyph("\uAA33", "-ya", ChamGlyphCategory.VOWELS, "Âm đệm Y"),
        ChamGlyph("\uAA34", "-ra", ChamGlyphCategory.VOWELS, "Âm đệm R")
    )

    val finalsAndNumbers = listOf(
        ChamGlyph("\uAA40", "-k", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối K"),
        ChamGlyph("\uAA42", "-ng", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối Ng"),
        ChamGlyph("\uAA44", "-t", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối T"),
        ChamGlyph("\uAA45", "-n", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối N"),
        ChamGlyph("\uAA46", "-p", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối P"),
        ChamGlyph("\uAA49", "-r", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối R"),
        ChamGlyph("\uAA4A", "-l", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối L"),
        ChamGlyph("\uAA4B", "-s", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối S"),
        ChamGlyph("\uAA4C", "-m", ChamGlyphCategory.FINALS_NUMBERS, "Âm cuối M"),
        ChamGlyph("\uAA50", "0", ChamGlyphCategory.FINALS_NUMBERS, "Số 0"),
        ChamGlyph("\uAA51", "1", ChamGlyphCategory.FINALS_NUMBERS, "Số 1"),
        ChamGlyph("\uAA52", "2", ChamGlyphCategory.FINALS_NUMBERS, "Số 2"),
        ChamGlyph("\uAA53", "3", ChamGlyphCategory.FINALS_NUMBERS, "Số 3"),
        ChamGlyph("\uAA54", "4", ChamGlyphCategory.FINALS_NUMBERS, "Số 4"),
        ChamGlyph("\uAA55", "5", ChamGlyphCategory.FINALS_NUMBERS, "Số 5"),
        ChamGlyph("\uAA56", "6", ChamGlyphCategory.FINALS_NUMBERS, "Số 6"),
        ChamGlyph("\uAA57", "7", ChamGlyphCategory.FINALS_NUMBERS, "Số 7"),
        ChamGlyph("\uAA58", "8", ChamGlyphCategory.FINALS_NUMBERS, "Số 8"),
        ChamGlyph("\uAA59", "9", ChamGlyphCategory.FINALS_NUMBERS, "Số 9")
    )

    val samplePhrases = listOf(
        ChamGlyph("\uAA0E\uAA31\uAA20\uAA00 \uAA24\uAA2E\uAA45", "Jumuon", ChamGlyphCategory.PHRASES, "Giai điệu / Lời ca"),
        ChamGlyph("\uAA1A\uAA24\uAA2E\uAA08\uAA23 \uAA0C\uAA29\uAA4C", "Palei Cam", ChamGlyphCategory.PHRASES, "Làng Chăm thân yêu"),
        ChamGlyph("\uAA06\uAA29\uAA15\uAA29 \uAA26\uAA29\uAA49", "Kada Sar", ChamGlyphCategory.PHRASES, "Khúc hát trống Ginăng"),
        ChamGlyph("\uAA20\uAA2A\uAA18\uAA2E\uAA4C \uAA26\uAA29\uAA49", "Minom Sar", ChamGlyphCategory.PHRASES, "Lời hát giao duyên")
    )
}
