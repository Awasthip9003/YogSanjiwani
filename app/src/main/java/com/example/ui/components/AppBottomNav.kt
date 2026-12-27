package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HomeTab
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors

/**
 * Shared floating glassmorphic 4-tab navigation pill:
 * Home | Plans (30-Day) | Progress (Weight/BMI/Calories) | Profile
 */
@Composable
fun AppBottomNav(
    activeTab: HomeTab,
    language: AppLanguage,
    onSelectTab: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(50),
        color = c.glassFillBar,
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = 12.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavPillItem(
                icon = Icons.Rounded.Home,
                label = when (language) {
                    AppLanguage.MARATHI -> "होम"
                    AppLanguage.HINDI -> "होम"
                    AppLanguage.ENGLISH -> "Home"
                },
                selected = activeTab == HomeTab.HOME,
                onClick = { onSelectTab(HomeTab.HOME) },
                testTag = "bottom_nav_home"
            )
            BottomNavPillItem(
                icon = Icons.Rounded.CalendarMonth,
                label = when (language) {
                    AppLanguage.MARATHI -> "कोर्स"
                    AppLanguage.HINDI -> "कोर्स"
                    AppLanguage.ENGLISH -> "Plans"
                },
                selected = activeTab == HomeTab.PLANS,
                onClick = { onSelectTab(HomeTab.PLANS) },
                testTag = "bottom_nav_plans"
            )
            BottomNavPillItem(
                icon = Icons.Rounded.Insights,
                label = when (language) {
                    AppLanguage.MARATHI -> "प्रगती"
                    AppLanguage.HINDI -> "प्रगति"
                    AppLanguage.ENGLISH -> "Progress"
                },
                selected = activeTab == HomeTab.PROGRESS,
                onClick = { onSelectTab(HomeTab.PROGRESS) },
                testTag = "bottom_nav_progress"
            )
            BottomNavPillItem(
                icon = Icons.Rounded.Person,
                label = when (language) {
                    AppLanguage.MARATHI -> "प्रोफाइल"
                    AppLanguage.HINDI -> "प्रोफाइल"
                    AppLanguage.ENGLISH -> "Profile"
                },
                selected = activeTab == HomeTab.PROFILE,
                onClick = { onSelectTab(HomeTab.PROFILE) },
                testTag = "bottom_nav_profile"
            )
        }
    }
}

@Composable
private fun BottomNavPillItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val c = yogColors
    val activeBg = if (c.isDark) PureWhite else c.primary
    val activeInk = if (c.isDark) ObsidianDeep else PureWhite
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) activeBg else Color.Transparent,
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = if (selected) 14.dp else 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) activeInk else c.inkPrimary.copy(alpha = 0.78f),
                    modifier = Modifier.size(21.dp)
                )
                if (selected) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = activeInk,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
