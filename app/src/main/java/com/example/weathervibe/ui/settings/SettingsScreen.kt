package com.example.weathervibe.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weathervibe.R
import com.example.weathervibe.data.settings.AppSettings
import com.example.weathervibe.ui.theme.ThemeManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val appSettings = remember { AppSettings(context) }
    val scope = rememberCoroutineScope()

    val isDarkTheme by ThemeManager.themeState.isDarkTheme.collectAsState()
    var currentLanguage by remember { mutableStateOf("ru") }

    // Загружаем язык
    LaunchedEffect(Unit) {
        currentLanguage = appSettings.getLanguage()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SettingsItem(
                    icon = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.Nightlight,
                    title = stringResource(R.string.theme),
                    subtitle = if (isDarkTheme) stringResource(R.string.dark_theme) else stringResource(R.string.light_theme),
                    onClick = { ThemeManager.themeState.toggleTheme() }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.language),
                    subtitle = if (currentLanguage == "ru") stringResource(R.string.russian) else stringResource(R.string.english),
                    onClick = {
                        scope.launch {
                            val newLang = if (currentLanguage == "ru") "en" else "ru"
                            appSettings.setLanguage(newLang)
                            currentLanguage = newLang
                        }
                    }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.about),
                    subtitle = stringResource(R.string.app_version),
                    onClick = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null)
                Column {
                    Text(text = title, fontWeight = FontWeight.Medium)
                    Text(text = subtitle, fontSize = MaterialTheme.typography.bodySmall.fontSize)
                }
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
        }
    }
}