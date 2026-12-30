package atorch.statspuzzles

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarButton
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp

/**
 * A screen in the SDK's theme: [content] goes in a column that fills it. That's the dark theme,
 * whichever one the phone is in: the SDK only changes a tool's theme if the tool asks it to.
 */
@Composable
fun PuzzlesPage(content: @Composable ColumnScope.() -> Unit) {
    val themeColors by LightThemeController.colors.collectAsState()
    LightTheme(colors = themeColors) {
        Column(
            modifier = Modifier.fillMaxSize().background(LightThemeTokens.colors.background),
            content = content,
        )
    }
}

/** The top bar: [title] in the middle, a back button on the left if [onBack] is given. */
@Composable
fun PuzzlesTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    rightButton: LightTopBarButton? = null,
) {
    LightTopBar(
        leftButton = onBack?.let { LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = it) },
        center = LightTopBarCenter.Text(title),
        rightButton = rightButton,
        modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
    )
}

/** Scrolling content, below the top bar, with the margins the SDK's examples use. */
@Composable
fun PuzzlesScrollView(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    LightScrollView(
        modifier =
            modifier.fillMaxWidth().padding(start = 1f.gridUnitsAsDp(), bottom = 1f.gridUnitsAsDp()),
        scrollState = scrollState,
        content = content,
    )
}
