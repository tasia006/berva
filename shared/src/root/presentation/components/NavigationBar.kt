package org.example.berva.root.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.example.berva.core.presentation.components.appShadow
import org.example.berva.core.presentation.theme.AppAnimation
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.root.presentation.NavigationTab
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

@Composable
fun BottomNavigationBar(
    tabs: List<NavigationTab> = NavigationTab.entries,
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit, // the function we call when tap on the tab
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.primary // icons color
) {
    val dimensions = LocalDimensions.current
    val selectedIndex = tabs.indexOf(selectedTab).takeIf { it >= 0 } ?: 0

//    animation of the rectangle; default value - previous screen index, target value - chosen screen index
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = AppAnimation.Navigation
    )

//    the island itself
    Surface(
        modifier = modifier.appShadow(
            shape = RoundedCornerShape(dimensions.cornerRadius.extraLarge),
            elevation = dimensions.elevation
        ),
        shape = RoundedCornerShape(dimensions.cornerRadius.extraLarge),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 0.dp
    ) {

//        invisible space inside which defines the surface's size
        BoxWithConstraints(
            modifier = Modifier
                .padding(horizontal = dimensions.padding.small, vertical = dimensions.padding.small)
                .width(dimensions.navBar.tabWidth * tabs.size)
                .height(dimensions.navBar.height)
        ) {
//            maxWidth is a width of available space in BoxWithConstraints
//            calculating width needed for each icon
            val tabWidth = maxWidth / tabs.size

//            the color of rectangle pointing at icon of the chosen screen
            val activeIndicatorColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = dimensions.alpha.indicator)

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
//                            moving the rectangle of selection (rounding to int since offset only works with pixels which are discrete)
                            x = (tabWidth.toPx() * animatedIndex).roundToInt(),
                            y = 0
                        )
                    }
                    .width(tabWidth)
//                    maxHeight of the boxWithConstraints of course
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(dimensions.cornerRadius.large))
                    .background(activeIndicatorColor)
            )
//            row of icons specifically
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
//                for each of the tabs in list
                tabs.forEach { tab ->
//                    we create a box
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
//                            space is being distributed equally among all the icons
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(dimensions.cornerRadius.large))
//                            making each icon clickable
                            .clickable(
//                                memorizing the MutableInteractionSource to prevent its recreation while redrawing
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
//                                launching the callback function with corresponding parameter
                            ) { onTabSelected(tab) }
                    ) {
                        Icon(
                            painter = painterResource(tab.iconRes),
                            contentDescription = tab.title,
                            tint = contentColor,
//                            compressing each icon a bit
                            modifier = Modifier.padding(dimensions.padding.small)
                        )
                    }
                }
            }
        }
    }
}