package com.example.a211140_harith_drnorizal_project1.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import com.example.a211140_harith_drnorizal_project1.R

// LAB 4: composable kecil dari Lab 3 dipindah ke sini supaya semua skrin boleh guna

// ruang kosong bawah setiap skrin supaya content tak tertutup dengan floating bottom nav
val BottomNavSpace = 110.dp

// 4500f jadi "4,500", 45.5f kekal "45.5"
fun formatLitres(value: Float): String =
    if (value % 1f == 0f) "%,d".format(value.toInt()) else "%,.1f".format(value)

// Untuk isi TextField goal: 4500f jadi "4500" (tanpa koma)
fun plainNumber(value: Float): String =
    if (value % 1f == 0f) value.toInt().toString() else value.toString()

fun formatRm(value: Double): String = "RM %.2f".format(value)

/* -------------------- LAB 4: TOP BAR -------------------- */
// Top bar untuk skrin selain Home. Butang back hanya keluar bila ada skrin sebelum ni dalam back stack.
@Composable
fun AquaTopBar(
    title: String,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val barShape = MaterialTheme.shapes.large.copy(
        topStart = CornerSize(0.dp),
        topEnd = CornerSize(0.dp)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(colors.primaryContainer)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canNavigateBack) {
            IconButton(onClick = navigateUp) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = colors.onPrimaryContainer
                )
            }
        } else {
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = title,
            color = colors.onPrimaryContainer,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
fun Chip(
    text: String,
    filled: Boolean,
    chipColor: Color,
    textColor: Color = chipColor,
    onClick: (() -> Unit)? = null      // LAB 4: null = chip biasa, tak boleh klik
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .then(
                if (filled) Modifier.background(chipColor)
                else Modifier.border(1.dp, chipColor, CircleShape)
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = textColor, style = MaterialTheme.typography.labelMedium)
    }
}

/* -------------------- LAB 3: ANIMATION HELPER -------------------- */
// Anak panah yang berpusing 180° bila kad dibuka
@Composable
fun ExpandIcon(expanded: Boolean, modifier: Modifier = Modifier) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "arrow rotation"
    )
    Icon(
        painter = painterResource(id = R.drawable.ic_expand_more),
        contentDescription = if (expanded) "Show less" else "Show more",
        tint = MaterialTheme.colorScheme.primary,
        modifier = modifier.rotate(rotation)
    )
}

// Spring yang sama macam codelab Woof: smooth, tak melantun
fun Modifier.smoothResize(): Modifier = this.animateContentSize(
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
)

// Satu baris label : nilai
@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Satu kotak statistik kecil (label + nilai)
@Composable
fun UsageStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
    }
}

// Progress bar custom (track + fill), guna kat Home dan Usage screen
@Composable
fun UsageProgressBar(progress: Float, barColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(10.dp)
                .clip(CircleShape)
                .background(barColor)
        )
    }
}

// Lencana kecil bulat (contoh "+5", "Paid")
@Composable
fun Badge(text: String, containerColor: Color, contentColor: Color) {
    Text(
        text = text,
        color = contentColor,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 2.dp)
    )
}

// ikon kecil dalam bulatan (guna dalam senarai)
@Composable
fun IconCircle(iconRes: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp)
        )
    }
}
