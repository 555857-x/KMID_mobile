package com.pad24.kmidmobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pad24.kmidmobile.ui.components.BeritaCard
import com.pad24.kmidmobile.ui.components.ErrorBox
import com.pad24.kmidmobile.ui.components.KmidFooter
import com.pad24.kmidmobile.ui.components.LoadingBox
import com.pad24.kmidmobile.ui.components.RemoteImage
import com.pad24.kmidmobile.ui.components.Tag
import com.pad24.kmidmobile.ui.components.kategoriTone
import com.pad24.kmidmobile.ui.navigation.Screen
import com.pad24.kmidmobile.ui.theme.KmidColors
import com.pad24.kmidmobile.ui.viewmodel.BeritaDetailViewModel
import com.pad24.kmidmobile.ui.viewmodel.UiState

/** Detail berita (web: /berita/{slug}) + 3 berita terkait. */
@Composable
fun BeritaDetailScreen(
    slug: String,
    onNavigate: (Screen) -> Unit,
    onOpenBerita: (String) -> Unit,
    vm: BeritaDetailViewModel = viewModel(),
) {
    LaunchedEffect(slug) { vm.load(slug) }
    val state by vm.state.collectAsStateWithLifecycle()

    when (val s = state) {
        UiState.Loading -> LoadingBox()
        is UiState.Error -> ErrorBox(s.message, onRetry = { vm.load(slug, force = true) })
        is UiState.Success -> {
            val b = s.data.data
            LazyColumn {
                item {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tag(b.badge.ifBlank { b.kategoriLabel }, kategoriTone(b.kategori))
                            Spacer(Modifier.weight(1f))
                            Text("${b.tanggal} · ${b.menitBaca} menit baca", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
                        }
                        Text(b.judul, style = MaterialTheme.typography.headlineSmall, color = KmidColors.Ink, fontWeight = FontWeight.ExtraBold)
                        b.lokasi?.takeIf { it.isNotBlank() }?.let {
                            Text("📍 $it", style = MaterialTheme.typography.bodySmall, color = KmidColors.NavyText)
                        }
                        RemoteImage(b.coverUrl, Modifier.fillMaxWidth().aspectRatio(16f / 9f), b.judul)
                        b.ringkasan?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.titleSmall, color = KmidColors.NavyText)
                        }
                    }
                }
                items(b.paragraf ?: listOfNotNull(b.isi)) { p ->
                    Text(
                        p,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KmidColors.Ink,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    )
                }
                if (b.tags.isNotEmpty()) {
                    item {
                        Text(
                            b.tags.joinToString("   ") { "#$it" },
                            style = MaterialTheme.typography.labelLarge,
                            color = KmidColors.Blue,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
                if (s.data.related.isNotEmpty()) {
                    item {
                        Text(
                            "Berita terkait",
                            style = MaterialTheme.typography.titleLarge,
                            color = KmidColors.Ink,
                            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 12.dp),
                        )
                    }
                    items(s.data.related, key = { it.id }) { r ->
                        BeritaCard(r, onClick = { onOpenBerita(r.slug) })
                        Spacer(Modifier.height(14.dp))
                    }
                }
                item {
                    Spacer(Modifier.height(32.dp))
                    KmidFooter(onNavigate)
                }
            }
        }
    }
}
