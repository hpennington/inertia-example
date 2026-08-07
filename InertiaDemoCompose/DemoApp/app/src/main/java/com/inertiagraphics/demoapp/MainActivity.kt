package com.inertiagraphics.demoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.inertiagraphics.inertia.InertiaContainer
import org.inertiagraphics.inertia.Inertia
import org.inertiagraphics.inertia.LocalInertia

private data class Theme(
    val name: String,
    val accent: Color,
    val accentSoft: Color,
) {
    val tint: Color get() = accent.copy(alpha = 0.10f)
}

private val palette = listOf(
    Theme("Graphite", Color(0xFF5856D6), Color(0xFF8C8AF0)),
    Theme("Amber", Color(0xFFFF9500), Color(0xFFFFBE5A)),
    Theme("Ocean", Color(0xFF007AFF), Color(0xFF5AAAFF)),
    Theme("Moss", Color(0xFF34A853), Color(0xFF78CD91)),
)

private val secondaryLabel = Color(0x993C3C43)
private val tertiaryLabel = Color(0x4D3C3C43)
private val separator = Color(0x2E3C3C43)
private val groupedBackground = Color(0xFFF2F2F7)

/// The demo column is the same width in all three runtimes, so a card
/// captured in one editor viewport is the same size as in the others.
/// Kept in sync with `ContentView.swift` and `App.tsx`.
private val contentWidth = 300.dp

/// The bar sits over the scroll rather than in it, so every screen's column
/// carries this much padding to keep its last control clear of it.
private val tabBarHeight = 64.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DemoRoot()
            }
        }
    }
}

/// Holds what the container is keyed on, so it has to live outside it: each
/// tab is its own hierarchy and the editor lists only the actionables on the
/// screen that is up. Matches `ContentView.swift`'s
/// `hierarchyId: "animation_\(selectedTab)"`.
@Composable
private fun DemoRoot() {
    var themeIndex by remember { mutableIntStateOf(0) }
    var selectedTab by remember { mutableIntStateOf(0) }

    InertiaContainer(
        dev = true,
        id = "animation",
        hierarchyId = "animation_$selectedTab",
        baseURL = "ws://127.0.0.1:8070"
    ) {
        DemoApp(
            themeIndex = themeIndex,
            onSelectTheme = { themeIndex = it },
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it }
        )
    }
}

@Composable
fun DemoApp(
    themeIndex: Int,
    onSelectTheme: (Int) -> Unit,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val theme = palette[themeIndex]
    val accent by animateColorAsState(theme.accent, tween(450), label = "accent")

    // Each tab starts at the top rather than inheriting the last one's offset.
    val scrollState = remember(selectedTab) { ScrollState(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(groupedBackground)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.28f),
                        accent.copy(alpha = 0.06f),
                        Color.Transparent,
                    )
                )
            )
    ) {
        // `verticalScroll` clips its content, and there is no flag to turn that
        // off — so it is the one thing in this app that can cut a shape, and
        // it is kept out here at full width for that reason. Sized to the
        // content column instead (which is what it used to be), it clipped at
        // the column's edge, and a backdrop authored wider than the card it
        // backs was cut well inside the screen. Out here the clip lands at the
        // window, which is where the SwiftUI demo's `ScrollView` lands too.
        //
        // The width belongs to the inner column now. Nothing between it and the
        // cards clips: `cardSurface`'s own `clip(shape)` rounds the card's
        // drawing, not the shapes, since the shape canvas is a sibling of the
        // content inside the actionable's box rather than a child of the card.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .width(contentWidth)
                    .padding(top = 20.dp, bottom = tabBarHeight + 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        theme = theme,
                        onCycleTheme = { onSelectTheme((themeIndex + 1) % palette.size) }
                    )
                    1 -> GalleryScreen(theme = theme)
                    2 -> ActivityScreen(theme = theme)
                    else -> ProfileScreen(
                        theme = theme,
                        themeIndex = themeIndex,
                        onSelectTheme = onSelectTheme
                    )
                }
            }
        }

        TabBar(
            theme = theme,
            selected = selectedTab,
            onSelect = onSelectTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// MARK: - Shared chrome

/// The one surface every card on every screen is drawn on, so the four tabs
/// read as one app. Mirrors `CardSurface` in `ContentView.swift`.
private fun Modifier.cardSurface(theme: Theme, cornerRadius: Dp = 20.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(14.dp, shape)
        .clip(shape)
        .background(Color.White)
        .background(theme.tint)
        .border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f)), shape)
}

@Composable
private fun SectionHeader(title: String, caption: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(text = title, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(
            text = caption,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = secondaryLabel
        )
    }
}

@Composable
private fun SymbolBadge(symbol: String, theme: Theme, size: Dp = 30.dp, shape: androidx.compose.ui.graphics.Shape = CircleShape) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(theme.accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, fontSize = 13.sp, color = theme.accent, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingRow(
    title: String,
    symbol: String,
    isChecked: Boolean,
    theme: Theme,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        SymbolBadge(symbol, theme, shape = RoundedCornerShape(9.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = theme.accent,
                checkedBorderColor = theme.accent
            )
        )
    }
}

// MARK: - Tab 1 · Home

/// Hero header, the two animated cards, and the trigger controls.
@Composable
private fun HomeScreen(theme: Theme, onCycleTheme: () -> Unit) {
    val inertia = LocalInertia.current

    // The cards play their track once and hold, rather than looping.
    LaunchedEffect(inertia) {
        inertia.isRepeating = false
    }

    Header(theme)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Inertia(id = "card0") {
            DemoCard(
                title = "Welcome",
                subtitle = "Tap trigger to animate.",
                theme = theme
            )
        }
        Inertia(id = "card1") {
            DemoCard(
                title = "Second Card",
                subtitle = "Same animation, own state.",
                theme = theme
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton(
            label = "Trigger Animation",
            icon = "▶",
            background = Brush.verticalGradient(listOf(theme.accentSoft, theme.accent)),
            foreground = Color.White,
            onClick = {
                inertia.restart("card0")
                inertia.restart("card1")
            }
        )
        PillButton(
            label = "Change Theme",
            icon = "🎨",
            background = SolidColor(Color.White.copy(alpha = 0.85f)),
            foreground = theme.accent,
            onClick = onCycleTheme
        )
    }
}

@Composable
private fun Header(theme: Theme) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Inertia(id = "person") {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(8.dp, CircleShape, spotColor = theme.accent)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(theme.accentSoft, theme.accent))),
                contentAlignment = Alignment.Center
            ) {
                Text("👤", fontSize = 26.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Inertia Demo",
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = theme.name,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                color = secondaryLabel
            )
        }
    }
}

@Composable
private fun DemoCard(title: String, subtitle: String, theme: Theme) {
    var isChecked by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(theme)
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", fontSize = 16.sp, color = theme.accent, fontWeight = FontWeight.SemiBold)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, fontSize = 13.sp, lineHeight = 18.sp, color = secondaryLabel)
            }
        }

        HorizontalDivider(color = separator)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isChecked) "Enabled" else "Disabled",
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
                color = if (isChecked) theme.accent else secondaryLabel
            )
            Switch(
                checked = isChecked,
                onCheckedChange = { isChecked = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = theme.accent,
                    checkedBorderColor = theme.accent
                )
            )
        }
    }
}

// MARK: - Tab 2 · Gallery

private data class Tile(val title: String, val asset: Int, val symbol: String)

private val galleryTiles = listOf(
    Tile("Studio", R.drawable.landing_image_1, "📷"),
    Tile("Harbor", R.drawable.landing_image_2, "🌊"),
    Tile("Atrium", R.drawable.landing_image_1, "🏛"),
    Tile("Dunes", R.drawable.landing_image_2, "🌅"),
)

/// Image-led layout: one wide feature tile over a two-column grid of thumbs.
@Composable
private fun GalleryScreen(theme: Theme) {
    val inertia = LocalInertia.current
    var selected by remember { mutableIntStateOf(0) }

    SectionHeader(title = "Gallery", caption = "${galleryTiles.size} captures · ${theme.name}")

    Inertia(id = "galleryFeature") {
        Column(modifier = Modifier
            .fillMaxWidth()
            .cardSurface(theme)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Image(
                    painter = painterResource(galleryTiles[selected].asset),
                    contentDescription = galleryTiles[selected].title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.5f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.55f)
                            )
                        )
                        .padding(14.dp)
                ) {
                    Text(
                        text = galleryTiles[selected].title,
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Featured",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                // The same `homeCard` actionable the SwiftUI demo's `CircleImage`
                // carries, nested inside the feature card's own actionable.
                Inertia(id = "homeCard") {
                    Image(
                        painter = painterResource(R.drawable.landing_image_2),
                        contentDescription = "Shot on Inertia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = "Shot on Inertia", fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Edited live in the canvas", fontSize = 12.sp, lineHeight = 17.sp, color = secondaryLabel)
                }
            }
        }
    }

    // Two fixed rows rather than a `LazyVerticalGrid`: this column is already
    // inside a `verticalScroll`, and a lazy list nested in one has no bounded
    // height to measure against.
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        galleryTiles.chunked(2).forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEachIndexed { columnIndex, tile ->
                    val index = rowIndex * 2 + columnIndex
                    Thumb(
                        tile = tile,
                        theme = theme,
                        isSelected = selected == index,
                        onClick = { selected = index },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    PillButton(
        label = "Replay Entrance",
        icon = "↺",
        background = SolidColor(Color.White.copy(alpha = 0.85f)),
        foreground = theme.accent,
        onClick = { inertia.restart("homeCard") }
    )
}

@Composable
private fun Thumb(
    tile: Tile,
    theme: Theme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .cardSurface(theme, cornerRadius = 16.dp)
            .border(
                BorderStroke(2.dp, if (isSelected) theme.accent else Color.Transparent),
                shape
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Image(
            painter = painterResource(tile.asset),
            contentDescription = tile.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(tile.symbol, fontSize = 11.sp, color = theme.accent)
            Text(tile.title, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// MARK: - Tab 3 · Activity

private val activityBars = listOf(
    "M" to 0.45f,
    "T" to 0.72f,
    "W" to 0.38f,
    "T" to 0.91f,
    "F" to 0.64f,
    "S" to 0.28f,
    "S" to 0.55f,
)

private data class FeedItem(val title: String, val detail: String, val symbol: String)

private val activityFeed = listOf(
    FeedItem("Keyframe added", "card0 · 2m ago", "➕"),
    FeedItem("Loop duration changed", "card1 · 18m ago", "⏱"),
    FeedItem("Shape recolored", "person · 1h ago", "🖌"),
)

/// Dashboard layout: stat pair, a bar chart built from plain boxes, and a feed.
@Composable
private fun ActivityScreen(theme: Theme) {
    val inertia = LocalInertia.current
    var range by remember { mutableIntStateOf(1) }

    /// The segmented control rescales the same series instead of shipping three
    /// data sets.
    fun scaled(value: Float): Float = when (range) {
        0 -> value * 0.55f
        2 -> minOf(1f, value * 1.25f)
        else -> value
    }

    SectionHeader(title = "Activity", caption = "Editor events this week")

    Inertia(id = "activityStats") {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Stat(value = "128", label = "Frames", symbol = "🗂", theme = theme, modifier = Modifier.weight(1f))
            Stat(value = "6.4s", label = "Loop", symbol = "🔁", theme = theme, modifier = Modifier.weight(1f))
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(theme)
            .padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0x1F787880))
                .padding(2.dp)
        ) {
            listOf("Day", "Week", "Month").forEachIndexed { index, label ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (range == index) Color.White else Color.Transparent)
                        .clickable { range = index }
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (range == index) theme.accent else secondaryLabel
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(118.dp)
        ) {
            activityBars.forEachIndexed { index, (day, value) ->
                val height by animateDpAsState(
                    targetValue = maxOf(6.dp, 96.dp * scaled(value)),
                    animationSpec = tween(350),
                    label = "bar$index"
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height)
                            .alpha(if (index == 3) 1f else 0.7f)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Brush.verticalGradient(listOf(theme.accentSoft, theme.accent)))
                    )
                    Text(day, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = secondaryLabel)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(theme)
            .padding(vertical = 4.dp)
    ) {
        activityFeed.forEachIndexed { index, item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                SymbolBadge(item.symbol, theme)

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(item.title, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(item.detail, fontSize = 12.sp, lineHeight = 17.sp, color = secondaryLabel)
                }

                Text("›", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = tertiaryLabel)
            }

            if (index < activityFeed.size - 1) {
                HorizontalDivider(color = separator, modifier = Modifier.padding(start = 46.dp))
            }
        }
    }

    PillButton(
        label = "Refresh",
        icon = "↻",
        background = Brush.verticalGradient(listOf(theme.accentSoft, theme.accent)),
        foreground = Color.White,
        onClick = { inertia.restart("activityStats") }
    )
}

@Composable
private fun Stat(
    value: String,
    label: String,
    symbol: String,
    theme: Theme,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .cardSurface(theme, cornerRadius = 16.dp)
            .padding(14.dp)
    ) {
        Text(symbol, fontSize = 14.sp, color = theme.accent)
        Text(value, fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, color = secondaryLabel)
    }
}

// MARK: - Tab 4 · Profile

/// Settings layout: centered avatar banner, theme swatches, grouped rows.
@Composable
private fun ProfileScreen(theme: Theme, themeIndex: Int, onSelectTheme: (Int) -> Unit) {
    val inertia = LocalInertia.current
    var repeats by remember { mutableStateOf(false) }
    var reduceMotion by remember { mutableStateOf(false) }
    var showsGrid by remember { mutableStateOf(true) }

    LaunchedEffect(inertia, repeats) {
        inertia.isRepeating = repeats
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .cardSurface(theme)
            .padding(vertical = 22.dp)
    ) {
        Inertia(id = "profileAvatar") {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(10.dp, CircleShape, spotColor = theme.accent)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(theme.accentSoft, theme.accent))),
                contentAlignment = Alignment.Center
            ) {
                Text("👤", fontSize = 36.sp)
            }
        }

        Text("Hayden", fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "Inertia · ${theme.name} theme",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = secondaryLabel
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            BannerStat("12", "Scenes", Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(separator)
            )
            BannerStat("48", "Shapes", Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(separator)
            )
            BannerStat("3", "Runtimes", Modifier.weight(1f))
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(theme)
            .padding(16.dp)
    ) {
        Text("Theme", fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, color = secondaryLabel)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            palette.forEachIndexed { index, item ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSelectTheme(index) }
                ) {
                    // The selection ring sits outside the swatch rather than on
                    // it, the way `.padding(-4)` puts it in `ContentView.swift`.
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .border(
                                BorderStroke(
                                    2.dp,
                                    if (themeIndex == index) item.accent else Color.Transparent
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(item.accentSoft, item.accent)))
                            .border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.3f)), CircleShape)
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(theme)
            .padding(vertical = 4.dp)
    ) {
        SettingRow("Repeat animations", "🔁", repeats, theme) { repeats = it }
        HorizontalDivider(color = separator, modifier = Modifier.padding(start = 46.dp))
        SettingRow("Reduce motion", "🚶", reduceMotion, theme) { reduceMotion = it }
        HorizontalDivider(color = separator, modifier = Modifier.padding(start = 46.dp))
        SettingRow("Show canvas grid", "▦", showsGrid, theme) { showsGrid = it }
    }

    PillButton(
        label = "Replay Avatar",
        icon = "✨",
        background = Brush.verticalGradient(listOf(theme.accentSoft, theme.accent)),
        foreground = Color.White,
        onClick = { inertia.restart("person") }
    )
}

@Composable
private fun BannerStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(value, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
        Text(label, fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, color = secondaryLabel)
    }
}

// MARK: - Tab bar

private val tabs = listOf(
    "Home" to "🏠",
    "Gallery" to "▦",
    "Activity" to "📊",
    "Profile" to "👤",
)

@Composable
private fun TabBar(
    theme: Theme,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(Color(0xF0F9F9F9))) {
        HorizontalDivider(color = separator)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(tabBarHeight)
        ) {
            tabs.forEachIndexed { index, (title, symbol) ->
                val isSelected = selected == index

                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) }
                        )
                        .wrapContentHeight(Alignment.CenterVertically)
                ) {
                    Text(symbol, fontSize = 20.sp, lineHeight = 22.sp, modifier = Modifier.alpha(if (isSelected) 1f else 0.55f))
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) theme.accent else secondaryLabel
                    )
                }
            }
        }
    }
}

@Composable
private fun PillButton(
    label: String,
    icon: String,
    background: Brush,
    foreground: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, tween(180), label = "pressScale")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(if (isPressed) 4.dp else 10.dp, CircleShape)
            .clip(CircleShape)
            .background(background)
            .border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f)), CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 14.dp)
    ) {
        Text(icon, fontSize = 15.sp, lineHeight = 21.sp, color = foreground)
        Text(label, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, color = foreground)
    }
}
