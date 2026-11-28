package com.mostafiz.brickbreakerx.levels

import com.mostafiz.brickbreakerx.model.Brick
import com.mostafiz.brickbreakerx.model.BrickType
import com.mostafiz.brickbreakerx.model.Playfield
import kotlin.math.abs
import kotlin.math.sin

object LevelRepository {

    private const val COLS = 10
    private const val ROWS = 11
    private const val MARGIN_X = 36f
    private const val TOP_OFFSET = Playfield.PLAY_TOP + 64f
    private const val GAP = 10f
    private val BRICK_W = (Playfield.WIDTH - MARGIN_X * 2f - GAP * (COLS - 1)) / COLS
    private const val BRICK_H = 44f

    val worlds: List<WorldTheme> = listOf(
        WorldTheme(0, "Neon Dawn", "Classic Foundations", 0xFFF8FAFC, 0xFFE0F2FE, 0xFF0284C7, listOf(0xFF0EA5E9, 0xFF38BDF8, 0xFF6366F1, 0xFF14B8A6)),
        WorldTheme(1, "Crystal Gardens", "Reinforced Bricks", 0xFFF0FDF4, 0xFFDCFCE7, 0xFF059669, listOf(0xFF10B981, 0xFF22C55E, 0xFF06B6D4, 0xFF84CC16)),
        WorldTheme(2, "Solar Forge", "Chain Explosions", 0xFFFFFBEB, 0xFFFEF3C7, 0xFFD97706, listOf(0xFFF97316, 0xFFF59E0B, 0xFFEF4444, 0xFFEAB308)),
        WorldTheme(3, "Sky Citadel", "Unbreakable Pillars", 0xFFEEF2FF, 0xFFE0E7FF, 0xFF4F46E5, listOf(0xFF4F46E5, 0xFF6366F1, 0xFF3B82F6, 0xFF8B5CF6)),
        WorldTheme(4, "Kinetic Lab", "Moving Targets", 0xFFECFEFF, 0xFFCFFAFE, 0xFF0891B2, listOf(0xFF06B6D4, 0xFF0284C7, 0xFF14B8A6, 0xFF0EA5E9)),
        WorldTheme(5, "Phantom Reef", "Hidden Bricks", 0xFFF5F3FF, 0xFFEDE9FE, 0xFF7C3AED, listOf(0xFF8B5CF6, 0xFFA855F7, 0xFF6366F1, 0xFFEC4899)),
        WorldTheme(6, "Titanium Vault", "Metal Fortresses", 0xFFF1F5F9, 0xFFE2E8F0, 0xFF334155, listOf(0xFF475569, 0xFF0EA5E9, 0xFFF59E0B, 0xFF64748B)),
        WorldTheme(7, "Prism Labyrinth", "Tactical Tunnels", 0xFFFDF2F8, 0xFFFCE7F3, 0xFFDB2777, listOf(0xFFEC4899, 0xFFF43F5E, 0xFF8B5CF6, 0xFFF97316)),
        WorldTheme(8, "Quantum Core", "High Durability", 0xFFF0FDFA, 0xFFCCFBF1, 0xFF0D9488, listOf(0xFF0D9488, 0xFF2563EB, 0xFF7C3AED, 0xFFE11D48)),
        WorldTheme(9, "Apex Horizon", "Grand Master Finale", 0xFFFFF7ED, 0xFFFFEDD5, 0xFFEA580C, listOf(0xFFEA580C, 0xFFDC2626, 0xFF7C3AED, 0xFF0284C7))
    )

    fun getWorld(worldIndex: Int): WorldTheme = worlds[worldIndex.coerceIn(0, worlds.lastIndex)]

    fun getLevel(levelNumber: Int): LevelBlueprint {
        val clamped = levelNumber.coerceIn(1, 100)
        val worldIndex = (clamped - 1) / 10
        val stageInWorld = (clamped - 1) % 10
        val world = worlds[worldIndex]
        val grid = buildPatternGrid(worldIndex, stageInWorld)
        val bricks = materializeGrid(grid, world, worldIndex, stageInWorld)
        return LevelBlueprint(clamped, worldIndex, world.name, bricks)
    }

    fun getChallengeLevel(challengeNumber: Int): LevelBlueprint {
        val idx = ((challengeNumber - 1) % 10)
        val worldIndex = ((challengeNumber - 1) / 2) % worlds.size
        val world = worlds[worldIndex]
        val grid = Array(ROWS) { Array<BrickType?>(COLS) { null } }

        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                val isBorder = r == 0 || c == 0 || c == COLS - 1
                grid[r][c] = when {
                    isBorder && (r + c) % 2 == 0 -> BrickType.STRONG
                    r == 5 && (c == 2 || c == 7) -> BrickType.UNBREAKABLE
                    r == 3 && c in 3..6 -> if ((c + idx) % 2 == 0) BrickType.EXPLOSIVE else BrickType.METAL
                    r == 7 && c in 1..8 && c % 2 == 0 -> BrickType.MOVING
                    r in 1..4 && (r + c + idx) % 3 == 0 -> BrickType.INVISIBLE
                    r in 1..6 && (r * 3 + c + idx) % 4 == 0 -> BrickType.BONUS
                    r in 1..6 -> BrickType.NORMAL
                    else -> null
                }
            }
        }
        val bricks = materializeGrid(grid, world, worldIndex + 3, idx)
        return LevelBlueprint(challengeNumber, worldIndex, "Challenge #$challengeNumber", bricks)
    }

    fun getEndlessInitialWave(): LevelBlueprint {
        val bricks = mutableListOf<Brick>()
        var id = 1
        for (row in 0 until 5) {
            bricks.addAll(generateEndlessRowAtY(row + 1, TOP_OFFSET + row * (BRICK_H + GAP), id))
            id += COLS
        }
        return LevelBlueprint(1, 0, "Endless Arena", bricks)
    }

    fun generateEndlessRow(waveNumber: Int, startId: Int): List<Brick> =
        generateEndlessRowAtY(waveNumber, TOP_OFFSET, startId)

    private fun generateEndlessRowAtY(waveNumber: Int, y: Float, startId: Int): List<Brick> {
        val world = worlds[(waveNumber / 4) % worlds.size]
        val list = mutableListOf<Brick>()
        for (c in 0 until COLS) {
            if ((c + waveNumber) % 7 == 0) continue
            val type = when {
                (c + waveNumber * 3) % 11 == 0 -> BrickType.BONUS
                (c + waveNumber * 5) % 13 == 0 -> BrickType.EXPLOSIVE
                waveNumber >= 4 && (c + waveNumber) % 5 == 0 -> BrickType.STRONG
                waveNumber >= 8 && c == waveNumber % COLS -> BrickType.MOVING
                else -> BrickType.NORMAL
            }
            val hp = if (type == BrickType.STRONG) 2 + (waveNumber / 6).coerceAtMost(3) else type.baseHp
            val x = MARGIN_X + c * (BRICK_W + GAP)
            list.add(
                Brick(
                    id = startId + c, x = x, y = y, width = BRICK_W, height = BRICK_H,
                    type = type, hp = hp, maxHp = hp,
                    colorArgb = colorForBrick(type, world.palette[c % world.palette.size]),
                    moveSpeedX = if (type == BrickType.MOVING) 110f else 0f,
                    moveMinX = MARGIN_X, moveMaxX = Playfield.WIDTH - MARGIN_X
                )
            )
        }
        return list
    }

    private fun buildPatternGrid(worldIndex: Int, stage: Int): Array<Array<BrickType?>> {
        val grid = Array(ROWS) { Array<BrickType?>(COLS) { null } }
        val activeRows = (6 + (worldIndex / 2)).coerceAtMost(ROWS)

        for (r in 0 until activeRows) {
            for (c in 0 until COLS) {
                val occupied = when (stage) {
                    0 -> r < activeRows - 1
                    1 -> abs(c - 4.5f) <= (r + 1.5f)
                    2 -> abs(c - 4.5f) + abs(r - activeRows / 2f) <= 4.5f
                    3 -> (r + c) % 2 == 0
                    4 -> c <= 2 || c >= 7 || r == 1 || r == activeRows - 2
                    5 -> abs(r - (2.5f + 2.0f * sin((c + worldIndex) * 0.7f))) <= 1.8f
                    6 -> (r == 0 || r == activeRows - 1 || c == 0 || c == COLS - 1) || (r in 2..activeRows - 3 && c in 2..7)
                    7 -> abs(c - 4.5f) >= abs(r - activeRows / 2f)
                    8 -> (c % 3 != 1) || (r % 2 == 0)
                    else -> {
                        val dist = kotlin.math.hypot((c - 4.5f).toDouble(), (r - activeRows / 2f).toDouble())
                        dist <= 4.6 && (dist >= 1.6 || r == activeRows / 2)
                    }
                }
                if (!occupied) continue
                grid[r][c] = pickBrickTypeForWorld(worldIndex, stage, r, c, activeRows)
            }
        }
        if (worldIndex >= 6) {
            grid[activeRows - 1][2] = BrickType.BONUS
            grid[activeRows - 1][7] = BrickType.BONUS
        }
        return grid
    }

    private fun pickBrickTypeForWorld(worldIndex: Int, stage: Int, r: Int, c: Int, activeRows: Int): BrickType {
        val hash = (r * 13 + c * 7 + worldIndex * 19 + stage * 5) and 0x7FFFFFFF
        return when (worldIndex) {
            0 -> when {
                hash % 9 == 0 -> BrickType.BONUS
                stage >= 5 && r == 0 && c % 2 == 0 -> BrickType.STRONG
                else -> BrickType.NORMAL
            }
            1 -> when {
                r == 0 || (r == activeRows - 1 && c % 2 == 0) -> BrickType.STRONG
                hash % 10 == 0 -> BrickType.BONUS
                else -> BrickType.NORMAL
            }
            2 -> when {
                (r == 2 || r == 4) && (c == 2 || c == 5 || c == 7) -> BrickType.EXPLOSIVE
                hash % 11 == 0 -> BrickType.BONUS
                r == 0 -> BrickType.STRONG
                else -> BrickType.NORMAL
            }
            3 -> when {
                r == activeRows - 1 && (c == 1 || c == 4 || c == 8) -> BrickType.UNBREAKABLE
                hash % 10 == 0 -> BrickType.BONUS
                r <= 1 -> BrickType.STRONG
                else -> BrickType.NORMAL
            }
            4 -> when {
                r == activeRows - 1 && c in listOf(1, 5) -> BrickType.MOVING
                hash % 12 == 0 -> BrickType.EXPLOSIVE
                hash % 9 == 0 -> BrickType.BONUS
                else -> BrickType.NORMAL
            }
            5 -> when {
                (r + c + stage) % 5 == 0 -> BrickType.INVISIBLE
                hash % 10 == 0 -> BrickType.BONUS
                r == 0 -> BrickType.STRONG
                else -> BrickType.NORMAL
            }
            6 -> when {
                r == 1 && c in 2..7 && c % 2 == 0 -> BrickType.METAL
                r == 2 && (c == 3 || c == 6) -> BrickType.EXPLOSIVE
                hash % 7 == 0 -> BrickType.BONUS
                else -> BrickType.NORMAL
            }
            7 -> when {
                r == 3 && (c == 0 || c == 9) -> BrickType.UNBREAKABLE
                r == activeRows - 1 && c in listOf(2, 6) -> BrickType.MOVING
                hash % 11 == 0 -> BrickType.EXPLOSIVE
                hash % 9 == 0 -> BrickType.BONUS
                r == 0 -> BrickType.STRONG
                else -> BrickType.NORMAL
            }
            8 -> when {
                r == 0 -> BrickType.STRONG
                (r + c) % 6 == 0 -> BrickType.INVISIBLE
                r == 2 && (c == 2 || c == 7) -> BrickType.METAL
                hash % 8 == 0 -> BrickType.BONUS
                else -> BrickType.NORMAL
            }
            else -> when {
                r == 0 && (c == 0 || c == 9) -> BrickType.UNBREAKABLE
                r == 1 && (c == 3 || c == 6) -> BrickType.METAL
                r == 2 && (c == 4 || c == 5) -> BrickType.EXPLOSIVE
                r == activeRows - 1 && c == 4 -> BrickType.MOVING
                (r + c + stage) % 7 == 0 -> BrickType.INVISIBLE
                hash % 7 == 0 -> BrickType.BONUS
                r <= 2 -> BrickType.STRONG
                else -> BrickType.NORMAL
            }
        }
    }

    private fun materializeGrid(grid: Array<Array<BrickType?>>, world: WorldTheme, worldIndex: Int, stage: Int): List<Brick> {
        val bricks = mutableListOf<Brick>()
        var id = 1
        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                val type = grid[r][c] ?: continue
                val x = MARGIN_X + c * (BRICK_W + GAP)
                val y = TOP_OFFSET + r * (BRICK_H + GAP)
                val scaledHp = when (type) {
                    BrickType.STRONG -> (2 + worldIndex / 3).coerceAtMost(4)
                    BrickType.UNBREAKABLE -> Int.MAX_VALUE
                    else -> type.baseHp
                }
                val basePaletteColor = world.palette[(r + c + stage) % world.palette.size]
                val moveDir = if ((c + stage) % 2 == 0) 1f else -1f
                val moveSpeed = if (type == BrickType.MOVING) (105f + worldIndex * 10f) * moveDir else 0f
                bricks.add(
                    Brick(
                        id = id++, x = x, y = y, width = BRICK_W, height = BRICK_H,
                        type = type, hp = scaledHp, maxHp = scaledHp,
                        colorArgb = colorForBrick(type, basePaletteColor),
                        moveSpeedX = moveSpeed, moveMinX = MARGIN_X, moveMaxX = Playfield.WIDTH - MARGIN_X
                    )
                )
            }
        }
        return bricks
    }

    private fun colorForBrick(type: BrickType, fallback: Long): Long = when (type) {
        BrickType.NORMAL -> fallback
        BrickType.STRONG -> 0xFF334155
        BrickType.UNBREAKABLE -> 0xFF64748B
        BrickType.EXPLOSIVE -> 0xFFEF4444
        BrickType.BONUS -> 0xFFF59E0B
        BrickType.MOVING -> 0xFF06B6D4
        BrickType.INVISIBLE -> 0xFF8B5CF6
        BrickType.METAL -> 0xFF94A3B8
    }
}
