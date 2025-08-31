package com.keagan.plandemic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ------------------------------ palette ------------------------------ */

val Pink = Color(0xFFF58692)
val PinkDark = Color(0xFFE56377)
val Peach = Color(0xFFFFD6CF)
val Mint = Color(0xFFDFF3EA)
val Blue = Color(0xFFDDEBFF)
val Lav = Color(0xFFE9E0F6)
val Lemon = Color(0xFFFFF1B8)
val SoftWhite = Color(0xFFFDFDFE)
val CardBG = Color(0xFFFEFEFF)
val TextDark = Color(0xFF2C2C2C)
val Subtle = Color(0x99000000)

val PastelGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFFCCAD7), Color(0xFFDDE9FF)),
    startY = 0f,
    endY = Float.POSITIVE_INFINITY
)

/* -------------------------- backgrounds / cards -------------------------- */

@Composable
fun GradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PastelGradient)
    ) { content() }
}

/** Soft, rounded, slightly “neumorphic” container like in the mockups. */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    corner: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                spotColor = Color(0x1A000000),
                ambientColor = Color(0x07000000),
                shape = RoundedCornerShape(corner)
            ),
        color = CardBG,
        shape = RoundedCornerShape(corner),
        tonalElevation = 0.dp
    ) {
        Column(Modifier.padding(padding)) { content() }
    }
}

/* ------------------------------- chips ---------------------------------- */

@Composable
fun TagChip(text: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint,
        tonalElevation = 0.dp,
        modifier = modifier
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            fontSize = 12.sp,
            color = TextDark,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/* ------------------------------ segmented ------------------------------- */

@Immutable
data class SegmentedItem(val id: String, val label: String)

/** Pastel segmented tabs with no ripple, like the mockups. */
@Composable
fun SegmentedTabs(
    items: List<SegmentedItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0x22F58692))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = item.id == selectedId
            val bg = if (selected) SoftWhite else Color.Transparent
            val txt = if (selected) TextDark else Color(0xFF6F6F6F)

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) Color(0x0D000000) else Color.Transparent,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickableNoIndication { onSelect(item.id) }
            ) {
                Text(
                    item.label,
                    color = txt,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.width(6.dp))
        }
    }
}

/* -------------- helper: click without ripple (soft design) -------------- */

fun Modifier.clickableNoIndication(onClick: () -> Unit): Modifier = composed {
    clickable(
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
    ) { onClick() }
}

/* ------------------------------ stat pill ------------------------------- */

@Composable
fun StatPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    color: Color = Blue
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 0.dp,
        color = SoftWhite,
        shadowElevation = 6.dp
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(title, fontSize = 12.sp, color = Subtle)
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(10.dp))
            // tiny progress line (visual only)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x11000000))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.35f) // placeholder
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(color)
                )
            }
        }
    }
}

/* --------------------- bottom bar (used by scaffold) -------------------- */

/** Small wrapper so MainScaffold can pass icons without importing them here. */
@Immutable
class ImageVectorWrapper(val value: ImageVector)

/** Purple rounded “pill” bottom bar that matches the mockups. */
@Composable
fun PastelBottomBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    items: List<Pair<ImageVectorWrapper, String>>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF6B3DF2) // purple pill
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, (icon, label) ->
                    val selected = index == selectedIndex
                    val tint = if (selected) Color.White else Color(0xFFE7DFFF)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickableNoIndication { onSelect(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon.value,
                            contentDescription = label,
                            tint = tint
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(label, color = tint, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
