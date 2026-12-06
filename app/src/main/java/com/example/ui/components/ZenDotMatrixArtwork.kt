package com.example.ui.components

/**
 * 5x5 dot-matrix grid frames rendered across 3 side-by-side monochrome LED grids.
 * Each cell in a 5x5 grid is '1' (lit glowing white) or '0' (unlit dark charcoal).
 */
data class MatrixTripletFrame(
    val left: List<String>,
    val center: List<String>,
    val right: List<String>,
    val durationMs: Long,
    val label: String
)

object ZenDotMatrixArtwork {

    val BLANK: List<String> = listOf(
        "00000",
        "00000",
        "00000",
        "00000",
        "00000"
    )

    val DIGIT_4: List<String> = listOf(
        "00110",
        "01010",
        "10010",
        "11111",
        "00010"
    )

    val DIGIT_0: List<String> = listOf(
        "01110",
        "10001",
        "10001",
        "10001",
        "01110"
    )

    val ARROW_RIGHT: List<String> = listOf(
        "00100",
        "00110",
        "11111",
        "00110",
        "00100"
    )

    val HEART_BIG: List<String> = listOf(
        "01010",
        "11111",
        "11111",
        "01110",
        "00100"
    )

    val HEART_SMALL: List<String> = listOf(
        "00000",
        "01010",
        "01110",
        "00100",
        "00000"
    )

    val OCTOPUS_UP: List<String> = listOf(
        "01110",
        "10101",
        "11111",
        "01010",
        "10101"
    )

    val OCTOPUS_DOWN: List<String> = listOf(
        "01110",
        "11011",
        "11111",
        "10101",
        "01010"
    )

    val CRITTER_A: List<String> = listOf(
        "01110",
        "10101",
        "11111",
        "10101",
        "10001"
    )

    val CRITTER_B: List<String> = listOf(
        "01110",
        "11011",
        "11111",
        "01110",
        "10001"
    )

    // Kaomoji single-character glyphs + micro-motion variants
    val GT_OUTER: List<String> = listOf(
        "10000",
        "01000",
        "00100",
        "01000",
        "10000"
    )
    val GT_INNER: List<String> = listOf(
        "01000",
        "00100",
        "00010",
        "00100",
        "01000"
    )

    val LT_OUTER: List<String> = listOf(
        "00001",
        "00010",
        "00100",
        "00010",
        "00001"
    )
    val LT_INNER: List<String> = listOf(
        "00010",
        "00100",
        "01000",
        "00100",
        "00010"
    )

    val MOUTH_WIDE: List<String> = listOf(
        "00000",
        "00000",
        "00000",
        "00000",
        "11111"
    )
    val MOUTH_MID: List<String> = listOf(
        "00000",
        "00000",
        "00000",
        "01110",
        "00000"
    )
    val MOUTH_SHORT: List<String> = listOf(
        "00000",
        "00000",
        "00000",
        "00000",
        "01110"
    )

    val DOT_CENTER: List<String> = listOf(
        "00000",
        "00000",
        "00100",
        "00100",
        "00000"
    )
    val DOT_LEFT: List<String> = listOf(
        "00000",
        "00000",
        "01000",
        "01000",
        "00000"
    )
    val DOT_RIGHT: List<String> = listOf(
        "00000",
        "00000",
        "00010",
        "00010",
        "00000"
    )
    val DOT_UP: List<String> = listOf(
        "00000",
        "00100",
        "00100",
        "00000",
        "00000"
    )

    val CHAR_X_A: List<String> = listOf(
        "10001",
        "01010",
        "00100",
        "01010",
        "10001"
    )
    val CHAR_X_B: List<String> = listOf(
        "00000",
        "10001",
        "01010",
        "00100",
        "01010"
    )

    val CHAR_D_A: List<String> = listOf(
        "11100",
        "10010",
        "10010",
        "10010",
        "11100"
    )
    val CHAR_D_B: List<String> = listOf(
        "00000",
        "11100",
        "10010",
        "10010",
        "11100"
    )

    val DASH_MID: List<String> = listOf(
        "00000",
        "00000",
        "11111",
        "00000",
        "00000"
    )
    val DASH_LOW: List<String> = listOf(
        "00000",
        "00000",
        "00000",
        "11111",
        "00000"
    )

    val DIP_SMILE_LOW: List<String> = listOf(
        "00000",
        "00000",
        "00000",
        "10001",
        "01110"
    )
    val DIP_SMILE_HIGH: List<String> = listOf(
        "00000",
        "00000",
        "10001",
        "01110",
        "00000"
    )

    val STAR_PLUS: List<String> = listOf(
        "00100",
        "00100",
        "11111",
        "00100",
        "00100"
    )
    val STAR_CROSS: List<String> = listOf(
        "10001",
        "01010",
        "00100",
        "01010",
        "10001"
    )

    val CARET_HIGH: List<String> = listOf(
        "00100",
        "01010",
        "10001",
        "00000",
        "00000"
    )
    val CARET_LOW: List<String> = listOf(
        "00000",
        "00100",
        "01010",
        "10001",
        "00000"
    )

    val SPARKLE_TINY: List<String> = listOf(
        "00000",
        "00100",
        "01010",
        "00100",
        "00000"
    )

    /**
     * Full ordered animation loop:
     * 1) Left-to-right 4 -> 4 0 -> 4 0 4, hold, single blink off -> on, then transition into:
     * 2) Moving kaomojis (>_<, ._., XD, -_-, .︶., *_*, ^_^) 1 char per grid with subtle motion
     * 3) Photo-inspired icons (→ ♥ ♥, ♥ ♥ ♥ pulse, wiggling octopus, arcade critter)
     * 4) Starts over from left-to-right 4 0 4.
     */
    val DEFAULT_PLAYLIST: List<MatrixTripletFrame> = listOf(
        // 4 0 4 progressive reveal (left to right) + single blink
        MatrixTripletFrame(BLANK, BLANK, BLANK, 160L, "404_clear"),
        MatrixTripletFrame(DIGIT_4, BLANK, BLANK, 300L, "404_step_1"),
        MatrixTripletFrame(DIGIT_4, DIGIT_0, BLANK, 300L, "404_step_2"),
        MatrixTripletFrame(DIGIT_4, DIGIT_0, DIGIT_4, 520L, "404_complete"),
        MatrixTripletFrame(BLANK, BLANK, BLANK, 170L, "404_blink_off"),
        MatrixTripletFrame(DIGIT_4, DIGIT_0, DIGIT_4, 650L, "404_blink_on"),

        // >_< (wiggling inward/outward)
        MatrixTripletFrame(GT_OUTER, MOUTH_WIDE, LT_OUTER, 280L, "kaomoji_gtlt_1"),
        MatrixTripletFrame(GT_INNER, MOUTH_MID, LT_INNER, 280L, "kaomoji_gtlt_2"),
        MatrixTripletFrame(GT_OUTER, MOUTH_WIDE, LT_OUTER, 280L, "kaomoji_gtlt_3"),
        MatrixTripletFrame(GT_INNER, MOUTH_MID, LT_INNER, 280L, "kaomoji_gtlt_4"),

        // ._. (glancing left / right / center)
        MatrixTripletFrame(DOT_CENTER, MOUTH_WIDE, DOT_CENTER, 280L, "kaomoji_dot_1"),
        MatrixTripletFrame(DOT_RIGHT, MOUTH_WIDE, DOT_RIGHT, 300L, "kaomoji_dot_2"),
        MatrixTripletFrame(DOT_LEFT, MOUTH_WIDE, DOT_LEFT, 300L, "kaomoji_dot_3"),
        MatrixTripletFrame(DOT_CENTER, MOUTH_WIDE, DOT_CENTER, 240L, "kaomoji_dot_4"),

        // XD (bouncing laugh)
        MatrixTripletFrame(CHAR_X_A, CHAR_D_A, BLANK, 260L, "kaomoji_xd_1"),
        MatrixTripletFrame(CHAR_X_B, CHAR_D_B, SPARKLE_TINY, 260L, "kaomoji_xd_2"),
        MatrixTripletFrame(CHAR_X_A, CHAR_D_A, BLANK, 260L, "kaomoji_xd_3"),
        MatrixTripletFrame(CHAR_X_B, CHAR_D_B, SPARKLE_TINY, 260L, "kaomoji_xd_4"),

        // -_- (slow deadpan squint drop)
        MatrixTripletFrame(DASH_MID, MOUTH_SHORT, DASH_MID, 320L, "kaomoji_dash_1"),
        MatrixTripletFrame(DASH_LOW, MOUTH_SHORT, DASH_LOW, 340L, "kaomoji_dash_2"),
        MatrixTripletFrame(DASH_MID, MOUTH_SHORT, DASH_MID, 300L, "kaomoji_dash_3"),

        // .︶. (gentle happy bob)
        MatrixTripletFrame(DOT_CENTER, DIP_SMILE_LOW, DOT_CENTER, 280L, "kaomoji_dip_1"),
        MatrixTripletFrame(DOT_UP, DIP_SMILE_HIGH, DOT_UP, 280L, "kaomoji_dip_2"),
        MatrixTripletFrame(DOT_CENTER, DIP_SMILE_LOW, DOT_CENTER, 280L, "kaomoji_dip_3"),
        MatrixTripletFrame(DOT_UP, DIP_SMILE_HIGH, DOT_UP, 260L, "kaomoji_dip_4"),

        // *_* (twinkling star eyes)
        MatrixTripletFrame(STAR_PLUS, MOUTH_WIDE, STAR_PLUS, 280L, "kaomoji_star_1"),
        MatrixTripletFrame(STAR_CROSS, MOUTH_SHORT, STAR_CROSS, 280L, "kaomoji_star_2"),
        MatrixTripletFrame(STAR_PLUS, MOUTH_WIDE, STAR_PLUS, 280L, "kaomoji_star_3"),
        MatrixTripletFrame(STAR_CROSS, MOUTH_SHORT, STAR_CROSS, 280L, "kaomoji_star_4"),

        // ^_^ (joyful hop)
        MatrixTripletFrame(CARET_HIGH, MOUTH_SHORT, CARET_HIGH, 260L, "kaomoji_caret_1"),
        MatrixTripletFrame(CARET_LOW, MOUTH_MID, CARET_LOW, 260L, "kaomoji_caret_2"),
        MatrixTripletFrame(CARET_HIGH, MOUTH_SHORT, CARET_HIGH, 260L, "kaomoji_caret_3"),
        MatrixTripletFrame(CARET_LOW, MOUTH_MID, CARET_LOW, 260L, "kaomoji_caret_4"),

        // Heart scene (starts with → ♥ ♥ like attachment photo, then pulses)
        MatrixTripletFrame(ARROW_RIGHT, HEART_BIG, HEART_BIG, 480L, "icon_heart_photo"),
        MatrixTripletFrame(HEART_BIG, HEART_BIG, HEART_BIG, 340L, "icon_heart_1"),
        MatrixTripletFrame(HEART_SMALL, HEART_BIG, HEART_SMALL, 300L, "icon_heart_2"),
        MatrixTripletFrame(HEART_BIG, HEART_BIG, HEART_BIG, 340L, "icon_heart_3"),

        // Octopus swimming / waving tentacles
        MatrixTripletFrame(OCTOPUS_UP, OCTOPUS_DOWN, OCTOPUS_UP, 320L, "icon_octopus_1"),
        MatrixTripletFrame(OCTOPUS_DOWN, OCTOPUS_UP, OCTOPUS_DOWN, 320L, "icon_octopus_2"),
        MatrixTripletFrame(OCTOPUS_UP, OCTOPUS_DOWN, OCTOPUS_UP, 320L, "icon_octopus_3"),

        // Retro critter march
        MatrixTripletFrame(CRITTER_A, CRITTER_B, CRITTER_A, 300L, "icon_critter_1"),
        MatrixTripletFrame(CRITTER_B, CRITTER_A, CRITTER_B, 300L, "icon_critter_2")
    )

    val WIN_FRAME: MatrixTripletFrame = MatrixTripletFrame(
        left = HEART_BIG,
        center = CARET_HIGH,
        right = HEART_BIG,
        durationMs = 400L,
        label = "minesweeper_won"
    )

    val LOST_FRAME: MatrixTripletFrame = MatrixTripletFrame(
        left = CHAR_X_A,
        center = MOUTH_SHORT,
        right = CHAR_X_A,
        durationMs = 400L,
        label = "minesweeper_lost"
    )
}
