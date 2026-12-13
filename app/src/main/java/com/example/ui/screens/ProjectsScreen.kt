package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.KaraokeLanguage
import com.example.data.model.ProjectSummary
import com.example.ui.components.formatTimecode
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StageCyan
import com.example.ui.theme.StageCyanContainer
import com.example.ui.theme.StudioSlate

@Composable
fun ProjectsScreen(
    projects: List<ProjectSummary>,
    activeProjectId: Long?,
    onOpenProject: (Long) -> Unit,
    onCreateProject: (String, String, KaraokeLanguage) -> Unit,
    onDeleteProject: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        BackHandler { showCreateDialog = false }
        CreateProjectDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, artist, language ->
                showCreateDialog = false
                onCreateProject(title, artist, language)
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("projects_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                color = StudioSlate,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_hero),
                        contentDescription = "Banner phòng thu Leon Nathan Karaoke",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.42f),
                                        ObsidianVoid.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = ChamGoldContainer.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ChamGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "0.1.0 – ALPHA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChamGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = StageCyanContainer.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "CHĂM • VIỆT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StageCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "LEON NATHAN KARAOKE",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrispLight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Biên tập Karaoke đa lớp, đồng bộ lời bài hát và chữ Chăm Akhar Thrah.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChamGold,
                                    contentColor = ObsidianVoid
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("create_project_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tạo dự án mới", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Local Mode Status Pill
        item {
            Surface(
                color = ElevatedConsole,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = StageCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.cloud_firebase_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }
            }
        }

        // Projects Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dự án của bạn (${projects.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrispLight
                )
            }
        }

        if (projects.isEmpty()) {
            item {
                Surface(
                    color = StudioSlate,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ConsoleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryMusic,
                            contentDescription = null,
                            tint = ChamGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa có dự án Karaoke nào",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Nhấn 'Tạo dự án mới' để bắt đầu biên tập lời bài hát tiếng Chăm hoặc tiếng Việt.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
        } else {
            items(projects, key = { it.project.id }) { summary ->
                val project = summary.project
                val isActive = project.id == activeProjectId
                val language = KaraokeLanguage.entries.firstOrNull { it.name == project.language }
                    ?: KaraokeLanguage.CHAM_VIET

                Surface(
                    color = if (isActive) ElevatedConsole else StudioSlate,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = if (isActive) ChamGold else ConsoleBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenProject(project.id) }
                        .testTag("project_card_${project.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = ChamGoldContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = language.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChamGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (isActive) {
                                    Text(
                                        text = "Đang mở",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StageCyan
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = project.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${summary.lineCount} câu lời • ${summary.layerCount} lớp • ${formatTimecode(project.durationMs, includeTenths = false)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = StageCyan
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onDeleteProject(project.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Xóa dự án ${project.title}",
                                    tint = CoralPulse.copy(alpha = 0.85f)
                                )
                            }
                            Surface(
                                onClick = { onOpenProject(project.id) },
                                color = ChamGold,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Box(
                                    modifier = Modifier.padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Mở trình biên tập cho ${project.title}",
                                        tint = ObsidianVoid
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, KaraokeLanguage) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("Leon Nathan Studio") }
    var selectedLanguage by remember { mutableStateOf(KaraokeLanguage.CHAM_VIET) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSlate,
        title = {
            Text("Tạo dự án Karaoke mới", style = MaterialTheme.typography.titleLarge, color = CrispLight)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên bài hát") },
                    placeholder = { Text("Ví dụ: Đêm Hội Kate") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Ca sĩ / Nhà sản xuất") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Ngôn ngữ lời bài hát",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChamGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KaraokeLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChamGoldContainer,
                                selectedLabelColor = ChamGold
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, artist, selectedLanguage) },
                colors = ButtonDefaults.buttonColors(containerColor = ChamGold, contentColor = ObsidianVoid)
            ) {
                Text("Tạo & Mở Studio", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = MutedSlate)
            }
        }
    )
}
