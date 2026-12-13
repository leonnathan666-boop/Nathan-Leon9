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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.StageCyan
import com.example.ui.theme.StudioSlate

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("about_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = StudioSlate,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ChamGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = ChamGoldContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "LEON NATHAN MUSIC • v0.3.0 / 0.1.0 ALPHA",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChamGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "LEON NATHAN KARAOKE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispLight
                    )
                    Text(
                        text = "Nhà phát triển: LEON NATHAN • Mở trực tiếp, không yêu cầu đăng nhập",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StageCyan
                    )
                    Text(
                        text = "Phần mềm biên tập và sản xuất video Karaoke chuyên nghiệp, hỗ trợ Timeline đa lớp, Media & Audio, Smart Lyrics và bảng chữ cái Chăm Akhar Thrah.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CrispLight.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            Surface(
                color = ElevatedConsole,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = CoralPulse,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Chế độ Cục bộ & Smart Lyrics AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispLight
                        )
                        Text(
                            text = "Không yêu cầu đăng nhập Google/Facebook: toàn bộ dự án, lời bài hát và timeline được lưu trực tiếp trên thiết bị. Smart Lyrics AI đang chạy ở chế độ mẫu minh họa cục bộ (bật Firebase AI Logic nếu muốn kết nối Gemini trực tiếp).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Ghi chú phát hành & Tính năng chính",
                style = MaterialTheme.typography.titleLarge,
                color = CrispLight
            )
        }

        item {
            ReleaseFeatureCard(
                icon = Icons.Default.Mic,
                title = "Biên tập Karaoke",
                bullets = listOf(
                    "Nhập, chỉnh sửa lời bài hát song ngữ Chăm – Việt.",
                    "Đồng bộ lời bài hát theo nhạc với chế độ Chạm đồng bộ (Tap-to-Sync).",
                    "Tạo hiệu ứng quét chữ Karaoke theo thời gian thực và đổi hình nền sân khấu."
                )
            )
        }

        item {
            ReleaseFeatureCard(
                icon = Icons.Default.Layers,
                title = "Timeline đa lớp chuyên nghiệp",
                bullets = listOf(
                    "Quản lý 4 lớp: Âm thanh, Lời Karaoke, Hình nền, Hiệu ứng chữ.",
                    "Tinh chỉnh mốc thời gian bắt đầu / kết thúc với độ chính xác 0.2 giây.",
                    "Bật/tắt tiếng, ẩn/hiện và khóa từng lớp ngay trên thanh Timeline."
                )
            )
        }

        item {
            ReleaseFeatureCard(
                icon = Icons.Default.Translate,
                title = "Hỗ trợ ngôn ngữ Chăm (Akhar Thrah)",
                bullets = listOf(
                    "Tích hợp bảng chữ cái tiếng Chăm và bàn phím ảo Akhar Thrah.",
                    "Đóng gói sẵn phông Noto Sans Cham đảm bảo hiển thị sắc nét.",
                    "Hỗ trợ phụ đề song ngữ Chăm – Việt trực tiếp trên sân khấu."
                )
            )
        }

        item {
            ReleaseFeatureCard(
                icon = Icons.Default.AutoAwesome,
                title = "Định hướng phát triển tiếp theo",
                bullets = listOf(
                    "Hoàn thiện tách giọng hát và xử lý âm thanh bằng AI.",
                    "Xuất video Karaoke chất lượng cao (MP4) và tệp phụ đề LRC.",
                    "Hoàn thiện đăng nhập Google & liên kết tài khoản cá nhân."
                )
            )
        }

        item {
            Surface(
                color = StudioSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LEON NATHAN KARAOKE – Sáng tạo âm nhạc, kết nối văn hóa.",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldGlow
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "© 2026 LEON NATHAN. All Rights Reserved.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun ReleaseFeatureCard(
    icon: ImageVector,
    title: String,
    bullets: List<String>
) {
    Surface(
        color = StudioSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ConsoleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = ChamGold, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = CrispLight)
            }
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )
            }
        }
    }
}
