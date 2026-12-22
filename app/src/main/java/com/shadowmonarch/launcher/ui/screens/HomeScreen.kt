package com.shadowmonarch.launcher.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowmonarch.launcher.domain.UsernameValidator
import com.shadowmonarch.launcher.ui.LauncherUiState
import com.shadowmonarch.launcher.ui.theme.CardBlack
import com.shadowmonarch.launcher.ui.theme.DeepViolet
import com.shadowmonarch.launcher.ui.theme.ElectricViolet
import com.shadowmonarch.launcher.ui.theme.MidnightBlue
import com.shadowmonarch.launcher.ui.theme.MonarchPurple
import com.shadowmonarch.launcher.ui.theme.Obsidian

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun HomeScreen(
    state: LauncherUiState,
    onPlay: () -> Unit,
    onOpenSettings: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onVersionChange: (String) -> Unit,
    onRefreshVersions: () -> Unit,
    onNoticeDismiss: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onAddProfile: (String) -> Unit
) {
    var showProfileEditor by remember { mutableStateOf(false) }
    var addingProfile by remember { mutableStateOf(false) }
    var showVersionMenu by remember { mutableStateOf(false) }

    ShadowBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val wide = maxWidth >= 720.dp
            if (wide) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProfileAndPlayPanel(
                        state = state,
                        modifier = Modifier.weight(0.42f).fillMaxHeight(),
                        onPlay = onPlay,
                        onEditProfile = { showProfileEditor = true },
                        onSelectProfile = onSelectProfile,
                        onAddProfile = {
                            addingProfile = true
                            showProfileEditor = true
                        },
                        onOpenSettings = onOpenSettings,
                        onVersionMenu = { showVersionMenu = true }
                    )
                    LaunchSections(
                        modifier = Modifier.weight(0.58f).fillMaxHeight(),
                        onOpenSettings = onOpenSettings,
                        onOpenVersions = { showVersionMenu = true }
                    )
                }
            } else {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileAndPlayPanel(
                        state = state,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onPlay = onPlay,
                        onEditProfile = { showProfileEditor = true },
                        onSelectProfile = onSelectProfile,
                        onAddProfile = {
                            addingProfile = true
                            showProfileEditor = true
                        },
                        onOpenSettings = onOpenSettings,
                        onVersionMenu = { showVersionMenu = true }
                    )
                    LaunchSections(
                        modifier = Modifier.weight(0.9f).fillMaxWidth(),
                        onOpenSettings = onOpenSettings,
                        onOpenVersions = { showVersionMenu = true }
                    )
                }
            }
        }

        if (showProfileEditor) {
            ProfileEditorDialog(
                nickname = state.settings.nickname,
                error = state.nicknameError,
                isNewProfile = addingProfile,
                existingProfileNames = state.profiles.map { it.nickname },
                onDismiss = { showProfileEditor = false },
                onSave = {
                    if (addingProfile) onAddProfile(it) else onNicknameChange(it)
                    showProfileEditor = false
                }
            )
        }

        if (showVersionMenu) {
            AlertDialog(
                onDismissRequest = { showVersionMenu = false },
                title = { Text("Minecraft versions") },
                text = {
                    Column(Modifier.fillMaxWidth()) {
                        Text("Official Mojang releases and snapshots. Selecting a version saves it only; game files are not installed.")
                        Spacer(Modifier.height(8.dp))
                        when {
                            state.isLoadingVersions -> Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Loading official catalog…")
                            }
                            state.versionCatalogError != null -> Column {
                                Text(state.versionCatalogError, color = MaterialTheme.colorScheme.error)
                                TextButton(onClick = onRefreshVersions) { Text("RETRY") }
                            }
                            state.availableVersions.isEmpty() -> Text("No release or snapshot versions are available.")
                            else -> LazyColumn(Modifier.heightIn(max = 320.dp)) {
                                items(state.availableVersions, key = { it.id }) { version ->
                                    TextButton(
                                        onClick = {
                                            onVersionChange(version.id)
                                            showVersionMenu = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.fillMaxWidth()) {
                                            Text(version.id, fontWeight = FontWeight.Bold)
                                            Text(
                                                version.type.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricViolet
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showVersionMenu = false }) { Text("CLOSE") } }
            )
        }
    }

    if (state.notice != null) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Launch unavailable") },
            text = { Text(state.notice) },
            confirmButton = { TextButton(onClick = onNoticeDismiss) { Text("OK") } }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ProfileAndPlayPanel(
    state: LauncherUiState,
    modifier: Modifier,
    onPlay: () -> Unit,
    onEditProfile: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onAddProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onVersionMenu: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = CardBlack,
        border = BorderStroke(1.dp, Color(0x556F56A7))
    ) {
        var profileMenu by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(58.dp).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(ElectricViolet, MonarchPurple, Obsidian)))
                        .border(2.dp, ElectricViolet, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.settings.nickname.take(2).uppercase(), fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("OFFLINE PROFILE", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                    Box {
                        TextButton(onClick = { profileMenu = true }, contentPadding = PaddingValues(0.dp)) {
                            Text(state.settings.nickname, style = MaterialTheme.typography.titleLarge)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select profile")
                        }
                        DropdownMenu(
                            expanded = profileMenu,
                            onDismissRequest = { profileMenu = false }
                        ) {
                            state.profiles.forEach { profile ->
                                DropdownMenuItem(
                                    text = { Text(profile.nickname) },
                                    onClick = {
                                        onSelectProfile(profile.id)
                                        profileMenu = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Add offline profile") },
                                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                                onClick = {
                                    profileMenu = false
                                    onAddProfile()
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = onEditProfile) {
                    Icon(Icons.Default.Build, contentDescription = "Edit profile")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SELECTED VERSION", style = MaterialTheme.typography.labelSmall, color = Color(0xFFAFA0CA))
                Card(
                    onClick = onVersionMenu,
                    colors = CardDefaults.cardColors(containerColor = Color(0x251D1732)),
                    border = BorderStroke(1.dp, Color(0x556F56A7))
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = ElectricViolet)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = state.settings.selectedVersion,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("CATALOG", color = ElectricViolet, fontSize = 11.sp)
                    }
                }
            }

            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("RAM allocation", style = MaterialTheme.typography.labelMedium)
                    Text("${state.settings.ramMb / 1024f} GB", color = ElectricViolet)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.settings.ramMb / 3072f },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                    color = MonarchPurple,
                    trackColor = Color(0xFF252036)
                )
                Text(
                    "Safe range for 4 GB devices: 1–2 GB",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9F96B2)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onPlay,
                    modifier = Modifier.weight(1f).height(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MonarchPurple)
                ) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("PLAY", fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("RUNTIME PENDING", fontSize = 9.sp)
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(64.dp).border(1.dp, ElectricViolet, RoundedCornerShape(18.dp))
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = ElectricViolet)
                }
            }
        }
    }
}

private data class Shortcut(val title: String, val subtitle: String, val icon: ImageVector)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun LaunchSections(
    modifier: Modifier,
    onOpenSettings: () -> Unit,
    onOpenVersions: () -> Unit
) {
    val shortcuts = listOf(
        Shortcut("Versions", "Official catalog", Icons.Default.Storage),
        Shortcut("Mods", "Stage 5", Icons.Default.Extension),
        Shortcut("Resource Packs", "Stage 5", Icons.Default.Gamepad),
        Shortcut("Shaders", "Renderer pending", Icons.Default.SportsEsports),
        Shortcut("HUD & Controls", "Stage 6", Icons.Default.Build),
        Shortcut("Settings", "Available", Icons.Default.Settings)
    )

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("SHADOW MONARCH", style = MaterialTheme.typography.headlineLarge)
                Text("LAUNCHER", style = MaterialTheme.typography.titleLarge, color = ElectricViolet)
            }
            Text("ONLINE: OFFLINE MODE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9F96B2))
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(shortcuts) { shortcut ->
                Card(
                    onClick = {
                        when (shortcut.title) {
                            "Versions" -> onOpenVersions()
                            "Settings" -> onOpenSettings()
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = CardBlack),
                    border = BorderStroke(1.dp, Color(0x3D6F56A7)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().height(92.dp).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(shortcut.icon, contentDescription = null, tint = ElectricViolet)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(shortcut.title, fontWeight = FontWeight.Bold)
                            Text(shortcut.subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFAFA0CA))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileEditorDialog(
    nickname: String,
    error: String?,
    isNewProfile: Boolean,
    existingProfileNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember(nickname, isNewProfile) {
        mutableStateOf(if (isNewProfile) "" else nickname)
    }
    var localError by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNewProfile) "Add offline profile" else "Offline player profile") },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Minecraft Java username") },
                isError = localError != null || error != null,
                supportingText = {
                    (localError ?: error)?.let { Text(it) }
                }
            )
        },
        confirmButton = {
            TextButton(onClick = {
                localError = UsernameValidator.validate(draft)
                    ?: if (isNewProfile && existingProfileNames.any { it.equals(draft.trim(), ignoreCase = true) }) {
                        "A profile with this name already exists."
                    } else {
                        null
                    }
                if (localError == null) onSave(draft.trim())
            }) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } }
    )
}

@Composable
private fun ShadowBackground(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "shadow")
    val glow by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800), RepeatMode.Reverse),
        label = "glow"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightBlue, DeepViolet, Obsidian)
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x55A78BFA).copy(alpha = glow), Color.Transparent),
                    radius = 760f
                )
            )
    ) {
        content()
    }
}
