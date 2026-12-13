package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChamAlphabetCatalog
import com.example.data.model.ChamGlyphCategory
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NotoSansChamFontFamily
import com.example.ui.theme.ObsidianVoid

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChamKeyboardPad(
    onInsertGlyph: (String) -> Unit,
    onBackspace: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ChamGlyphCategory.CONSONANTS) }

    val glyphs = when (selectedCategory) {
        ChamGlyphCategory.CONSONANTS -> ChamAlphabetCatalog.consonants
        ChamGlyphCategory.VOWELS -> ChamAlphabetCatalog.vowels
        ChamGlyphCategory.FINALS_NUMBERS -> ChamAlphabetCatalog.finalsAndNumbers
        ChamGlyphCategory.PHRASES -> ChamAlphabetCatalog.samplePhrases
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cham_keyboard_pad")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChamGlyphCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.title, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChamGoldContainer,
                        selectedLabelColor = ChamGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            glyphs.forEach { item ->
                Surface(
                    onClick = { onInsertGlyph(item.glyph) },
                    color = ElevatedConsole,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ConsoleBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .widthIn(min = if (selectedCategory == ChamGlyphCategory.PHRASES) 140.dp else 54.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = item.glyph,
                            fontFamily = NotoSansChamFontFamily,
                            fontSize = if (selectedCategory == ChamGlyphCategory.PHRASES) 18.sp else 22.sp,
                            color = ChamGold
                        )
                        Text(
                            text = item.latin,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                }
            }

            Surface(
                onClick = { onInsertGlyph(" ") },
                color = ObsidianVoid,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = "Khoảng trắng",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispLight,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }

            if (onBackspace != null) {
                Surface(
                    onClick = onBackspace,
                    color = ObsidianVoid,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ConsoleBorder),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "⌫ Xóa",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChamGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}
