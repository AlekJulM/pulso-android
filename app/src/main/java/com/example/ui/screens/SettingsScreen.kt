package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PulsoEngine
import com.example.domain.PulsoThemeMode
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.PulsoBrandMark
import com.example.ui.components.PulsoCard
import com.example.ui.components.PulsoProgressBar
import com.example.ui.components.pulsoTextFieldColors
import com.example.ui.state.PulsoUiState
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle

@Composable
fun SettingsScreen(
    state: PulsoUiState,
    onSelectTheme: (PulsoThemeMode) -> Unit,
    onSaveProfile: (
        avatar: String,
        userName: String,
        workspaceName: String,
        tagline: String,
        stepGoal: Int,
        themeMode: PulsoThemeMode,
    ) -> String?,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val profile = state.data.profile
    val level = state.levelInfo

    val profileSignature = "${profile.avatar}|${profile.userName}|${profile.workspaceName}|${profile.tagline}|${profile.stepGoal}"
    var lastSyncedProfile by rememberSaveable { mutableStateOf(profileSignature) }
    var avatar by rememberSaveable { mutableStateOf(profile.avatar) }
    var userName by rememberSaveable { mutableStateOf(profile.userName) }
    var workspaceName by rememberSaveable { mutableStateOf(profile.workspaceName) }
    var tagline by rememberSaveable { mutableStateOf(profile.tagline) }
    var stepGoalText by rememberSaveable { mutableStateOf(profile.stepGoal.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(profileSignature) {
        if (profileSignature != lastSyncedProfile) {
            lastSyncedProfile = profileSignature
            avatar = profile.avatar
            userName = profile.userName
            workspaceName = profile.workspaceName
            tagline = profile.tagline
            stepGoalText = profile.stepGoal.toString()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EyebrowLabel("Tu espacio, a tu medida")
                Text(
                    text = buildAnnotatedString {
                        append("Personalizar")
                        withStyle(SpanStyle(color = colors.accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.text,
                )
                Text(
                    text = "Ajusta tu identidad, tema visual, meta de pasos y respaldos locales.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }
        }

        // Level & Profile Overview Card
        item {
            PulsoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentSoft)
                            .border(1.dp, colors.accentBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = profile.avatar, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.accent)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.workspaceName, style = MaterialTheme.typography.titleMedium, color = colors.text)
                        Text(profile.tagline, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(colors.accentSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Nivel ${level.level.toString().padStart(2, '0')} · ${level.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.text,
                    )
                    Text(
                        text = "${PulsoEngine.formatNumber(level.currentLevelXp)} / 500 XP",
                        style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                        color = colors.muted,
                    )
                }
                Spacer(Modifier.height(8.dp))
                PulsoProgressBar(percent = level.progressPercent, color = colors.accent)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Total acumulado: ${PulsoEngine.formatNumber(level.xp)} XP", style = MaterialTheme.typography.bodySmall.merge(TabularStyle), color = colors.subtle)
                    Text("+10 XP hábito · +5 XP / 15m", style = MaterialTheme.typography.bodySmall, color = colors.subtle)
                }
            }
        }

        // 3 Curated Themes Selector
        item {
            PulsoCard {
                EyebrowLabel("Apariencia")
                Spacer(Modifier.height(3.dp))
                Text("Tema visual", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Text(
                    text = "Cambia el tema en un toque. Tu preferencia se guarda automáticamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PulsoThemeMode.entries.forEach { mode ->
                        val selected = mode == state.themeMode
                        val previewBg = when (mode) {
                            PulsoThemeMode.DARK -> Color(0xFF0D0F0D)
                            PulsoThemeMode.LIGHT -> Color(0xFFF6F7F5)
                            PulsoThemeMode.ROSE -> Color(0xFFFCF2F5)
                        }
                        val swatchColors = when (mode) {
                            PulsoThemeMode.DARK -> listOf(Color(0xFFB6F1B0), Color(0xFFB2A2DE), Color(0xFFEE987E))
                            PulsoThemeMode.LIGHT -> listOf(Color(0xFF1D824C), Color(0xFF6B54B8), Color(0xFFD4623F))
                            PulsoThemeMode.ROSE -> listOf(Color(0xFFC44473), Color(0xFF8E58AD), Color(0xFFD46D57))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) colors.accentSoft else colors.panel2)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.accent else colors.border,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onSelectTheme(mode) }
                                .defaultMinSize(minHeight = 60.dp)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("settings_theme_${mode.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(previewBg)
                                    .border(1.dp, Color.Gray.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                swatchColors.forEach { sw ->
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(sw))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.label, style = MaterialTheme.typography.titleSmall, color = colors.text)
                                Text(mode.description, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(colors.accent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Tema activo",
                                        tint = colors.accentInk,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Editable Profile & Step Goal Form
        item {
            PulsoCard {
                EyebrowLabel("Perfil y metas")
                Spacer(Modifier.height(3.dp))
                Text("Tu espacio personal", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Spacer(Modifier.height(12.dp))

                val tfColors = pulsoTextFieldColors()
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = avatar,
                        onValueChange = { if (it.length <= 8) avatar = it },
                        label = { Text("Avatar") },
                        singleLine = true,
                        colors = tfColors,
                        modifier = Modifier.width(86.dp),
                    )
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { if (it.length <= 60) userName = it },
                        label = { Text("Tu nombre") },
                        singleLine = true,
                        colors = tfColors,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = workspaceName,
                    onValueChange = { if (it.length <= 60) workspaceName = it },
                    label = { Text("Nombre del espacio") },
                    singleLine = true,
                    colors = tfColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tagline,
                    onValueChange = { if (it.length <= 100) tagline = it },
                    label = { Text("Frase o subtítulo") },
                    singleLine = true,
                    colors = tfColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = stepGoalText,
                    onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 6) stepGoalText = it },
                    label = { Text("Meta diaria de pasos") },
                    singleLine = true,
                    colors = tfColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_step_goal_input"),
                )
                if (!error.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = colors.danger)
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val goalInt = stepGoalText.trim().toIntOrNull()
                        error = if (goalInt == null) {
                            "Define una meta diaria entre 500 y 200.000 pasos."
                        } else {
                            onSaveProfile(avatar, userName, workspaceName, tagline, goalInt, state.themeMode)
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.accentInk,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("save_profile_button"),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Guardar perfil", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Offline Backup Export & Import Card
        item {
            PulsoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                    Text("Tus datos, contigo", style = MaterialTheme.typography.titleMedium, color = colors.text)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Todo se guarda 100 % localmente con copia de recuperación automática (.bak) y funciona sin internet. Exporta o importa respaldos JSON compatibles con PULSO web (esquema v2 y migración automática desde v1).",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accentSoft)
                        .border(1.dp, colors.accentBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Respaldo automático en tu cuenta Google",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.text,
                        )
                        Text(
                            text = "Android Auto Backup protege tu progreso en tu cuenta Google si la copia de seguridad del sistema está activa. Para llevar una copia a otro dispositivo o a la web, toca Exportar JSON y elige tu Google Drive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportBackup,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.borderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("export_backup_button"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = colors.accent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Exportar JSON",
                            color = colors.text2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = onImportBackup,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.borderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("import_backup_button"),
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, tint = colors.accent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Importar JSON",
                            color = colors.text2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Guide: How to use PULSO
        item {
            PulsoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PulsoBrandMark(size = 38.dp)
                    Column {
                        Text("Menos perfección. Más constancia.", style = MaterialTheme.typography.titleMedium, color = colors.text)
                        Text("Guía rápida de uso y cálculos", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    }
                }
                Spacer(Modifier.height(14.dp))

                val guideItems = listOf(
                    "01" to ("Un check, un paso adelante" to "Desliza la matriz de hábitos horizontalmente y toca cualquier casilla programada. Los puntos (·) indican días de descanso que no cuentan en tu meta."),
                    "02" to ("${PulsoEngine.formatNumber(profile.stepGoal)} pasos sincronizados" to "Registra tus pasos reales desde la tarjeta de pasos. Al alcanzar tu meta diaria el hábito se marca solo; marcarlo directamente registra la meta y desmarcarlo registra 0."),
                    "03" to ("Horario y estudio editables" to "Personaliza tus bloques de lunes a viernes y tu plan nocturno de estudio desde la pestaña Horario. La duración y el total semanal se calculan solos."),
                    "04" to ("Bitácora de aprendizaje" to "Registra sesiones con fecha, área, minutos reales y qué aprendiste para seguir tu progreso por área y por semana."),
                )

                guideItems.forEachIndexed { idx, (num, pair) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        EyebrowLabel("PASO $num")
                        Text(pair.first, style = MaterialTheme.typography.titleSmall, color = colors.text)
                        Text(pair.second, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    }
                    if (idx < guideItems.lastIndex) HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 10.dp))
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = colors.border)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.BarChart, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    Text("Cómo se calcula tu progreso", style = MaterialTheme.typography.titleSmall, color = colors.text)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Cumplimiento = checks completados ÷ casillas programadas del mes × 100. Las semanas son bloques de 7 días (1–7, 8–14, etc.). La racha cuenta días consecutivos con al menos un hábito marcado (permitiendo que hoy aún no tenga registros). Cada hábito aporta +10 XP, cada 15 min de aprendizaje +5 XP, y subes de nivel cada 500 XP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
