package com.pad24.kmidmobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pad24.kmidmobile.data.remote.ApiClient
import com.pad24.kmidmobile.data.remote.LolosDto
import com.pad24.kmidmobile.data.remote.OprecResponse
import com.pad24.kmidmobile.data.remote.RiwayatDto
import android.content.Intent
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.pad24.kmidmobile.data.remote.SlotDto
import com.pad24.kmidmobile.ui.components.ErrorBox
import com.pad24.kmidmobile.ui.components.LoadingBox
import com.pad24.kmidmobile.ui.viewmodel.OprecForm
import com.pad24.kmidmobile.ui.viewmodel.OprecViewModel
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pad24.kmidmobile.R
import com.pad24.kmidmobile.data.SampleContent
import com.pad24.kmidmobile.ui.components.DrawableHeroBackground
import com.pad24.kmidmobile.ui.components.KmidButton
import com.pad24.kmidmobile.ui.components.KmidFooter
import com.pad24.kmidmobile.ui.navigation.Screen
import com.pad24.kmidmobile.ui.theme.KmidColors

/**
 * Portal Pendaftar KMID (Form Oprec & Jadwal Wawancara).
 * Tersambung ke API: GET/POST/DELETE /api/v1/oprec dan POST /api/v1/oprec/jadwal.
 * Aturan sama dengan web: daftar/ubah/batal hanya selama periode berlangsung dan status "Mendaftar".
 */
@Composable
fun PortalPendaftarScreen(
    onNavigate: (Screen) -> Unit,
    onLoginClick: () -> Unit = {},
    vm: OprecViewModel = viewModel(),
) {
    val context = LocalContext.current
    val loggedIn by ApiClient.loggedIn.collectAsStateWithLifecycle()
    val ui by vm.state.collectAsStateWithLifecycle()
    // Tab sama dengan web: Pendaftaran, Wawancara, Riwayat. Kalau sudah lolos wawancara: Pengumuman, Riwayat.
    var selectedPortalTab by rememberSaveable { mutableStateOf(TAB_PENDAFTARAN) }

    // State Form Oprec
    var currentStep by rememberSaveable { mutableIntStateOf(0) } // 0: Step A, 1: Step B, 2: Step C
    var namaLengkap by rememberSaveable { mutableStateOf("") }
    var nim by rememberSaveable { mutableStateOf("") }
    var asalProdi by rememberSaveable { mutableStateOf("") }

    var pilihanDivisi1 by rememberSaveable { mutableStateOf("Media Creative") }
    var alasanDivisi1 by rememberSaveable { mutableStateOf("") }
    // Pilihan kedua opsional (web: divisi_kedua nullable).
    var pilihanDivisi2 by rememberSaveable { mutableStateOf(TANPA_PILIHAN) }
    var alasanDivisi2 by rememberSaveable { mutableStateOf("") }

    var cvUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var portoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var nomorWhatsapp by rememberSaveable { mutableStateOf("") }

    // State Jadwal Wawancara
    var selectedSlotId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showBatalDialog by remember { mutableStateOf(false) }

    LaunchedEffect(loggedIn) { if (loggedIn) vm.load() }
    LaunchedEffect(Unit) {
        vm.messages.collect { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    // Isi form dengan data yang sudah tersimpan di server (mode ubah data).
    val data = ui.data
    val pendaftar = data?.pendaftar
    LaunchedEffect(pendaftar) {
        if (pendaftar != null) {
            namaLengkap = pendaftar.namaLengkap
            nim = pendaftar.nim
            asalProdi = pendaftar.asalProdi
            pilihanDivisi1 = pendaftar.divisi
            alasanDivisi1 = pendaftar.alasan.orEmpty()
            pilihanDivisi2 = pendaftar.divisi2 ?: TANPA_PILIHAN
            alasanDivisi2 = pendaftar.alasan2.orEmpty()
            nomorWhatsapp = pendaftar.noWhatsapp.orEmpty()
            cvUri = null
            portoUri = null
        } else if (namaLengkap.isBlank()) {
            namaLengkap = ApiClient.tokens.userName.orEmpty()
        }
        selectedSlotId = data?.slots?.firstOrNull { it.dipilih }?.id
        selectedPortalTab = when {
            data?.lolos != null -> TAB_PENGUMUMAN
            data?.isBerkasDiterima == true -> TAB_WAWANCARA
            pendaftar != null && data?.bisaDiubah == false -> TAB_RIWAYAT
            else -> TAB_PENDAFTARAN
        }
    }

    // File picker (Storage Access Framework, tanpa izin storage).
    val suratPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.uploadSuratKomitmen(uri)
    }
    val cvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) cvUri = uri }
    val portoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) portoUri = uri }

    if (!loggedIn) {
        LoginRequiredCard(onLoginClick = onLoginClick, onNavigate = onNavigate)
        return
    }

    LazyColumn {
        item {
            DrawableHeroBackground {
                Column(Modifier.fillMaxWidth()) {
                    // Header Portal User Info
                    PortalUserHeader(
                        name = ApiClient.tokens.userName ?: "Pendaftar",
                        subtitle = ApiClient.tokens.userEmail ?: "Akun mahasiswa",
                    )
                    Spacer(Modifier.height(16.dp))

                    // Sub Navigation Tabs (Oprec vs Wawancara)
                    PortalNavTabs(
                        tabs = if (data?.lolos != null) {
                            listOf(TAB_PENGUMUMAN, TAB_RIWAYAT)
                        } else {
                            listOf(TAB_PENDAFTARAN, TAB_WAWANCARA, TAB_RIWAYAT)
                        },
                        selectedTab = selectedPortalTab,
                    ) { selectedPortalTab = it }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when {
                    data == null && ui.loading -> LoadingBox()
                    data == null -> ErrorBox(ui.error ?: "Gagal memuat data.", onRetry = { vm.load() })
                    else -> {
                        StatusPendaftaranCard(
                            data = data,
                            sending = ui.sending,
                            onBatal = { showBatalDialog = true },
                        )

                        if (selectedPortalTab == TAB_PENGUMUMAN && data.lolos != null) {
                            LolosCard(
                                nama = pendaftar?.namaLengkap ?: "-",
                                lolos = data.lolos,
                                sending = ui.sending,
                                onUpload = { suratPicker.launch(SURAT_MIME) },
                                onOpenUrl = { url -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
                            )
                        } else if (selectedPortalTab == TAB_RIWAYAT) {
                            RiwayatCard(data.riwayat)
                        } else if (selectedPortalTab == TAB_PENDAFTARAN) {
                            if (data.bisaDiubah) {
                                // TAB 1: Pendaftaran Oprec Staff KMID (daftar baru / ubah data)
                                OprecFormCard(
                                    currentStep = currentStep,
                                    onStepChange = { currentStep = it },
                                    divisiOptions = data.divisiOptions.ifEmpty { SampleContent.oprecDivisions },
                                    namaLengkap = namaLengkap,
                                    onNamaChange = { namaLengkap = it },
                                    nim = nim,
                                    onNimChange = { nim = it },
                                    asalProdi = asalProdi,
                                    onProdiChange = { asalProdi = it },
                                    pilihanDivisi1 = pilihanDivisi1,
                                    onDivisi1Change = { pilihanDivisi1 = it },
                                    alasanDivisi1 = alasanDivisi1,
                                    onAlasan1Change = { alasanDivisi1 = it },
                                    pilihanDivisi2 = pilihanDivisi2,
                                    onDivisi2Change = { pilihanDivisi2 = it },
                                    alasanDivisi2 = alasanDivisi2,
                                    onAlasan2Change = { alasanDivisi2 = it },
                                    cvFileName = cvUri?.let { vm.displayName(it) }
                                        ?: pendaftar?.cvUrl?.let { "Tersimpan: " + it.substringAfterLast('/') },
                                    onCvAttach = { cvPicker.launch(CV_MIME) },
                                    portfolioFileName = portoUri?.let { vm.displayName(it) }
                                        ?: pendaftar?.portfolioUrl?.let { "Tersimpan: " + it.substringAfterLast('/') },
                                    onPortfolioAttach = { portoPicker.launch(PORTO_MIME) },
                                    nomorWhatsapp = nomorWhatsapp,
                                    onWhatsappChange = { nomorWhatsapp = it },
                                    onSubmit = {
                                        vm.submit(
                                            OprecForm(
                                                namaLengkap = namaLengkap,
                                                nim = nim,
                                                asalProdi = asalProdi,
                                                divisi = pilihanDivisi1,
                                                alasan = alasanDivisi1,
                                                divisi2 = pilihanDivisi2.takeIf { it != TANPA_PILIHAN && it != pilihanDivisi1 }.orEmpty(),
                                                alasan2 = if (pilihanDivisi2 == TANPA_PILIHAN) "" else alasanDivisi2,
                                                noWhatsapp = nomorWhatsapp,
                                                cvUri = cvUri,
                                                portoUri = portoUri,
                                            )
                                        )
                                    },
                                )
                                ui.fieldErrors.values.firstOrNull()?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Red)
                                }
                            } else {
                                InfoCard(
                                    title = if (pendaftar == null) "Pendaftaran ditutup" else "Data terkunci",
                                    text = if (pendaftar == null) {
                                        data.pengaturan.alasanTutup ?: "Periode pendaftaran sudah ditutup."
                                    } else {
                                        "Berkasmu sudah diproses admin atau periode sudah ditutup, jadi data tidak bisa diubah lagi."
                                    },
                                )
                            }
                        } else {
                            // TAB 2: Pengisian Jadwal Wawancara (aktif setelah Lolos Berkas)
                            InterviewScheduleCard(
                                nama = pendaftar?.namaLengkap ?: "-",
                                divisi = listOfNotNull(pendaftar?.divisi, pendaftar?.divisi2).joinToString(" / ").ifBlank { "-" },
                                hariLabel = data.slots.map { it.tanggalLabel }.distinct().joinToString(", ").ifBlank { "-" },
                                slots = data.slots,
                                selectedSlotId = selectedSlotId,
                                enabled = data.isBerkasDiterima,
                                onSlotSelect = { selectedSlotId = it },
                                onSubmit = { selectedSlotId?.let(vm::pilihJadwal) },
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(32.dp))
            KmidFooter(onNavigate)
        }
    }

    if (showBatalDialog) {
        AlertDialog(
            onDismissRequest = { showBatalDialog = false },
            title = { Text("Batalkan pendaftaran?") },
            text = { Text("Data dan berkas yang sudah kamu unggah akan dihapus. Kamu bisa daftar lagi selama periode masih dibuka.") },
            confirmButton = {
                TextButton(onClick = { showBatalDialog = false; vm.batal() }) { Text("Ya, batalkan", color = KmidColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showBatalDialog = false }) { Text("Tidak") }
            },
        )
    }
}

private const val TAB_PENDAFTARAN = "Pendaftaran"
private const val TAB_WAWANCARA = "Wawancara"
private const val TAB_RIWAYAT = "Riwayat"
private const val TAB_PENGUMUMAN = "Pengumuman"
private const val TANPA_PILIHAN = "Tidak memilih"

private val SURAT_MIME = arrayOf("application/pdf", "image/png", "image/jpeg")

private val CV_MIME = arrayOf(
    "application/pdf",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
)
private val PORTO_MIME = arrayOf(
    "application/pdf",
    "application/zip",
    "application/x-rar-compressed",
    "application/vnd.rar",
    "image/png",
    "image/jpeg",
)

/** Belum login: arahkan ke layar Masuk. */
@Composable
private fun LoginRequiredCard(onLoginClick: () -> Unit, onNavigate: (Screen) -> Unit) {
    LazyColumn {
        item {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Portal Pendaftar", style = MaterialTheme.typography.headlineSmall, color = KmidColors.Ink, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Silakan masuk terlebih dahulu dengan email UGM untuk mengakses Dashboard Pendaftaran (Oprec).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KmidColors.Muted,
                )
                KmidButton(text = "Masuk / Daftar", onClick = onLoginClick, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            Spacer(Modifier.height(32.dp))
            KmidFooter(onNavigate)
        }
    }
}

/** Status pendaftaran + tombol batal (kalau masih boleh). */
@Composable
private fun StatusPendaftaranCard(data: OprecResponse, sending: Boolean, onBatal: () -> Unit) {
    val p = data.pendaftar
    val g = data.pengaturan
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (g.berlangsung) KmidColors.BlueSoft else KmidColors.OrangeSoft)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            when {
                p != null -> "Status: ${p.status}"
                g.berlangsung -> "Pendaftaran dibuka"
                else -> "Pendaftaran ditutup"
            },
            style = MaterialTheme.typography.titleSmall,
            color = KmidColors.Ink,
            fontWeight = FontWeight.Bold,
        )
        when {
            g.berlangsung && g.tanggalSelesaiLabel != null ->
                Text("Batas pendaftaran: ${g.tanggalSelesaiLabel}", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
            !g.berlangsung && g.alasanTutup != null ->
                Text(g.alasanTutup, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
        if (p != null) {
            Text("Pilihan 1: ${p.divisi} (${p.statusDivisi1 ?: "Menunggu"})", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink)
            if (!p.divisi2.isNullOrBlank()) {
                Text("Pilihan 2: ${p.divisi2} (${p.statusDivisi2 ?: "Menunggu"})", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink)
            }
        }
        if (p?.interviewTime != null) {
            Text("Wawancara: ${p.interviewDate.orEmpty()} ${p.interviewTime}", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink)
        }
        if (p != null && data.bisaDiubah) {
            Text(
                "Kamu masih bisa mengubah atau membatalkan pendaftaran selama periode berlangsung.",
                style = MaterialTheme.typography.bodySmall,
                color = KmidColors.Muted,
            )
            TextButton(onClick = onBatal, enabled = !sending) { Text("Batalkan pendaftaran", color = KmidColors.Red) }
        }
        if (p == null && g.persyaratan.isNotEmpty()) {
            Text("Persyaratan:", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            g.persyaratan.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted) }
        }
    }
}

@Composable
private fun InfoCard(title: String, text: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, KmidColors.Line, RoundedCornerShape(12.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = KmidColors.Muted)
        Text(title, style = MaterialTheme.typography.titleMedium, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
        Text(text, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
    }
}

/** User Bar di bagian atas portal. */
@Composable
private fun PortalUserHeader(name: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // User Profile Avatar
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(KmidColors.Blue),
            contentAlignment = Alignment.Center,
        ) {
            Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(name, style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = {}) {
            Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi", tint = KmidColors.Blue)
        }
    }
}

/** Navigasi tab portal. Isi tab menyesuaikan status pendaftar, sama dengan sidebar web. */
@Composable
private fun PortalNavTabs(
    tabs: List<String>,
    selectedTab: String,
    onTabSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, KmidColors.Line, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEach { tab ->
            val active = tab == selectedTab
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) KmidColors.BlueSoft else Color.Transparent)
                    .clickable { onTabSelect(tab) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    tabIcon(tab),
                    contentDescription = null,
                    tint = if (active) KmidColors.Blue else KmidColors.Muted,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    tab,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    color = if (active) KmidColors.Blue else KmidColors.Muted,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun tabIcon(tab: String): ImageVector = when (tab) {
    TAB_WAWANCARA -> Icons.Filled.DateRange
    TAB_RIWAYAT -> Icons.AutoMirrored.Filled.List
    TAB_PENGUMUMAN -> Icons.Filled.Star
    else -> Icons.Filled.Edit
}

/** Riwayat aktivitas pendaftaran (tabel riwayat_pendaftarans di web). */
@Composable
private fun RiwayatCard(riwayat: List<RiwayatDto>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, KmidColors.Line, RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Riwayat Pendaftaran", style = MaterialTheme.typography.titleMedium, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
        if (riwayat.isEmpty()) {
            Text("Belum ada aktivitas. Riwayat muncul setelah kamu mengirim pendaftaran.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
        riwayat.forEachIndexed { i, r ->
            if (i > 0) HorizontalDivider(color = KmidColors.Line)
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .padding(top = 4.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (i == 0) KmidColors.Blue else KmidColors.Line),
                )
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(r.judul, style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
                    r.keterangan?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted) }
                    Text(
                        listOfNotNull(r.waktuLabel, r.status?.let { "Status: $it" }).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = KmidColors.Muted,
                    )
                }
            }
        }
    }
}

/** Pengumuman lolos wawancara + surat komitmen (halaman /lolos di web). */
@Composable
private fun LolosCard(
    nama: String,
    lolos: LolosDto,
    sending: Boolean,
    onUpload: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, KmidColors.Line, RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Selamat, $nama!", style = MaterialTheme.typography.titleLarge, color = KmidColors.Ink, fontWeight = FontWeight.ExtraBold)
        Text(
            "Kamu dinyatakan lolos wawancara di divisi ${lolos.divisiDiterima ?: "-"}. Lengkapi langkah berikut untuk menyelesaikan proses rekrutmen.",
            style = MaterialTheme.typography.bodyMedium,
            color = KmidColors.Muted,
        )
        HorizontalDivider(color = KmidColors.Line)

        Text("1. Unduh template surat komitmen", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
        if (lolos.templateSuratUrl != null) {
            TextButton(onClick = { onOpenUrl(lolos.templateSuratUrl) }) { Text("Unduh template (PDF)") }
        } else {
            Text("Template belum tersedia. Hubungi admin KMID.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }

        Text("2. Unggah surat komitmen yang sudah diisi", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
        Text("Format PDF, JPG, atau PNG. Maksimal 10 MB.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        if (lolos.suratKomitmenTerunggah) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = KmidColors.Blue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Surat komitmen sudah terunggah.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink)
            }
        }
        KmidButton(
            text = when {
                sending -> "Mengunggah..."
                lolos.suratKomitmenTerunggah -> "Ganti surat komitmen"
                else -> "Pilih file surat komitmen"
            },
            onClick = { if (!sending) onUpload() },
            modifier = Modifier.fillMaxWidth(),
        )

        Text("3. Konfirmasi ke admin lewat WhatsApp", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
        KmidButton(
            text = "Konfirmasi via WhatsApp",
            onClick = { lolos.whatsappUrl?.let(onOpenUrl) },
            modifier = Modifier.fillMaxWidth(),
            container = if (lolos.suratKomitmenTerunggah) KmidColors.Blue else KmidColors.Muted,
        )
    }
}

// ==========================================
// FORM OPNE RECRUITMENT (TAB 1)
// ==========================================

@Composable
private fun OprecFormCard(
    currentStep: Int,
    onStepChange: (Int) -> Unit,
    divisiOptions: List<String>,
    namaLengkap: String,
    onNamaChange: (String) -> Unit,
    nim: String,
    onNimChange: (String) -> Unit,
    asalProdi: String,
    onProdiChange: (String) -> Unit,
    pilihanDivisi1: String,
    onDivisi1Change: (String) -> Unit,
    alasanDivisi1: String,
    onAlasan1Change: (String) -> Unit,
    pilihanDivisi2: String,
    onDivisi2Change: (String) -> Unit,
    alasanDivisi2: String,
    onAlasan2Change: (String) -> Unit,
    cvFileName: String?,
    onCvAttach: () -> Unit,
    portfolioFileName: String?,
    onPortfolioAttach: () -> Unit,
    nomorWhatsapp: String,
    onWhatsappChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, KmidColors.Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Main Card Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_kmid_k), contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("KMID UGM", style = MaterialTheme.typography.labelMedium, color = KmidColors.Blue, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text("Open Recruitment KMID", style = MaterialTheme.typography.headlineSmall, color = KmidColors.Ink, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.width(40.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(KmidColors.Orange))
            Spacer(Modifier.height(10.dp))
            Text(
                "Halo, calon anggota KMID! Lengkapi data diri, pilihan divisi, dan berkasmu melalui formulir di bawah ini.",
                style = MaterialTheme.typography.bodySmall,
                color = KmidColors.Muted,
            )
            Spacer(Modifier.height(18.dp))

            // Step Indicator Header
            StepProgressIndicator(currentStep = currentStep, onStepClick = onStepChange)
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = KmidColors.Line)
            Spacer(Modifier.height(20.dp))

            when (currentStep) {
                0 -> StepADataDiri(
                    namaLengkap = namaLengkap,
                    onNamaChange = onNamaChange,
                    nim = nim,
                    onNimChange = onNimChange,
                    asalProdi = asalProdi,
                    onProdiChange = onProdiChange,
                    onNext = { onStepChange(1) },
                )
                1 -> StepBPilihanDivisi(
                    divisiOptions = divisiOptions,
                    pilihanDivisi1 = pilihanDivisi1,
                    onDivisi1Change = onDivisi1Change,
                    alasanDivisi1 = alasanDivisi1,
                    onAlasan1Change = onAlasan1Change,
                    pilihanDivisi2 = pilihanDivisi2,
                    onDivisi2Change = onDivisi2Change,
                    alasanDivisi2 = alasanDivisi2,
                    onAlasan2Change = onAlasan2Change,
                    onBack = { onStepChange(0) },
                    onNext = { onStepChange(2) },
                )
                2 -> StepCBerkasKontak(
                    cvFileName = cvFileName,
                    onCvAttach = onCvAttach,
                    portfolioFileName = portfolioFileName,
                    onPortfolioAttach = onPortfolioAttach,
                    nomorWhatsapp = nomorWhatsapp,
                    onWhatsappChange = onWhatsappChange,
                    onBack = { onStepChange(1) },
                    onSubmit = onSubmit,
                )
            }
        }
    }
}

/** Indikator Langkah Pengerjaan Form A -> B -> C. */
@Composable
private fun StepProgressIndicator(
    currentStep: Int,
    onStepClick: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val steps = listOf("A. Data Diri", "B. Pilihan Divisi", "C. Berkas & Kontak")
        steps.forEachIndexed { index, label ->
            val active = index == currentStep
            val done = index < currentStep
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onStepClick(index) }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> KmidColors.Green
                                active -> KmidColors.Orange
                                else -> KmidColors.Line
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else {
                        Text(
                            ('A' + index).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else KmidColors.Muted,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    color = if (active) KmidColors.Ink else KmidColors.Muted,
                )
            }
        }
    }
}

// ---------------- STEP A: DATA DIRI ----------------

@Composable
private fun StepADataDiri(
    namaLengkap: String,
    onNamaChange: (String) -> Unit,
    nim: String,
    onNimChange: (String) -> Unit,
    asalProdi: String,
    onProdiChange: (String) -> Unit,
    onNext: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeaderBadge(letter = "A", title = "Data diri", subtitle = "Kenalkan dirimu dengan mengisi identitas mahasiswa.")

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("1. Nama lengkap", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = namaLengkap,
                onValueChange = onNamaChange,
                placeholder = "Masukkan nama lengkap",
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("2. NIM", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = nim,
                onValueChange = onNimChange,
                placeholder = "Masukkan NIM",
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("3. Asal Prodi", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = asalProdi,
                onValueChange = onProdiChange,
                placeholder = "Masukkan program studi",
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            KmidButton(
                text = "Selanjutnya →",
                onClick = onNext,
                container = KmidColors.Blue,
            )
        }
    }
}

// ---------------- STEP B: PILIHAN DIVISI ----------------

@Composable
private fun StepBPilihanDivisi(
    divisiOptions: List<String>,
    pilihanDivisi1: String,
    onDivisi1Change: (String) -> Unit,
    alasanDivisi1: String,
    onAlasan1Change: (String) -> Unit,
    pilihanDivisi2: String,
    onDivisi2Change: (String) -> Unit,
    alasanDivisi2: String,
    onAlasan2Change: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SectionHeaderBadge(letter = "B", title = "Pilihan divisi", subtitle = "Tentukan pilihan pertama dan kedua, lalu ceritakan alasanmu.")

        // 4. Pilihan Divisi Pertama
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("4. Pilihan Divisi Pertama", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            Text("Pilih satu divisi yang kamu minati.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
            DivisionRadioGroup(
                options = divisiOptions,
                selected = pilihanDivisi1,
                onSelect = onDivisi1Change,
            )
        }

        // 5. Alasan Memilih Divisi Pertama
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("5. Alasan Memilih Divisi Pertama", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = alasanDivisi1,
                onValueChange = onAlasan1Change,
                placeholder = "Ceritakan minat, pengalaman, dan alasanmu memilih divisi pertama.",
                singleLine = false,
                minLines = 3,
            )
        }

        HorizontalDivider(color = KmidColors.Line)

        // 6. Pilihan Kedua
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("6. Pilihan Kedua (opsional)", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            Text("Boleh dikosongkan. Pilihan kedua harus berbeda dengan pilihan pertama.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
            DivisionRadioGroup(
                options = listOf(TANPA_PILIHAN) + divisiOptions.filter { it != pilihanDivisi1 },
                selected = pilihanDivisi2,
                onSelect = onDivisi2Change,
            )
        }

        // 7. Alasan Memilih Divisi Kedua
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("7. Alasan Memilih Divisi Kedua", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = alasanDivisi2,
                onValueChange = onAlasan2Change,
                placeholder = "Ceritakan minat, pengalaman, dan alasanmu memilih divisi kedua.",
                singleLine = false,
                minLines = 3,
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            KmidButton(
                text = "← Kembali",
                onClick = onBack,
                container = KmidColors.Line,
                content = KmidColors.Ink,
            )
            KmidButton(
                text = "Selanjutnya →",
                onClick = onNext,
                container = KmidColors.Blue,
            )
        }
    }
}

// ---------------- STEP C: BERKAS & KONTAK ----------------

@Composable
private fun StepCBerkasKontak(
    cvFileName: String?,
    onCvAttach: () -> Unit,
    portfolioFileName: String?,
    onPortfolioAttach: () -> Unit,
    nomorWhatsapp: String,
    onWhatsappChange: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SectionHeaderBadge(letter = "C", title = "Berkas & kontak", subtitle = "Lampirkan berkasmu dan nomor WhatsApp yang bisa dihubungi.")

        // 8. Upload CV
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("8. Upload CV", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FileUploadBox(
                attachedFileName = cvFileName,
                onUploadClick = onCvAttach,
            )
        }

        // 9. Upload Portofolio
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("9. Upload Portofolio", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            Text("Dikhususkan bagi yang memilih divisi Media Creative.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
            FileUploadBox(
                attachedFileName = portfolioFileName,
                onUploadClick = onPortfolioAttach,
            )
        }

        // 10. Nomor WhatsApp
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("10. Nomor WhatsApp", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
            FormTextField(
                value = nomorWhatsapp,
                onValueChange = onWhatsappChange,
                placeholder = "Masukkan nomor WhatsApp",
            )
        }

        Text(
            "Pastikan data dan berkasmu sudah sesuai sebelum mengirim pendaftaran.",
            style = MaterialTheme.typography.bodySmall,
            color = KmidColors.Muted,
        )

        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            KmidButton(
                text = "← Kembali",
                onClick = onBack,
                container = KmidColors.Line,
                content = KmidColors.Ink,
            )
            KmidButton(
                text = "Kirim Pendaftaran →",
                onClick = onSubmit,
                container = KmidColors.Blue,
            )
        }
    }
}

// ==========================================
// PENGISIAN JADWAL WAWANCARA (TAB 2)
// ==========================================

@Composable
private fun InterviewScheduleCard(
    nama: String,
    divisi: String,
    hariLabel: String,
    slots: List<SlotDto>,
    selectedSlotId: Long?,
    enabled: Boolean,
    onSlotSelect: (Long) -> Unit,
    onSubmit: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, KmidColors.Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            // Header Card
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.ic_kmid_k), contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("KMID UGM", style = MaterialTheme.typography.labelMedium, color = KmidColors.Blue, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("Jadwal Wawancara", style = MaterialTheme.typography.headlineSmall, color = KmidColors.Ink, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Box(Modifier.width(40.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(KmidColors.Orange))
                Spacer(Modifier.height(10.dp))
                Text(
                    "Halo, calon anggota KMID! Tentukan Sesi Wawancaramu melalui formulir di bawah ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KmidColors.Muted,
                )
            }

            // Data Pendaftar (Read-only Card)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(KmidColors.SectionTint)
                    .border(1.dp, KmidColors.Line, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Data pendaftar", style = MaterialTheme.typography.titleSmall, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White)
                            .border(1.dp, KmidColors.Line, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = KmidColors.Muted, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Read-only", style = MaterialTheme.typography.labelMedium, color = KmidColors.Muted)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("1. Nama Lengkap", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
                    ReadOnlyFieldBox(nama)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("2. Divisi yang Lolos", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
                        ReadOnlyFieldBox(divisi)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("3. Hari Wawancara", style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
                        ReadOnlyFieldBox(hariLabel)
                    }
                }
            }

            // Section 4: Jam Wawancara
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(KmidColors.OrangeSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.DateRange, contentDescription = null, tint = KmidColors.OrangeText, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("4. Jam Wawancara", style = MaterialTheme.typography.titleMedium, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
                }
                Text("Pilih satu sesi wawancara. Durasi setiap sesi 15 menit.", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)

                when {
                    !enabled -> Text(
                        "Jadwal wawancara bisa dipilih setelah status berkasmu Lolos Berkas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KmidColors.OrangeText,
                    )
                    slots.isEmpty() -> Text(
                        "Belum ada slot wawancara yang tersedia. Cek lagi nanti.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KmidColors.Muted,
                    )
                    // Time Slots Grid, dikelompokkan per tanggal
                    else -> slots.groupBy { it.tanggalLabel }.forEach { (tanggal, perHari) ->
                        Text(tanggal, style = MaterialTheme.typography.bodySmall, color = KmidColors.Ink, fontWeight = FontWeight.SemiBold)
                        TimeSlotGrid(
                            slots = perHari,
                            selectedSlotId = selectedSlotId,
                            onSlotSelect = onSlotSelect,
                        )
                    }
                }
            }

            Text(
                "Pastikan sesi yang dipilih sudah sesuai sebelum mengirim jadwal wawancara.",
                style = MaterialTheme.typography.bodySmall,
                color = KmidColors.Muted,
            )

            KmidButton(
                text = "Kirim Jadwal Wawancara →",
                onClick = { if (enabled && selectedSlotId != null) onSubmit() },
                modifier = Modifier.fillMaxWidth(),
                container = KmidColors.Blue,
            )
        }
    }
}

// ==========================================
// HELPER COMPONENTS
// ==========================================

@Composable
private fun SectionHeaderBadge(letter: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(KmidColors.OrangeSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(letter, style = MaterialTheme.typography.titleMedium, color = KmidColors.OrangeText, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = KmidColors.Ink, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
        }
    }
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = KmidColors.Muted) },
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = KmidColors.SectionTint,
            unfocusedContainerColor = KmidColors.SectionTint,
            focusedBorderColor = KmidColors.Blue,
            unfocusedBorderColor = KmidColors.Line,
        ),
    )
}

@Composable
private fun ReadOnlyFieldBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, KmidColors.Line, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = KmidColors.Ink, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DivisionRadioGroup(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    val active = option == selected
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) KmidColors.BlueSoft else Color.White)
                            .border(1.dp, if (active) KmidColors.Blue else KmidColors.Line, RoundedCornerShape(10.dp))
                            .clickable { onSelect(option) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = active,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = KmidColors.Blue, unselectedColor = KmidColors.Muted),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            option,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) KmidColors.Blue else KmidColors.Ink,
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FileUploadBox(
    attachedFileName: String?,
    onUploadClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KmidColors.SectionTint)
            .border(1.dp, if (attachedFileName != null) KmidColors.Blue else KmidColors.Line, RoundedCornerShape(10.dp))
            .clickable(onClick = onUploadClick)
            .padding(vertical = 18.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(KmidColors.BlueSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = null,
                    tint = KmidColors.Blue,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                if (attachedFileName != null) {
                    Text("Berkas Terlampir:", style = MaterialTheme.typography.labelMedium, color = KmidColors.Green)
                    Text(attachedFileName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = KmidColors.Ink)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Klik untuk upload", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = KmidColors.Blue)
                        Spacer(Modifier.width(4.dp))
                        Text("atau pilih berkas", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
                    }
                    Text("Belum ada berkas dipilih", style = MaterialTheme.typography.bodySmall, color = KmidColors.Muted)
                }
            }
        }
    }
}

@Composable
private fun TimeSlotGrid(
    slots: List<SlotDto>,
    selectedSlotId: Long?,
    onSlotSelect: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        slots.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { slot ->
                    val active = slot.id == selectedSlotId
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) KmidColors.BlueSoft else Color.White)
                            .border(1.5.dp, if (active) KmidColors.Blue else KmidColors.Line, RoundedCornerShape(10.dp))
                            .clickable { onSlotSelect(slot.id) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = active,
                            onClick = { onSlotSelect(slot.id) },
                            colors = RadioButtonDefaults.colors(selectedColor = KmidColors.Blue, unselectedColor = KmidColors.Muted),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                slot.jam,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (active) KmidColors.Blue else KmidColors.Ink,
                            )
                            Text(
                                listOfNotNull("${slot.durasiMenit} menit", slot.mode, slot.lokasi).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = KmidColors.Muted,
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
