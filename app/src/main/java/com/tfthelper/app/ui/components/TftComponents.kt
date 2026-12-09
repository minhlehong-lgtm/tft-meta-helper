package com.tfthelper.app.ui.components

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Facebook
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tfthelper.app.R
import com.tfthelper.app.model.AuthorInfo
import com.tfthelper.app.model.BoardCell
import com.tfthelper.app.model.Champion
import com.tfthelper.app.model.PlacedUnit
import com.tfthelper.app.model.TftItem
import com.tfthelper.app.ui.theme.TftBgDark
import com.tfthelper.app.ui.theme.TftBorder
import com.tfthelper.app.ui.theme.TftGold
import com.tfthelper.app.ui.theme.TftSurface
import com.tfthelper.app.ui.theme.TftSurfaceAlt
import com.tfthelper.app.ui.theme.TftTeal
import com.tfthelper.app.ui.theme.TftTextSecondary
import com.tfthelper.app.ui.theme.costColor
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

val HexagonShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = size.width / 2f
    val ry = size.height / 2f
    for (i in 0 until 6) {
        val angle = Math.toRadians((60 * i - 30).toDouble())
        val px = cx + (rx * cos(angle)).toFloat()
        val py = cy + (ry * sin(angle)).toFloat()
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

@Composable
fun ChampionAvatar(
    champion: Champion,
    size: Dp = 44.dp,
    starLevel: Int = 0
) {
    val borderColor = costColor(champion.cost)
    val context = LocalContext.current
    Box(contentAlignment = Alignment.BottomCenter) {
        Surface(
            modifier = Modifier.size(size),
            shape = RoundedCornerShape(10.dp),
            color = borderColor.copy(alpha = 0.2f),
            border = BorderStroke(1.5.dp, borderColor)
        ) {
            if (champion.iconUrl.isNotBlank()) {
                AsyncImage(
                    model = remember(champion.iconUrl) {
                        ImageRequest.Builder(context)
                            .data(champion.iconUrl)
                            .size(128)
                            .build()
                    },
                    contentDescription = champion.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = champion.name.take(2).uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
        if (starLevel in 1..3) {
            Row(
                modifier = Modifier
                    .background(Color(0xCC0D111A), RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                repeat(starLevel) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = TftGold,
                        modifier = Modifier.size(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HexBoardGrid(
    units: Map<BoardCell, PlacedUnit>,
    selectedCell: BoardCell? = null,
    interactive: Boolean = true,
    itemMap: Map<String, TftItem> = emptyMap(),
    highlightedDropCell: BoardCell? = null,
    onCellBoundsChanged: (BoardCell, Rect) -> Unit = { _, _ -> },
    onCellClick: (BoardCell) -> Unit = {},
    onMoveOrSwap: (BoardCell, BoardCell) -> Unit = { _, _ -> }
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val currentUnits by rememberUpdatedState(units)
    var draggingFrom by remember { mutableStateOf<BoardCell?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var hoverCell by remember { mutableStateOf<BoardCell?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(TftSurface, RoundedCornerShape(12.dp))
            .padding(horizontal = 3.dp, vertical = 8.dp)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        // 7.52 cột để ô lục giác to rõ tối đa trên màn hình dọc
        val hexWidthPx = totalWidthPx / 7.52f
        val hexHeightPx = hexWidthPx * 1.16f
        val rowStepPx = hexHeightPx * 0.77f
        val totalHeightDp = with(density) { (rowStepPx * 3 + hexHeightPx).toDp() }
        val hexWidthDp = with(density) { hexWidthPx.toDp() }
        val hexHeightDp = with(density) { hexHeightPx.toDp() }

        fun cellCenterPx(cell: BoardCell): Offset {
            val rowOffset = if (cell.row % 2 == 1) hexWidthPx * 0.5f else 0f
            val x = cell.col * hexWidthPx + rowOffset + hexWidthPx / 2f
            val y = cell.row * rowStepPx + hexHeightPx / 2f
            return Offset(x, y)
        }

        fun nearestCell(point: Offset): BoardCell? {
            var best: BoardCell? = null
            var bestDist = Float.MAX_VALUE
            for (r in 0 until 4) {
                for (c in 0 until 7) {
                    val cell = BoardCell(r, c)
                    val center = cellCenterPx(cell)
                    val dist = hypot(point.x - center.x, point.y - center.y)
                    if (dist < bestDist && dist < hexWidthPx * 0.72f) {
                        bestDist = dist
                        best = cell
                    }
                }
            }
            return best
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeightDp)
        ) {
            for (row in 0 until 4) {
                for (col in 0 until 7) {
                    val cell = BoardCell(row, col)
                    val unit = units[cell]
                    val isSelected = selectedCell == cell
                    val isHovered = (hoverCell == cell && draggingFrom != null && draggingFrom != cell) || (highlightedDropCell == cell)
                    val isDraggingSource = draggingFrom == cell

                    val rowOffsetPx = if (row % 2 == 1) hexWidthPx * 0.5f else 0f
                    val xPx = (col * hexWidthPx + rowOffsetPx).roundToInt()
                    val yPx = (row * rowStepPx).roundToInt()

                    val borderColor = when {
                        isHovered -> TftTeal
                        isSelected -> TftGold
                        unit != null -> costColor(unit.champion.cost)
                        else -> Color(0xFF2D3648)
                    }
                    val fillColor = when {
                        isHovered -> TftTeal.copy(alpha = 0.28f)
                        unit != null && !isDraggingSource -> costColor(unit.champion.cost).copy(alpha = 0.25f)
                        else -> TftSurfaceAlt
                    }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(xPx, yPx) }
                            .width(hexWidthDp)
                            .height(hexHeightDp)
                            .padding(1.5.dp)
                            .onGloballyPositioned { coords ->
                                onCellBoundsChanged(cell, coords.boundsInWindow())
                            }
                            .then(
                                if (interactive) {
                                    Modifier
                                        .clickable { onCellClick(cell) }
                                        .pointerInput(cell) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    if (currentUnits.containsKey(cell)) {
                                                        draggingFrom = cell
                                                        dragOffset = Offset.Zero
                                                        hoverCell = cell
                                                    }
                                                },
                                                onDrag = { change, dragAmount ->
                                                    if (draggingFrom != null) {
                                                        change.consume()
                                                        dragOffset += dragAmount
                                                        val currentCenter = cellCenterPx(cell) + dragOffset
                                                        hoverCell = nearestCell(currentCenter)
                                                    }
                                                },
                                                onDragEnd = {
                                                    val from = draggingFrom
                                                    val target = hoverCell
                                                    if (from != null && target != null && target != from) {
                                                        onMoveOrSwap(from, target)
                                                    }
                                                    draggingFrom = null
                                                    hoverCell = null
                                                    dragOffset = Offset.Zero
                                                },
                                                onDragCancel = {
                                                    draggingFrom = null
                                                    hoverCell = null
                                                    dragOffset = Offset.Zero
                                                }
                                            )
                                        }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ảnh mặt tướng tràn kín 100% ô lục giác khi ô có tướng
                        if (unit != null && !isDraggingSource && unit.champion.iconUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(1.5.dp)
                                    .clip(HexagonShape)
                            ) {
                                AsyncImage(
                                    model = remember(unit.champion.iconUrl) {
                                        ImageRequest.Builder(context)
                                            .data(unit.champion.iconUrl)
                                            .size(160)
                                            .build()
                                    },
                                    contentDescription = unit.champion.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color(0x22000000), Color(0x11000000), Color(0xCC0D111A))
                                            )
                                        )
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(1.5.dp)
                                    .clip(HexagonShape)
                                    .background(fillColor)
                            )
                        }

                        // Viền lục giác sắc nét phía trên
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val rx = size.width / 2f - 2f
                            val ry = size.height / 2f - 2f
                            val path = Path().apply {
                                for (i in 0 until 6) {
                                    val angle = Math.toRadians((60 * i - 30).toDouble())
                                    val px = cx + (rx * cos(angle)).toFloat()
                                    val py = cy + (ry * sin(angle)).toFloat()
                                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                                }
                                close()
                            }
                            drawPath(
                                path,
                                color = borderColor,
                                style = Stroke(width = if (isSelected || isHovered || unit != null) 5f else 2.2f)
                            )
                        }

                        if (unit != null && !isDraggingSource) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 4.dp, horizontal = 3.dp)
                            ) {
                                // Cấp sao ở mép trên
                                Text(
                                    text = "★".repeat(unit.starLevel),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unit.starLevel == 3) TftTeal else TftGold,
                                    maxLines = 1,
                                    modifier = Modifier.align(Alignment.TopCenter)
                                )

                                // Tên tướng & tối đa 3 icon trang bị ở nửa dưới
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                ) {
                                    Text(
                                        text = unit.champion.name,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .background(Color(0x99000000), RoundedCornerShape(3.dp))
                                            .padding(horizontal = 3.dp)
                                    )
                                    if (unit.itemIds.isNotEmpty()) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                                            modifier = Modifier.padding(top = 1.5.dp)
                                        ) {
                                            unit.itemIds.take(3).forEach { iid ->
                                                val item = itemMap[iid]
                                                if (item != null && item.iconUrl.isNotBlank()) {
                                                    AsyncImage(
                                                        model = remember(item.iconUrl) {
                                                            ImageRequest.Builder(context)
                                                                .data(item.iconUrl)
                                                                .size(64)
                                                                .build()
                                                        },
                                                        contentDescription = item.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(13.dp)
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .border(0.7.dp, TftGold, RoundedCornerShape(2.dp))
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TftMotionSplash() {
    val logoScale = remember { Animatable(0.55f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    LaunchedEffect(Unit) {
        textAlpha.animateTo(1f, animationSpec = tween(650, delayMillis = 180, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        textOffsetY.animateTo(0f, animationSpec = tween(650, delayMillis = 180, easing = FastOutSlowInEasing))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "hexRing")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF282B3A), TftBgDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(144.dp)) {
                // Vòng sáng Hextech xoay mượt xung quanh logo Teemo
                Canvas(
                    modifier = Modifier
                        .size(138.dp)
                        .rotate(ringRotation)
                ) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(TftGold, TftTeal, Color.Transparent, TftGold)
                        ),
                        style = Stroke(width = 3.5.dp.toPx())
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_teemo),
                    contentDescription = "TFT Meta Helper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(106.dp)
                        .scale(logoScale.value)
                        .clip(CircleShape)
                        .border(2.dp, TftGold, CircleShape)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .offset(y = textOffsetY.value.dp)
            ) {
                Text(
                    text = "TFT META HELPER",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = TftGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mùa 19 • Nhạc Hội Muôn Màu",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TftTeal,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "by ${AuthorInfo.AUTHOR_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TftTextSecondary
                )
            }
        }
    }
}

@Composable
fun AuthorProfileDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TftSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_teemo),
                    contentDescription = AuthorInfo.AUTHOR_NAME,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, TftGold, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = AuthorInfo.AUTHOR_NAME,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TftGold
                    )
                    Text(
                        text = "Riot ID: ${AuthorInfo.RIOT_ID}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TftTeal
                    )
                    Text(
                        text = AuthorInfo.APP_VERSION,
                        style = MaterialTheme.typography.labelSmall,
                        color = TftTextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = AuthorInfo.INTRO_TEXT,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE5E7EB)
                )

                Surface(
                    color = TftSurfaceAlt,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = AuthorInfo.DISCLAIMER,
                        style = MaterialTheme.typography.labelMedium,
                        color = TftGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                HorizontalDivider(color = TftBorder)

                Button(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AuthorInfo.FACEBOOK_URL))
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, "Không tìm thấy trình duyệt mở Facebook", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Facebook,
                        contentDescription = "Facebook",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Facebook của ${AuthorInfo.AUTHOR_NAME}", color = Color.White)
                }

                OutlinedButton(
                    onClick = {
                        val subject = Uri.encode("[TFT Meta Helper] Góp ý / Báo lỗi")
                        val body = Uri.encode(
                            "Chào ${AuthorInfo.AUTHOR_NAME},\n\n" +
                                "Nội dung góp ý / lỗi gặp phải:\n- \n\n" +
                                "--- Thông tin thiết bị ---\n" +
                                "Máy: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                                "Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\n" +
                                "Phiên bản app: ${AuthorInfo.APP_VERSION}"
                        )
                        val mailUri = Uri.parse("mailto:${AuthorInfo.FEEDBACK_EMAIL}?subject=$subject&body=$body")
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_SENDTO, mailUri))
                        }.onFailure {
                            Toast.makeText(
                                context,
                                "Hãy gửi góp ý về: ${AuthorInfo.FEEDBACK_EMAIL}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    border = BorderStroke(1.dp, TftTeal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = "Báo lỗi / Góp ý",
                        tint = TftTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Góp ý & Báo lỗi (Email)", color = TftTeal)
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
