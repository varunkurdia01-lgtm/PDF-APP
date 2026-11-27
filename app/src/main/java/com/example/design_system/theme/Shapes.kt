package com.example.design_system.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object StudioShapes {
  val Chip = CircleShape
  val Pill = CircleShape
  val Button = RoundedCornerShape(18.dp)
  val CardSmall = RoundedCornerShape(16.dp)
  val Card = RoundedCornerShape(22.dp)
  val CardLarge = RoundedCornerShape(28.dp)
  val Toolbar = RoundedCornerShape(28.dp)
  val BottomBar = RoundedCornerShape(32.dp)
  val Sheet = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomStart = 28.dp, bottomEnd = 28.dp)

  val MaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )
}
