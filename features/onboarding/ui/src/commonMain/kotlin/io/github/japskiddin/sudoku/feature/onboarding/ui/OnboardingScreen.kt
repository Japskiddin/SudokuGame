package io.github.japskiddin.sudoku.feature.onboarding.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.japskiddin.sudoku.core.designsystem.theme.SudokuTheme
import io.github.japskiddin.sudoku.core.ui.component.GameButton
import io.github.japskiddin.sudoku.core.ui.component.Loading
import io.github.japskiddin.sudoku.core.ui.resources.please_wait
import io.github.japskiddin.sudoku.core.ui.utils.PreviewSudoku
import io.github.japskiddin.sudoku.feature.onboarding.ui.logic.OnboardingViewModel
import io.github.japskiddin.sudoku.feature.onboarding.ui.logic.OnboardingViewModel.UiState
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.Res
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_finish
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_next
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_notes
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_notes_description
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_notes_title
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_page
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_progress
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_progress_description
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_progress_title
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_rules
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_rules_description
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_rules_title
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_save_failed
import io.github.japskiddin.sudoku.feature.onboarding.ui.resources.onboarding_skip
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.github.japskiddin.sudoku.core.ui.resources.Res as CoreRes

private data class Slide(
    val illustration: DrawableResource,
    val title: StringResource,
    val description: StringResource,
)

private const val IllustrationAspectRatio = 5f / 3f

private val slides = listOf(
    Slide(Res.drawable.onboarding_rules, Res.string.onboarding_rules_title, Res.string.onboarding_rules_description),
    Slide(Res.drawable.onboarding_notes, Res.string.onboarding_notes_title, Res.string.onboarding_notes_description),
    Slide(
        Res.drawable.onboarding_progress,
        Res.string.onboarding_progress_title,
        Res.string.onboarding_progress_description,
    ),
)

@Composable
public fun OnboardingScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = metroViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state == UiState.Loading) {
        Loading(resId = CoreRes.string.please_wait, modifier = modifier.fillMaxSize())
    } else {
        OnboardingContent(
            busy = state == UiState.Saving,
            saveFailed = state == UiState.SaveFailed,
            onFinish = viewModel::onFinish,
            modifier = modifier,
        )
    }
}

@Composable
private fun OnboardingContent(
    busy: Boolean,
    saveFailed: Boolean,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pager = rememberPagerState(pageCount = { slides.size })

    Column(
        modifier = modifier.fillMaxSize()
            .background(SudokuTheme.colors.background)
            .safeDrawingPadding()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingHeader(enabled = !busy, onSkip = onFinish)
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxWidth().weight(1f),
            userScrollEnabled = !busy,
        ) { index ->
            OnboardingSlide(slides[index])
        }
        OnboardingFooter(
            pager = pager,
            saveFailed = saveFailed,
            busy = busy,
            onFinish = onFinish,
        )
    }
}

@Composable
private fun OnboardingHeader(enabled: Boolean, onSkip: () -> Unit) {
    Row(
        modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                .clickable(enabled = enabled, role = Role.Button, onClick = onSkip)
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = stringResource(Res.string.onboarding_skip),
                style = SudokuTheme.typography.info.copy(color = SudokuTheme.colors.onBackground),
            )
        }
    }
}

@Composable
private fun OnboardingSlide(slide: Slide) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val viewportHeight = maxHeight
        if (maxWidth >= 520.dp && maxWidth >= viewportHeight) {
            Row(
                modifier = Modifier.widthIn(max = 832.dp).fillMaxWidth().verticalScroll(scrollState)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    SlideIllustration(
                        slide = slide,
                        modifier = Modifier.heightIn(max = (viewportHeight - 24.dp).coerceAtLeast(0.dp)),
                    )
                }
                SlideText(slide, TextAlign.Start, Modifier.weight(1f), compact = viewportHeight < 280.dp)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollState)
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SlideIllustration(slide, Modifier.widthIn(max = 420.dp).fillMaxWidth())
                SlideText(slide, TextAlign.Center, Modifier.widthIn(max = 420.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SlideIllustration(slide: Slide, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(slide.illustration),
        contentDescription = null,
        modifier = modifier.aspectRatio(IllustrationAspectRatio).clip(RoundedCornerShape(24.dp)),
    )
}

@Composable
private fun SlideText(
    slide: Slide,
    alignment: TextAlign,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BasicText(
            text = stringResource(slide.title),
            modifier = Modifier.fillMaxWidth().semantics { heading() },
            style = SudokuTheme.typography.appBar.copy(
                color = SudokuTheme.colors.onBackground,
                fontSize = if (compact) 22.sp else 32.sp,
                textAlign = alignment,
            ),
        )
        BasicText(
            text = stringResource(slide.description),
            modifier = Modifier.fillMaxWidth(),
            style = SudokuTheme.typography.dialog.copy(
                color = SudokuTheme.colors.onBackground,
                lineHeight = 24.sp,
                textAlign = alignment,
            ),
        )
    }
}

@Composable
private fun OnboardingFooter(
    pager: PagerState,
    saveFailed: Boolean,
    busy: Boolean,
    onFinish: () -> Unit,
) {
    val color = SudokuTheme.colors.onBackground

    Column(
        modifier = Modifier.widthIn(max = 468.dp).fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OnboardingProgress(pager)
        if (saveFailed) {
            BasicText(
                text = stringResource(Res.string.onboarding_save_failed),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = SudokuTheme.typography.info.copy(color = color, textAlign = TextAlign.Center),
            )
        }
        OnboardingAction(pager, busy, onFinish)
    }
}

@Composable
private fun OnboardingAction(pager: PagerState, busy: Boolean, onFinish: () -> Unit) {
    val scope = rememberCoroutineScope()
    val isLastPage = pager.currentPage == slides.lastIndex
    val action = if (isLastPage) Res.string.onboarding_finish else Res.string.onboarding_next
    GameButton(
        text = stringResource(action),
        enabled = !busy && !pager.isScrollInProgress,
        onClick = {
            val page = pager.currentPage
            if (page == slides.lastIndex) {
                onFinish()
            } else {
                scope.launch { pager.animateScrollToPage(page + 1) }
            }
        },
    )
}

@Composable
private fun OnboardingProgress(pager: PagerState) {
    val color = SudokuTheme.colors.onBackground
    val lastPage = slides.lastIndex
    val pageDescription = stringResource(Res.string.onboarding_page, pager.settledPage + 1, slides.size)
    val dotDiameter = 8.dp
    val activeWidth = 24.dp
    val pageSpacing = 20.dp

    Canvas(
        Modifier.width(activeWidth + pageSpacing * lastPage).height(dotDiameter)
            .clearAndSetSemantics { contentDescription = pageDescription },
    ) {
        val spacing = pageSpacing.toPx()
        val capsuleWidth = activeWidth.toPx()
        val radius = size.height / 2f
        repeat(slides.size) { index ->
            drawCircle(
                color = color.copy(alpha = 0.3f),
                radius = radius,
                center = Offset(capsuleWidth / 2f + spacing * index, radius),
            )
        }

        val page = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, lastPage.toFloat())
        val position = if (layoutDirection == LayoutDirection.Rtl) lastPage - page else page
        val previous = position.toInt()
        val fraction = position - previous
        // The leading edge moves first, then the trailing edge catches up.
        val left = spacing * (previous + (2f * fraction - 1f).coerceAtLeast(0f))
        val right = spacing * (previous + (2f * fraction).coerceAtMost(1f)) + capsuleWidth
        drawRoundRect(
            color = color,
            topLeft = Offset(left, 0f),
            size = Size(right - left, size.height),
            cornerRadius = CornerRadius(radius),
        )
    }
}

@PreviewSudoku
@Composable
private fun OnboardingPreview() {
    SudokuTheme {
        OnboardingContent(busy = false, saveFailed = false, onFinish = {})
    }
}
