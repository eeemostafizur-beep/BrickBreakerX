package com.mostafiz.brickbreakerx.levels

import com.mostafiz.brickbreakerx.model.Brick

data class WorldTheme(
    val index: Int,
    val name: String,
    val subtitle: String,
    val bgTopArgb: Long,
    val bgBottomArgb: Long,
    val accentArgb: Long,
    val palette: List<Long>
)

data class LevelBlueprint(
    val levelNumber: Int,
    val worldIndex: Int,
    val worldName: String,
    val bricks: List<Brick>
)
