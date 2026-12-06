package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

private val PixelBg = Color(0xFF000000)
private val PixelPanelBg = Color(0xFF0D0D0D)
private val MatrixCellOff = Color(0xFF171717)
private val MatrixCellOn = Color(0xFFECECEC)
private val MatrixCellCore = Color(0xFFFFFFFF)

// Inverted monochrome Minesweeper palette matching dot-matrix photo:
// Unrevealed tiles = White; Flags = Black on White; Revealed tiles = Black with White numbers
private val TileWhite = Color(0xFFECECEC)
private val TileWhiteHighlight = Color(0xFFFFFFFF)
private val TileWhiteShadow = Color(0xFFBDBDBD)
private val TileBlack = Color(0xFF080808)
private val TileBlackBorder = Color(0xFF282828)

private val PixelBoneWhite = Color(0xFFF2F2F2)
private val PixelBoneMid = Color(0xFFB5B5B5)
private val PixelOutline = Color(0xFF050505)
private val PixelMuted = Color(0xFF8C8C8C)
private val PixelBorderDim = Color(0xFF2E2E2E)

// 11x11 Pixel Flag Sprite
private val PIXEL_FLAG_SPRITE = listOf(
    "  ..       ",
    "  .##..    ",
    "  .####..  ",
    "  .######. ",
    "  .####..  ",
    "  .##..    ",
    "  .#.      ",
    "  .#.      ",
    "  .#.      ",
    " .===.     ",
    " .....     "
)

// 11x11 Pixel Bomb Sprite
private val PIXEL_BOMB_SPRITE = listOf(
    "       # # ",
    "      .=.  ",
    "     ..    ",
    "   ......  ",
    "  .======. ",
    " .##====--. ",
    " .##===---.",
    " .=====---.",
    " .====----.",
    "  .------. ",
    "   ......  "
)

// Mini 8x8 pixel bomb/mine for board cells
private val MINI_MINE_SPRITE = listOf(
    " #  #  #",
    "  ....  ",
    " .##==. ",
    "#.====.#",
    " .==--. ",
    " .----. ",
    "  ....  ",
    " #    # "
)

// Mini 8x8 solid black flag for white tiles (always high-contrast solid black)
private val MINI_BLACK_FLAG_SPRITE = listOf(
    " ..     ",
    " .XXXX. ",
    " .XXXXX.",
    " .XXXX. ",
    " ..     ",
    " ..     ",
    "....    ",
    "......  "
)

@Composable
fun ZenPixelErrorPage(
    failedUrl: String,
    errorCodeLabel: String = "ERR_404 // NO_INTERNET",
    errorTitle: String = "NO INTERNET CONNECTION",
    errorSummary: String = "SIGNAL FLATLINED IN DEEP STATIC. CHECK YOUR CONNECTION OR TAP THE 404 MATRIX.",
    canGoBack: Boolean = false,
    onRetry: () -> Unit,
    onGoBack: (() -> Unit)? = null,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    var isGameOpen by remember { mutableStateOf(false) }
    var gameState by remember(failedUrl) {
        mutableStateOf(ZenMinesweeperEngine.createInitialState(rows = 8, cols = 8, mineCount = 10))
    }

    // Subtle analog CRT monochrome noise frames (4 cached tiles cycled slowly)
    val noiseTiles = remember { createMonochromeNoiseTiles(tileCount = 4, sizePx = 96) }
    var noiseFrameIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(150L)
            noiseFrameIdx = (noiseFrameIdx + 1) % noiseTiles.size
        }
    }

    // Dot-matrix 3-grid animation loop: 4 0 4 left-to-right -> blink once -> kaomojis -> icons -> restart
    val playlist = ZenDotMatrixArtwork.DEFAULT_PLAYLIST
    var matrixFrameIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            val currentFrame = playlist[matrixFrameIndex]
            delay(currentFrame.durationMs)
            matrixFrameIndex = (matrixFrameIndex + 1) % playlist.size
        }
    }

    val activeMatrixFrame = when {
        isGameOpen && gameState.status == MinesweeperStatus.WON -> ZenDotMatrixArtwork.WIN_FRAME
        isGameOpen && gameState.status == MinesweeperStatus.LOST -> ZenDotMatrixArtwork.LOST_FRAME
        else -> playlist[matrixFrameIndex]
    }

    // Elapsed Minesweeper timer while PLAYING
    LaunchedEffect(isGameOpen, gameState.status) {
        while (isGameOpen && gameState.status == MinesweeperStatus.PLAYING) {
            delay(1000L)
            gameState = gameState.copy(
                elapsedSeconds = (gameState.elapsedSeconds + 1).coerceAtMost(999)
            )
        }
    }

    val openProgress by animateFloatAsState(
        targetValue = if (isGameOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "matrix_minesweeper_expand"
    )

    val matrixGridSize by animateDpAsState(
        targetValue = if (isGameOpen) 56.dp else 88.dp,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "matrix_grid_size"
    )
    val matrixSpacing by animateDpAsState(
        targetValue = if (isGameOpen) 10.dp else 18.dp,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "matrix_grid_spacing"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(PixelBg)
            .testTag("zen_pixel_404_page")
    ) {
        // Layer 1: Monochrome CRT scanlines + animated pixel static noise overlay
        val activeNoiseTile = noiseTiles[noiseFrameIdx]
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pixel_noise_canvas")
        ) {
            var y = 0f
            while (y < size.height) {
                drawRect(
                    color = Color.White.copy(alpha = 0.022f),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, 1.5f)
                )
                y += 6f
            }
            val tileDrawPx = (activeNoiseTile.width * 2.5f).roundToInt().coerceAtLeast(64)
            var ty = 0
            while (ty < size.height) {
                var tx = 0
                while (tx < size.width) {
                    drawImage(
                        image = activeNoiseTile,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(activeNoiseTile.width, activeNoiseTile.height),
                        dstOffset = IntOffset(tx, ty),
                        dstSize = IntSize(tileDrawPx, tileDrawPx),
                        alpha = 0.24f,
                        filterQuality = FilterQuality.None
                    )
                    tx += tileDrawPx
                }
                ty += tileDrawPx
            }
        }

        val maxBoardWidth = min(maxWidth.value - 28f, 344f).coerceAtLeast(224f).dp
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PixelTagBar(
                    label = errorCodeLabel.uppercase(),
                    modifier = Modifier.testTag("error_page_badge")
                )

                Spacer(modifier = Modifier.height(if (isGameOpen) 12.dp else 24.dp))

                // 3 x (5x5) Glowing Dot-Matrix LED Centerpiece (matches photo aesthetic)
                Row(
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = if (isGameOpen) "Toggle Minesweeper grid" else "Open Minesweeper",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isGameOpen = !isGameOpen
                            }
                        )
                        .padding(vertical = 6.dp, horizontal = 8.dp)
                        .semantics {
                            contentDescription = if (isGameOpen) {
                                "Animated 404 dot matrix display. Tap to hide Minesweeper."
                            } else {
                                "Animated 404 dot matrix display. Tap to open Minesweeper."
                            }
                        }
                        .testTag("error_page_matrix_trigger"),
                    horizontalArrangement = Arrangement.spacedBy(matrixSpacing, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DotMatrix5x5Panel(
                        pattern = activeMatrixFrame.left,
                        panelSize = matrixGridSize,
                        modifier = Modifier.testTag("matrix_grid_left")
                    )
                    DotMatrix5x5Panel(
                        pattern = activeMatrixFrame.center,
                        panelSize = matrixGridSize,
                        modifier = Modifier.testTag("matrix_grid_center")
                    )
                    DotMatrix5x5Panel(
                        pattern = activeMatrixFrame.right,
                        panelSize = matrixGridSize,
                        modifier = Modifier.testTag("matrix_grid_right")
                    )
                }

                // Expandable Minesweeper Board & LED HUD controls
                if (openProgress > 0.05f) {
                    val boardAlpha = ((openProgress - 0.1f) / 0.9f).coerceIn(0f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(boardAlpha)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Top HUD bar: Mine counter | Centered Flag & Bomb Toggles | Elapsed Timer
                        Row(
                            modifier = Modifier
                                .widthIn(max = maxBoardWidth)
                                .fillMaxWidth()
                                .background(PixelPanelBg)
                                .border(1.5.dp, PixelBorderDim)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("minesweeper_hud_bar"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PixelHudBadge(
                                text = "M:%02d".format(gameState.remainingMines.coerceAtLeast(0)),
                                modifier = Modifier.testTag("minesweeper_mine_counter")
                            )

                            Row(
                                modifier = Modifier.testTag("minesweeper_tool_buttons_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PixelToolToggleButton(
                                    isSelected = gameState.toolMode == MinesweeperToolMode.FLAG,
                                    sprite = PIXEL_FLAG_SPRITE,
                                    contentDesc = "Flag mode",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        gameState = ZenMinesweeperEngine.setToolMode(
                                            gameState,
                                            MinesweeperToolMode.FLAG
                                        )
                                    },
                                    modifier = Modifier.testTag("minesweeper_flag_button")
                                )
                                PixelToolToggleButton(
                                    isSelected = gameState.toolMode == MinesweeperToolMode.BOMB,
                                    sprite = PIXEL_BOMB_SPRITE,
                                    contentDesc = "Bomb dig mode",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        gameState = ZenMinesweeperEngine.setToolMode(
                                            gameState,
                                            MinesweeperToolMode.BOMB
                                        )
                                    },
                                    modifier = Modifier.testTag("minesweeper_bomb_button")
                                )
                            }

                            PixelHudBadge(
                                text = "%03dS".format(gameState.elapsedSeconds),
                                modifier = Modifier.testTag("minesweeper_timer")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .size(maxBoardWidth, maxBoardWidth * openProgress)
                                .clipToBounds()
                                .testTag("minesweeper_grid_container"),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelMinesweeperBoard(
                                state = gameState,
                                boardSide = maxBoardWidth,
                                onCellTap = { r, c ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    gameState = ZenMinesweeperEngine.onCellTap(gameState, r, c)
                                },
                                onCellLongPress = { r, c ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    gameState = ZenMinesweeperEngine.toggleFlag(gameState, r, c)
                                }
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isGameOpen,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(140))
                ) {
                    val statusCopy = when (gameState.status) {
                        MinesweeperStatus.READY -> "MODE: ${gameState.toolMode.name} • TAP WHITE TILE TO DIG"
                        MinesweeperStatus.PLAYING -> if (gameState.toolMode == MinesweeperToolMode.FLAG) {
                            "FLAG MODE • TAP WHITE TILE TO MARK"
                        } else {
                            "BOMB MODE • LONG-PRESS TO FLAG"
                        }
                        MinesweeperStatus.WON -> "CLEARED! ALL MINES ISOLATED"
                        MinesweeperStatus.LOST -> "BOOM // SIGNAL SEVERED"
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = statusCopy,
                            color = if (gameState.status == MinesweeperStatus.WON) PixelBoneWhite else PixelBoneMid,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("minesweeper_status_text")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PixelActionButton(
                                text = "NEW GAME",
                                filled = gameState.status == MinesweeperStatus.WON || gameState.status == MinesweeperStatus.LOST,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    gameState = ZenMinesweeperEngine.createInitialState(
                                        rows = 8,
                                        cols = 8,
                                        mineCount = 10
                                    )
                                },
                                modifier = Modifier.testTag("minesweeper_new_game_button")
                            )
                            PixelActionButton(
                                text = "CLOSE GRID",
                                filled = false,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isGameOpen = false
                                },
                                modifier = Modifier.testTag("minesweeper_close_button")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isGameOpen) 14.dp else 26.dp))

                Text(
                    text = errorTitle.uppercase(),
                    color = PixelBoneWhite,
                    fontFamily = FontFamily.Monospace,
                    fontSize = if (isGameOpen) 15.sp else 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("error_page_title")
                )

                if (!isGameOpen) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorSummary.uppercase(),
                        color = PixelBoneMid,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .testTag("error_page_summary")
                    )

                    if (failedUrl.isNotBlank() && !failedUrl.startsWith("zen://")) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PixelPanelBg)
                                .border(1.dp, PixelBorderDim)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = failedUrl,
                                color = PixelMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("error_page_url")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "[ TAP THE 404 GRID TO PLAY MINESWEEPER ]",
                        color = PixelMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("error_page_matrix_hint")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelActionButton(
                        text = "TRY AGAIN",
                        filled = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRetry()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("error_page_try_again_button")
                    )
                    if (canGoBack && onGoBack != null) {
                        PixelActionButton(
                            text = "GO BACK",
                            filled = false,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onGoBack()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("error_page_back_button")
                        )
                    } else if (!failedUrl.equals("zen://home", ignoreCase = true)) {
                        PixelActionButton(
                            text = "HOME",
                            filled = false,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onGoHome()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("error_page_home_button")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders one 5x5 LED square-cell matrix matching the reference photo:
 * off cells are dark charcoal squares; lit cells are glowing white squares
 * casting a subtle soft radial bloom onto immediately adjacent cells.
 */
@Composable
private fun DotMatrix5x5Panel(
    pattern: List<String>,
    panelSize: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(panelSize)) {
        val gridDim = 5
        val gap = (size.width * 0.045f).coerceAtLeast(1.5f)
        val cellSide = (size.width - gap * (gridDim - 1)) / gridDim

        // First draw soft white LED bloom centered behind each lit cell
        for (r in 0 until gridDim) {
            val rowStr = pattern.getOrElse(r) { "00000" }
            for (c in 0 until gridDim) {
                if (rowStr.getOrNull(c) == '1') {
                    val cx = c * (cellSide + gap) + cellSide / 2f
                    val cy = r * (cellSide + gap) + cellSide / 2f
                    val radius = cellSide * 1.45f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        // Then draw crisp 5x5 square LED cells on top
        for (r in 0 until gridDim) {
            val rowStr = pattern.getOrElse(r) { "00000" }
            for (c in 0 until gridDim) {
                val lit = rowStr.getOrNull(c) == '1'
                val x = c * (cellSide + gap)
                val y = r * (cellSide + gap)
                if (lit) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(MatrixCellCore, MatrixCellOn),
                            center = Offset(x + cellSide / 2f, y + cellSide / 2f),
                            radius = cellSide * 0.85f
                        ),
                        topLeft = Offset(x, y),
                        size = Size(cellSide, cellSide)
                    )
                } else {
                    // Unlit cell gently catches light from adjacent lit neighbors
                    val adjacentLit = hasAdjacentLitCell(pattern, r, c)
                    drawRect(
                        color = if (adjacentLit) Color(0xFF212121) else MatrixCellOff,
                        topLeft = Offset(x, y),
                        size = Size(cellSide, cellSide)
                    )
                }
            }
        }
    }
}

private fun hasAdjacentLitCell(pattern: List<String>, row: Int, col: Int): Boolean {
    for (dr in -1..1) {
        for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val nr = row + dr
            val nc = col + dc
            if (nr in 0..4 && nc in 0..4 && pattern.getOrNull(nr)?.getOrNull(nc) == '1') {
                return true
            }
        }
    }
    return false
}

@Composable
private fun PixelTagBar(
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(PixelPanelBg)
            .border(2.dp, PixelBoneWhite)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = PixelBoneWhite,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
private fun PixelHudBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(PixelBg)
            .border(1.5.dp, PixelBoneMid)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = PixelBoneWhite,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun PixelActionButton(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (filled) PixelBoneWhite else PixelPanelBg
    val fg = if (filled) PixelBg else PixelBoneWhite
    val borderColor = if (filled) PixelBoneMid else PixelBoneWhite

    Box(
        modifier = modifier
            .height(48.dp)
            .background(bg)
            .border(2.dp, borderColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.1.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun PixelToolToggleButton(
    isSelected: Boolean,
    sprite: List<String>,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isSelected) PixelBoneWhite else TileBlack
    val border = if (isSelected) PixelBoneWhite else PixelBoneMid

    Box(
        modifier = modifier
            .size(48.dp)
            .background(bg)
            .border(2.dp, border)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            drawPixelSprite(
                sprite = sprite,
                topLeft = Offset.Zero,
                pixelSize = size.width / sprite[0].length,
                invertWhiteAndOutline = isSelected
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PixelMinesweeperBoard(
    state: MinesweeperGameState,
    boardSide: Dp,
    onCellTap: (row: Int, col: Int) -> Unit,
    onCellLongPress: (row: Int, col: Int) -> Unit
) {
    val cellGap = 3.dp
    val innerSide = boardSide - 8.dp
    val cellSize = ((innerSide - cellGap * (state.cols - 1)) / state.cols).coerceAtLeast(24.dp)

    Box(
        modifier = Modifier
            .size(boardSide)
            .background(TileBlack)
            .border(2.dp, PixelBoneWhite)
            .padding(4.dp)
            .testTag("minesweeper_board"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(cellGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (r in 0 until state.rows) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(cellGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0 until state.cols) {
                        val cell = state.cellAt(r, c) ?: MinesweeperCell(r, c)
                        PixelMinesweeperTile(
                            cell = cell,
                            tileSize = cellSize,
                            onTap = { onCellTap(r, c) },
                            onLongPress = { onCellLongPress(r, c) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PixelMinesweeperTile(
    cell: MinesweeperCell,
    tileSize: Dp,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    // Unrevealed tiles = White tiles; Revealed tiles = Black tiles
    val bgColor = when {
        cell.isRevealed -> TileBlack
        else -> TileWhite
    }

    Box(
        modifier = Modifier
            .size(tileSize)
            .background(bgColor)
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress,
                onClickLabel = "Reveal or flag tile (${cell.row},${cell.col})"
            )
            .testTag("minesweeper_cell_${cell.row}_${cell.col}"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val b = (size.width * 0.08f).coerceIn(1.5f, 3f)
            if (!cell.isRevealed) {
                // White LED-style square tile with subtle crisp highlight & shadow bevel
                drawRect(TileWhiteHighlight, Offset(0f, 0f), Size(size.width, b))
                drawRect(TileWhiteHighlight, Offset(0f, 0f), Size(b, size.height))
                drawRect(TileWhiteShadow, Offset(0f, size.height - b), Size(size.width, b))
                drawRect(TileWhiteShadow, Offset(size.width - b, 0f), Size(b, size.height))
                if (cell.isFlagged) {
                    // Black flag on white tile
                    val pad = size.width * 0.22f
                    val px = (size.width - pad * 2f) / MINI_BLACK_FLAG_SPRITE[0].length
                    drawPixelSprite(
                        sprite = MINI_BLACK_FLAG_SPRITE,
                        topLeft = Offset(pad, pad),
                        pixelSize = px
                    )
                }
            } else {
                // Revealed black tile with subtle dark outline (bright white outline if detonated mine)
                val outlineColor = if (cell.isDetonated) Color.White else TileBlackBorder
                val strokeW = if (cell.isDetonated) 3f else 1.5f
                drawRect(outlineColor, Offset(0f, 0f), Size(size.width, strokeW))
                drawRect(outlineColor, Offset(0f, 0f), Size(strokeW, size.height))
                drawRect(outlineColor, Offset(0f, size.height - strokeW), Size(size.width, strokeW))
                drawRect(outlineColor, Offset(size.width - strokeW, 0f), Size(strokeW, size.height))
                if (cell.isMine) {
                    val pad = size.width * 0.18f
                    val px = (size.width - pad * 2f) / MINI_MINE_SPRITE[0].length
                    drawPixelSprite(
                        sprite = MINI_MINE_SPRITE,
                        topLeft = Offset(pad, pad),
                        pixelSize = px,
                        invertWhiteAndOutline = false
                    )
                }
            }
        }

        // White numbers on black tiles
        if (cell.isRevealed && !cell.isMine && cell.adjacentMines > 0) {
            Text(
                text = cell.adjacentMines.toString(),
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.testTag("minesweeper_count_${cell.row}_${cell.col}")
            )
        }
    }
}

private fun DrawScope.drawPixelSprite(
    sprite: List<String>,
    topLeft: Offset,
    pixelSize: Float,
    invertWhiteAndOutline: Boolean = false
) {
    for (r in sprite.indices) {
        val line = sprite[r]
        for (c in line.indices) {
            val ch = line[c]
            val color = when (ch) {
                '#' -> if (invertWhiteAndOutline) PixelOutline else PixelBoneWhite
                '=' -> if (invertWhiteAndOutline) Color(0xFF4A4A4A) else PixelBoneMid
                '-' -> if (invertWhiteAndOutline) PixelBoneMid else Color(0xFF5D5D5D)
                '.' -> if (invertWhiteAndOutline) PixelBoneWhite else PixelOutline
                'X' -> PixelBg
                else -> null
            } ?: continue
            drawPixelBlock(
                x = topLeft.x + c * pixelSize,
                y = topLeft.y + r * pixelSize,
                w = pixelSize + 0.55f,
                h = pixelSize + 0.55f,
                color = color
            )
        }
    }
}

private fun DrawScope.drawPixelBlock(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    color: Color
) {
    drawRect(
        color = color,
        topLeft = Offset(floor(x), floor(y)),
        size = Size(w, h)
    )
}

private fun createMonochromeNoiseTiles(tileCount: Int, sizePx: Int): List<ImageBitmap> {
    val result = ArrayList<ImageBitmap>(tileCount)
    for (t in 0 until tileCount) {
        val rng = Random(404_1337L + t * 97L)
        val pixels = IntArray(sizePx * sizePx)
        for (i in pixels.indices) {
            val roll = rng.nextInt(100)
            pixels[i] = when {
                roll < 9 -> android.graphics.Color.argb(105, 240, 240, 240)
                roll < 22 -> android.graphics.Color.argb(65, 145, 145, 145)
                roll < 34 -> android.graphics.Color.argb(55, 50, 50, 50)
                else -> android.graphics.Color.TRANSPARENT
            }
        }
        val bmp = Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888)
        result.add(bmp.asImageBitmap())
    }
    return result
}
