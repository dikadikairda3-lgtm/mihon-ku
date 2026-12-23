package com.andika.mihonku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class MainTab(val label: String, val icon: ImageVector) {
    LIBRARY("Pustaka", Icons.Filled.CollectionsBookmark),
    UPDATES("Pembaruan", Icons.Filled.NewReleases),
    HISTORY("Riwayat", Icons.Filled.History),
    BROWSE("Jelajahi", Icons.Filled.Explore),
    MORE("Lainnya", Icons.Filled.MoreHoriz)
}

data class SourceItem(val name: String, val lang: String, val pendingCount: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            var currentTab by remember { mutableStateOf(MainTab.BROWSE) }

            val colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()

            MaterialTheme(colorScheme = colorScheme) {
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            MainTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                        when (currentTab) {
                            MainTab.LIBRARY -> SimplePlaceholderScreen(
                                title = "Pustaka",
                                subtitle = "Koleksi komik yang kamu simpan akan muncul di sini."
                            )
                            MainTab.UPDATES -> SimplePlaceholderScreen(
                                title = "Pembaruan",
                                subtitle = "Daftar chapter baru dari sumber aktif."
                            )
                            MainTab.HISTORY -> SimplePlaceholderScreen(
                                title = "Riwayat",
                                subtitle = "Catatan chapter terakhir yang kamu baca."
                            )
                            MainTab.BROWSE -> BrowseScreen()
                            MainTab.MORE -> MoreScreen(
                                darkTheme = darkTheme,
                                onToggleTheme = { darkTheme = !darkTheme }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrowseScreen() {
    val subTabs = listOf("Sumber", "Ekstensi", "Migrasi")
    var selectedSubTab by remember { mutableIntStateOf(2) } // Mulai di Migrasi seperti screenshot

    val sources = remember {
        listOf(
            SourceItem("BacaKomik", "Indonesia", 1),
            SourceItem("Komik AV", "Indonesia", 1),
            SourceItem("Softkomik", "Indonesia", 1),
            SourceItem("VoraToon", "Indonesia", 1)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Jelajahi",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(16.dp)
        )
        TabRow(selectedTabIndex = selectedSubTab) {
            subTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { selectedSubTab = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedSubTab) {
            0 -> SimplePlaceholderScreen("Sumber", "Daftar sumber aktif (latihan parsing berikutnya).")
            1 -> SimplePlaceholderScreen("Ekstensi", "Tempat ekstensi & filter konten Aman / Campuran / 18+.")
            2 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Pilih sumber yang akan dipindah",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                    LazyColumn {
                        items(sources) { item ->
                            ListItem(
                                headlineContent = { Text(item.name) },
                                supportingContent = { Text(item.lang) },
                                trailingContent = {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = item.pendingCount.toString(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                },
                                leadingContent = {
                                    Surface(
                                        modifier = Modifier.size(40.dp),
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(item.name.take(1), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoreScreen(darkTheme: Boolean, onToggleTheme: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("み", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Tema Gelap") },
            supportingContent = { Text(if (darkTheme) "Aktif" else "Nonaktif") },
            trailingContent = {
                Switch(checked = darkTheme, onCheckedChange = { onToggleTheme() })
            }
        )
        ListItem(
            headlineContent = { Text("Hanya yang sudah diunduh") },
            supportingContent = { Text("Saring semua entri di pustaka Anda") }
        )
        ListItem(
            headlineContent = { Text("Mode penyamaran") },
            supportingContent = { Text("Jeda riwayat membaca") }
        )
        ListItem(
            headlineContent = { Text("Pengaturan") },
            supportingContent = { Text("Tampilan, Pustaka, Pembaca, Unduhan, Sinkronisasi") },
            modifier = Modifier.clickable { }
        )
        ListItem(
            headlineContent = { Text("Tentang") },
            supportingContent = { Text("MihonKu v0.1.0-dev") }
        )
    }
}

@Composable
fun SimplePlaceholderScreen(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
