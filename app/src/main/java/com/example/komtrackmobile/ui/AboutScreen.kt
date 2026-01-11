package com.example.komtrackmobile.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable // <--- Import dipindah ke atas
import androidx.compose.foundation.interaction.MutableInteractionSource // <--- Import dipindah ke atas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.R

// DATA CLASS SEDERHANA UNTUK GALERI
data class GalleryItem(
    val id: Int,
    val imageRes: Int,
    val title: String,
    val description: String,
    var isLiked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    // DATA STATIS (HARDCODE)
    val galleryList = remember {
        mutableStateListOf(
            GalleryItem(1, R.drawable.gambar1, "Bootcamp Komnet Series 1 #Alpro", "Belajar bareng Alpro #bootcampasik #beabettercode."),
            GalleryItem(2, R.drawable.gambar2, "Core Management", "Yuk kenalan sama Kakak-kakak BPH 2024/2025 #bph #divisikomnetjaya "),
            GalleryItem(3, R.drawable.gambar3, "Bootcamp Komnet Series 2 #PBO", "Belajar bareng PBO #bootcampasik."),
            GalleryItem(4, R.drawable.gambar4, "Bootcamp Komnet Series 4 #UI/UX", "Belajar bareng UI/UX #bootcampasik."),
            GalleryItem(5, R.drawable.gambar5, "Sharing Net", "Big Data in Action: Driving Innovation and decision Making."),
            GalleryItem(6, R.drawable.gambar6, "Bootcamp Komnet Series 5 #Alpro", "Belajar bareng Alpro #bootcampasik #beabettercode.")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tentang Kami") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // --- HEADER LOGO & JUDUL ---
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logokomtrack),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(100.dp)
                            .padding(bottom = 16.dp)
                    )
                    Text(
                        text = "Komtrack Mobile",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Versi 1.0.0 (Beta)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // --- DESKRIPSI APLIKASI ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Apa itu KOMNET?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "UKM Komputasi (KOMNET) adalah Unit Kegiatan Mahasiswa di Politeknik Statistika STIS yang berfokus pada pengembangan minat dan bakat di bidang teknologi informasi, pemrograman, dan jaringan komputer.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Justify
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Tentang Aplikasi Ini",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Komtrack (Komnet Tracker) dibangun untuk memudahkan pencatatan keaktifan anggota. Aplikasi ini memantau poin partisipasi, jadwal kegiatan, dan pengumuman terbaru secara real-time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            // --- GALERI KEGIATAN ---
            item {
                Text(
                    text = "Galeri Kegiatan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
                )
            }

            items(galleryList) { item ->
                GalleryCard(
                    item = item,
                    onLikeToggle = {
                        val index = galleryList.indexOf(item)
                        if (index != -1) {
                            galleryList[index] = galleryList[index].copy(isLiked = !item.isLiked)
                        }
                    },
                    onShare = {
                        shareContent(context, item.title, item.description)
                    }
                )
            }

            // --- FOOTER CREDIT ---
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Dibuat oleh",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "Zhafira Sany Laila Habibah (222313446)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// --- KOMPONEN KARTU GALERI ---
@Composable
fun GalleryCard(
    item: GalleryItem,
    onLikeToggle: () -> Unit,
    onShare: () -> Unit
) {
    val likeColor by animateColorAsState(
        targetValue = if (item.isLiked) Color(0xFFE91E63) else MaterialTheme.colorScheme.outline,
        label = "LikeAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Image(
                painter = painterResource(id = item.imageRes),
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.noRippleClickable { onLikeToggle() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (item.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = likeColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (item.isLiked) "Disukai" else "Suka",
                            color = likeColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

fun shareContent(context: Context, title: String, desc: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Cek kegiatan seru KOMNET ini: *$title*\n\n$desc\n\n- via Komtrack Mobile")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Bagikan ke...")
    context.startActivity(shareIntent)
}

// EXTENSION FUNCTION (Helper)
@Composable
fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = this.clickable(
    indication = null,
    interactionSource = remember { MutableInteractionSource() }
) {
    onClick()
}