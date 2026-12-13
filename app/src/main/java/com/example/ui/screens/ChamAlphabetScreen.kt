package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ChamKeyboardPad
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NotoSansChamFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StageCyan
import com.example.ui.theme.StudioSlate

@Composable
fun ChamAlphabetScreen(
    sandboxText: String,
    hasActiveProject: Boolean,
    onSandboxChange: (String) -> Unit,
    onAppendGlyph: (String) -> Unit,
    onInsertIntoProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("cham_alphabet_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Bảng chữ cái Chăm (Akhar Thrah)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChamGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Soạn thảo trực tiếp ký tự Unicode Chăm cho lời bài hát Karaoke, sao chép hoặc chèn ngay vào Timeline dự án.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }

        item {
            Surface(
                color = StudioSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Trình soạn thảo chữ Chăm",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispLight
                    )

                    OutlinedTextField(
                        value = sandboxText,
                        onValueChange = {
                            copiedNotice = false
                            onSandboxChange(it)
                        },
                        textStyle = TextStyle(
                            fontFamily = NotoSansChamFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 34.sp,
                            color = ChamGold
                        ),
                        placeholder = { Text("Chạm vào các phím chữ Chăm bên dưới...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cham_sandbox_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(sandboxText))
                                copiedNotice = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (copiedNotice) "Đã sao chép!" else "Sao chép")
                        }

                        Button(
                            onClick = onInsertIntoProject,
                            enabled = hasActiveProject && sandboxText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChamGold,
                                contentColor = ObsidianVoid
                            ),
                            modifier = Modifier
                                .weight(1.25f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chèn vào bài hát", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (copiedNotice) {
                        Text(
                            text = "Đã sao chép chuỗi chữ Chăm vào khay nhớ tạm.",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGlow
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = StudioSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Bàn phím Akhar Thrah",
                        style = MaterialTheme.typography.titleMedium,
                        color = StageCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ChamKeyboardPad(
                        onInsertGlyph = {
                            copiedNotice = false
                            onAppendGlyph(it)
                        },
                        onBackspace = {
                            if (sandboxText.isNotEmpty()) {
                                val lastCp = sandboxText.codePointBefore(sandboxText.length)
                                val charCount = Character.charCount(lastCp)
                                onSandboxChange(sandboxText.dropLast(charCount))
                            }
                        }
                    )
                }
            }
        }

        item {
            Surface(
                color = ElevatedConsole,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Hướng dẫn ghép vần Karaoke tiếng Chăm",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispLight
                    )
                    Text(
                        text = "• Chọn Phụ âm (Akhar Mâ) trước, sau đó chạm Nguyên âm / Dấu (Akhar Sra) và Âm cuối để tạo âm tiết hoàn chỉnh.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                    Text(
                        text = "• Ứng dụng đóng gói sẵn phông Noto Sans Cham nên chữ Chăm hiển thị rõ nét cả trong trình biên tập lẫn màn hình sân khấu Karaoke.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}
