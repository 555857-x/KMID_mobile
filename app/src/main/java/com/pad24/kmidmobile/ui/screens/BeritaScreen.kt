package com.pad24.kmidmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pad24.kmidmobile.ui.components.BeritaCard
import com.pad24.kmidmobile.ui.components.EmptyBox
import com.pad24.kmidmobile.ui.components.ErrorBox
import com.pad24.kmidmobile.ui.components.KmidButton
import com.pad24.kmidmobile.ui.components.KmidFooter
import com.pad24.kmidmobile.ui.components.LoadingBox
import com.pad24.kmidmobile.ui.components.SectionTitle
import com.pad24.kmidmobile.ui.navigation.Screen
import com.pad24.kmidmobile.ui.theme.KmidColors
import com.pad24.kmidmobile.ui.viewmodel.BeritaViewModel

/** Berita KMID (web: /berita). Filter kategori, tag populer, cari judul, muat lebih banyak. */
@Composable
fun BeritaScreen(
    onNavigate: (Screen) -> Unit,
    onOpenBerita: (slug: String) -> Unit,
    vm: BeritaViewModel = viewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()

    LazyColumn {
        item {
            Spacer(Modifier.height(24.dp))
            SectionTitle("Berita KMID", subtitle = "Kabar prestasi, kegiatan, info kompetisi, dan pengumuman terbaru.")
            Spacer(Modifier.height(16.dp))
        }

        item {
            OutlinedTextField(
                value = s.query,
                onValueChange = vm::setQuery,
                placeholder = { Text("Cari judul berita") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (s.query.isNotEmpty()) {
                        IconButton(onClick = { vm.setQuery(""); vm.search() }) { Icon(Icons.Filled.Close, contentDescription = "Hapus") }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { vm.search() }),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))
        }

        // Chip kategori: Semua + kategori dari backend
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip("Semua", s.kategori == null) { vm.setKategori(null) } }
                items(s.kategoriList) { k -> FilterChip(k.label, s.kategori == k.key) { vm.setKategori(k.key) } }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Tag populer / tag aktif
        item {
            if (s.tag != null) {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    FilterChip("#${s.tag}  ✕", true) { vm.setTag(null) }
                }
            } else if (s.popularTags.isNotEmpty()) {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(s.popularTags) { t -> FilterChip("#$t", false) { vm.setTag(t) } }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        if (s.error != null && s.items.isEmpty()) {
            item { ErrorBox(s.error!!, onRetry = vm::reload) }
        } else if (!s.loading && s.items.isEmpty()) {
            item { EmptyBox("Belum ada berita yang cocok.") }
        }

        items(s.items, key = { it.id }) { b ->
            BeritaCard(b, onClick = { onOpenBerita(b.slug) }, onTagClick = vm::setTag)
            Spacer(Modifier.height(14.dp))
        }

        item {
            when {
                s.loading -> LoadingBox()
                s.page < s.lastPage -> KmidButton(
                    text = "Muat lebih banyak",
                    onClick = vm::loadMore,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    container = KmidColors.BlueSoft,
                    content = KmidColors.Blue,
                )
            }
        }

        item {
            Spacer(Modifier.height(32.dp))
            KmidFooter(onNavigate)
        }
    }
}

@Composable
private fun FilterChip(text: String, active: Boolean, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = if (active) Color.White else KmidColors.Blue,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) KmidColors.Blue else KmidColors.BlueSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}
