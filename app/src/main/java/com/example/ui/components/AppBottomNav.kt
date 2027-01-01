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
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HomeTab
import com.example.ui.theme.yogColors

/**
 * Bottom navigation aligned to the requested Marathi dashboard:
 * मुख्यपृष्ठ | आसने | प्रगती | प्रोफाइल
 * (Plans destination is presented as "आसने" to match the requested UX.)
 */
@Composable
fun AppBottomNav(
    activeTab: HomeTab,
    language: AppLanguage,
    onSelectTab: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    NavigationBar(
        modifier = modifier,
        containerColor = c.surface,
        tonalElevation = 2.dp
    ) {
        val items = listOf(
            NavItem(
                tab = HomeTab.HOME,
                icon = Icons.Rounded.Home,
                label = when (language) {
                    AppLanguage.MARATHI -> "मुख्यपृष्ठ"
                    AppLanguage.HINDI -> "मुख्यपृष्ठ"
                    AppLanguage.ENGLISH -> "Home"
                },
                tag = "bottom_nav_home"
            ),
            NavItem(
                tab = HomeTab.PLANS,
                icon = Icons.Rounded.SelfImprovement,
                label = when (language) {
                    AppLanguage.MARATHI -> "आसने"
                    AppLanguage.HINDI -> "आसन"
                    AppLanguage.ENGLISH -> "Asanas"
                },
                tag = "bottom_nav_plans"
            ),
            NavItem(
                tab = HomeTab.PROGRESS,
                icon = Icons.Rounded.Insights,
                label = when (language) {
                    AppLanguage.MARATHI -> "प्रगती"
                    AppLanguage.HINDI -> "प्रगति"
                    AppLanguage.ENGLISH -> "Progress"
                },
                tag = "bottom_nav_progress"
            ),
            NavItem(
                tab = HomeTab.PROFILE,
                icon = Icons.Rounded.Person,
                label = when (language) {
                    AppLanguage.MARATHI -> "प्रोफाइल"
                    AppLanguage.HINDI -> "प्रोफाइल"
                    AppLanguage.ENGLISH -> "Profile"
                },
                tag = "bottom_nav_profile"
            )
        )

        items.forEach { item ->
            val selected = activeTab == item.tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = c.primary,
                    selectedTextColor = c.primary,
                    indicatorColor = c.primary.copy(alpha = 0.14f),
                    unselectedIconColor = c.inkSecondary,
                    unselectedTextColor = c.inkSecondary
                ),
                modifier = Modifier.testTag(item.tag)
            )
        }
    }
}

private data class NavItem(
    val tab: HomeTab,
    val icon: ImageVector,
    val label: String,
    val tag: String
)
