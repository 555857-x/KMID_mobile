package com.pad24.kmidmobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pad24.kmidmobile.data.model.Tone
import com.pad24.kmidmobile.data.remote.BeritaDto
import com.pad24.kmidmobile.data.remote.InfoKompetisiDto
import com.pad24.kmidmobile.data.remote.PrestasiLidmDto
import com.pad24.kmidmobile.data.remote.PengurusDto
import com.pad24.kmidmobile.ui.theme.KmidColors

/** Warna badge per kategori berita (sama dengan web). */
fun kategoriTone(kategori: String): Tone = when (kategori) {
    "prestasi" -> Tone.ORANGE
    "kegiatan" -> Tone.BLUE
    "kompetisi" -> Tone.PURPLE
    "pengumuman" -> Tone.GREEN
    else -> Tone.DARK
}

/** Spinner / pesan error + tombol coba lagi. Dipakai di semua section yang ambil data API. */
@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = KmidColors.Blue)
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = KmidColors.Red)
        TextButton(onClick = onRetry) { Text("Coba lagi", color = KmidColors.Blue) }
    }
}

@Composable
fun EmptyBox(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = KmidColors.Muted,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
    )
}

/** Gambar dari URL. Kalau URL kosong / gagal, pakai kotak placeholder K. */
@Composable
fun RemoteImage(url: String?, modifier: Modifier = Modifier, description: String? = null) {
    if (url.isNullOrBlank()) {
        KImageBox(modifier)
    } else {
        AsyncImage(
            model = url,
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(10.dp)).background(KmidColors.Placeholder),
        )
    }
}

/** Kartu berita: cover, badge, judul, ringkasan, tanggal, tag. */
@Composable
fun BeritaCard(
    berita: BeritaDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTagClick: ((String) -> Unit)? = null,
) {
    Column(
        modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .floatingCard()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RemoteImage(berita.coverUrl, Modifier.fillMaxWidth().aspectRatio(16f / 9f), berita.judul)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tag(berita.badge.ifBlank { berita.kategoriLabel }, kategoriTone(berita.kategori))
            Spacer(Modifier.weight(1f))
            Text(berita.tanggal, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
        Text(
            berita.judul,
            style = MaterialTheme.typography.titleMedium,
            color = KmidColors.Ink,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        berita.ringkasan?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        berita.lokasi?.takeIf { it.isNotBlank() }?.let {
            Text("📍 $it", style = MaterialTheme.typography.bodySmall, color = KmidColors.NavyText)
        }
        if (berita.tags.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                berita.tags.take(3).forEach { t ->
                    Text(
                        "#$t",
                        style = MaterialTheme.typography.labelMedium,
                        color = KmidColors.Blue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(KmidColors.BlueSoft)
                            .then(if (onTagClick != null) Modifier.clickable { onTagClick(t) } else Modifier)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

/** Kartu pengurus (About > Struktur Kepengurusan). */
@Composable
fun PengurusCard(p: PengurusDto, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Column(
        modifier.floatingCard().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (p.photoUrl.isNullOrBlank()) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(KmidColors.BlueSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(p.name.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, color = KmidColors.Blue)
            }
        } else {
            AsyncImage(
                model = p.photoUrl,
                contentDescription = p.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(CircleShape),
            )
        }
        p.position?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlight) Color.White else KmidColors.Blue,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (highlight) KmidColors.Blue else KmidColors.BlueSoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Text(p.name, style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
        p.department?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted) }
    }
}

/** Dua kartu pengurus per baris. */
@Composable
fun PengurusGrid(list: List<PengurusDto>, highlight: Boolean = false) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        list.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { PengurusCard(it, Modifier.weight(1f), highlight) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Kartu Prestasi LIDM (Impact). Data dari menu admin web Prestasi LIDM. */
@Composable
fun PrestasiLidmCard(p: PrestasiLidmDto, modifier: Modifier = Modifier) {
    Column(
        modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .floatingCard()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Tag(
            listOfNotNull(p.medal?.uppercase(), p.year?.let { "LIDM $it" }).joinToString(" · "),
            Tone.ORANGE,
        )
        Text(p.title, style = MaterialTheme.typography.titleMedium, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
        p.description?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(KmidColors.Line))
        p.division?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold) }
        listOfNotNull(p.teamName, p.teamMembers).filter { it.isNotBlank() }.takeIf { it.isNotEmpty() }?.let {
            Text(it.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
        p.supervisor?.takeIf { it.isNotBlank() }?.let {
            Text("Pembimbing: $it", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
    }
}

/** Kartu Info Kompetisi Nasional (Information). Data dari menu admin web Info Kompetisi. */
@Composable
fun InfoKompetisiCard(i: InfoKompetisiDto, onOpenLink: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .floatingCard()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Tag(listOfNotNull(i.organizer, i.year?.toString()).joinToString(" · "), Tone.BLUE)
        Text(i.title, style = MaterialTheme.typography.titleMedium, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
        i.description?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
        i.deadline?.takeIf { it.isNotBlank() }?.let {
            Text("Tenggat: $it", style = MaterialTheme.typography.bodySmall, color = KmidColors.OrangeText, fontWeight = FontWeight.SemiBold)
        }
        i.link?.takeIf { it.isNotBlank() }?.let { url ->
            TextButton(onClick = { onOpenLink(url) }) { Text((i.linkLabel ?: "Lihat info resmi") + " ↗") }
        }
    }
}
