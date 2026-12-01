package org.example.berva.core.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.example.berva.resources.Res
import org.example.berva.resources.inter_bold
import org.example.berva.resources.inter_bolditalic
import org.example.berva.resources.inter_italic
import org.example.berva.resources.inter_regular
import org.jetbrains.compose.resources.Font

val AppFontFamily: FontFamily
    @Composable
    get() = FontFamily(

        Font(
            resource = Res.font.inter_bold,
            weight = FontWeight.Bold,
            style = FontStyle.Normal
        ),

        Font(
            resource = Res.font.inter_regular,
            weight = FontWeight.Normal,
            style = FontStyle.Normal
        ),

        Font(
            resource = Res.font.inter_italic,
            weight = FontWeight.Normal,
            style = FontStyle.Italic
        ),
        Font(
            resource = Res.font.inter_bolditalic,
            weight = FontWeight.Bold,
            style = FontStyle.Italic
        )
    )

val AppTypography: Typography
    @Composable
    get() {
        val fontFamily = AppFontFamily

        return Typography(
            displayLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 56.sp,
                lineHeight = 64.sp
            ),
            titleLarge = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        )
    }