package com.gblpahadimusic

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Night = Color(0xFF111811)
private val Forest = Color(0xFF1C291F)
private val CardGreen = Color(0xFF243329)
private val Gold = Color(0xFFE5B24F)
private val Cream = Color(0xFFF4F0E7)
private val Muted = Color(0xFFB4BDAF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Gold,
                    onPrimary = Night,
                    background = Night,
                    surface = Forest,
                    onSurface = Cream,
                    onBackground = Cream,
                ),
            ) {
                GblPahadiMusic(
                    onOpenLink = { url, reportError ->
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: ActivityNotFoundException) {
                            reportError()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun GblPahadiMusic(onOpenLink: (String, () -> Unit) -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val openLink: (String) -> Unit = { url ->
        onOpenLink(url) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("No app or browser can open this link.")
            }
        }
    }

    Scaffold(
        containerColor = Night,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(insets)
                .padding(horizontal = 20.dp),
        ) {
            BrandHeader()
            Spacer(Modifier.height(20.dp))
            ArtistHero(
                onExplore = {
                    coroutineScope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
                },
            )
            Spacer(Modifier.height(30.dp))
            SectionHeading("LISTEN", "Music, your way")
            Text(
                text = "Find GBL Ganesh Singh Bisht on your favorite streaming service.",
                color = Muted,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 7.dp, bottom = 16.dp),
            )
            PlatformList(openLink)
            Spacer(Modifier.height(30.dp))
            SectionHeading("THE MUSIC", "Songs & releases")
            Spacer(Modifier.height(14.dp))
            if (ArtistCatalog.releases.isEmpty()) {
                EmptyCatalogCard(
                    title = "The playlist starts here",
                    detail = "Verified releases will appear here. Tap a service above to search for the artist.",
                )
            } else {
                ArtistCatalog.releases.forEach { release ->
                    ReleaseCard(release, openLink)
                    Spacer(Modifier.height(12.dp))
                }
            }
            Spacer(Modifier.height(30.dp))
            SectionHeading("WATCH", "Music videos")
            Spacer(Modifier.height(14.dp))
            if (ArtistCatalog.videos.isEmpty()) {
                EmptyCatalogCard(
                    title = "Watch on YouTube",
                    detail = "Explore official music videos and more from the artist.",
                    actionLabel = "Search YouTube",
                    onAction = {
                        val channel = ArtistCatalog.youtubeChannelUrl
                        if (channel != null) {
                            openLink(channel)
                        } else {
                            val youtube = ArtistCatalog.platforms.first()
                            openLink(ArtistCatalog.artistSearchUrl(youtube))
                        }
                    },
                )
            } else {
                ArtistCatalog.videos.forEach { video ->
                    VideoCard(video, openLink)
                    Spacer(Modifier.height(12.dp))
                }
            }
            Spacer(Modifier.height(30.dp))
            ArtistProfile()
            Spacer(Modifier.height(24.dp))
            Text(
                text = "GBL PAHADI MUSIC  •  OFFICIAL",
                color = Muted,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 26.dp),
            )
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Gold),
            contentAlignment = Alignment.Center,
        ) {
            Text("GBL", color = Night, fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text("GBL PAHADI MUSIC", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Text("GANESH SINGH BISHT  ·  OFFICIAL", color = Muted, fontSize = 10.sp, letterSpacing = 0.6.sp)
        }
    }
}

@Composable
private fun ArtistHero(onExplore: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF344A35), Color(0xFF1C2A20), Color(0xFF182219)),
                ),
            ),
    ) {
        MountainArt(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(22.dp),
        ) {
            Text(
                "SOUNDS FROM THE HILLS",
                color = Gold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "GBL\nPahadi Music",
                color = Cream,
                fontSize = 37.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                "GBL Ganesh Singh Bisht",
                color = Muted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            )
            Button(
                onClick = onExplore,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 11.dp),
            ) {
                Text("EXPLORE MUSIC", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                Text("  ↓", fontWeight = FontWeight.Bold)
            }
        }
        Text(
            "♪",
            color = Gold.copy(alpha = 0.9f),
            fontSize = 32.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(22.dp),
        )
    }
}

@Composable
private fun MountainArt(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val back = Path().apply {
            moveTo(0f, size.height * 0.56f)
            lineTo(size.width * 0.22f, size.height * 0.26f)
            lineTo(size.width * 0.42f, size.height * 0.56f)
            lineTo(size.width * 0.64f, size.height * 0.18f)
            lineTo(size.width, size.height * 0.58f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(back, Color(0xFF708069).copy(alpha = 0.42f))

        val front = Path().apply {
            moveTo(0f, size.height * 0.73f)
            lineTo(size.width * 0.3f, size.height * 0.43f)
            lineTo(size.width * 0.53f, size.height * 0.73f)
            lineTo(size.width * 0.79f, size.height * 0.38f)
            lineTo(size.width, size.height * 0.64f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(front, Color(0xFF101A14).copy(alpha = 0.77f))
        drawCircle(
            color = Gold.copy(alpha = 0.68f),
            radius = size.minDimension * 0.085f,
            center = Offset(size.width * 0.78f, size.height * 0.2f),
        )
    }
}

@Composable
private fun SectionHeading(kicker: String, title: String) {
    Column {
        Text(kicker, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(title, color = Cream, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PlatformList(onOpenLink: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ArtistCatalog.platforms.forEach { platform ->
            Surface(
                modifier = Modifier.clickable {
                    onOpenLink(ArtistCatalog.artistSearchUrl(platform))
                },
                shape = RoundedCornerShape(16.dp),
                color = CardGreen,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 17.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(platformMark(platform.name), color = Gold, fontWeight = FontWeight.Black, fontSize = 19.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(platform.name, color = Cream, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ReleaseCard(release: Release, onOpenLink: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardGreen),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF516443), Color(0xFF26352A)))),
                contentAlignment = Alignment.Center,
            ) {
                Text(release.artworkLabel, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(release.title, color = Cream, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(release.detail, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArtistCatalog.platforms.forEach { platform ->
                        val url = release.platformUrls[platform.name]
                            ?: platform.searchUrl("${ArtistCatalog.artistName} ${release.title}")
                        Text(
                            text = platform.name,
                            color = Gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenLink(url) }
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoCard(video: MusicVideo, onOpenLink: (String) -> Unit) {
    Card(
        modifier = Modifier.clickable { onOpenLink(video.youtubeUrl) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardGreen),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Forest),
                contentAlignment = Alignment.Center,
            ) {
                Text("▶", color = Gold, fontSize = 19.sp)
            }
            Spacer(Modifier.width(13.dp))
            Text(video.title, color = Cream, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EmptyCatalogCard(
    title: String,
    detail: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardGreen),
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(detail, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            if (actionLabel != null && onAction != null) {
                Text(
                    actionLabel.uppercase(),
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .clickable(onClick = onAction)
                        .padding(top = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun ArtistProfile() {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Forest),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("THE ARTIST", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(
                ArtistCatalog.artistName,
                color = Cream,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                "The official app for GBL Ganesh Singh Bisht—Kumauni Pahadi folk music, bhakti songs, music videos, and streaming links to your favorite platforms.",
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(top = 9.dp),
            )
        }
    }
}

private fun platformMark(name: String): String = when (name) {
    "YouTube" -> "▶"
    "Spotify" -> "◉"
    "JioSaavn" -> "J"
    "Apple Music" -> "♫"
    else -> "a"
}
