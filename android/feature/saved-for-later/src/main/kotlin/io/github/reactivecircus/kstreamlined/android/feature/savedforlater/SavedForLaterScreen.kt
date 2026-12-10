package io.github.reactivecircus.kstreamlined.android.feature.savedforlater

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.FilledIconButton
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.TopNavBar
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.TopNavBarSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.icon.KSIcons
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.KotlinBlogCard
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.KotlinWeeklyCard
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.KotlinYouTubeCard
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.TalkingKotlinCard
import io.github.reactivecircus.kstreamlined.android.core.ui.pattern.EmptyUi
import io.github.reactivecircus.kstreamlined.android.feature.contentviewer.api.ContentViewerRoute
import io.github.reactivecircus.kstreamlined.android.feature.contentviewer.api.ContentViewerSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.feature.kotlinweeklyissue.api.KotlinWeeklyIssueRoute
import io.github.reactivecircus.kstreamlined.android.feature.kotlinweeklyissue.api.KotlinWeeklyIssueSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.feature.kotlinyoutubevideo.api.KotlinYouTubeVideoRoute
import io.github.reactivecircus.kstreamlined.android.feature.kotlinyoutubevideo.api.KotlinYouTubeVideoSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.feature.settings.api.SettingsRoute
import io.github.reactivecircus.kstreamlined.android.feature.talkingkotlinepisode.api.TalkingKotlinEpisodeRoute
import io.github.reactivecircus.kstreamlined.android.feature.talkingkotlinepisode.api.TalkingKotlinEpisodeSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.feature.tldrsummary.api.TldrSummaryRoute
import io.github.reactivecircus.kstreamlined.android.feature.tldrsummary.api.TldrSummarySharedContentKeys
import io.github.reactivecircus.kstreamlined.kmp.capsule.inject.retainPresenter
import io.github.reactivecircus.kstreamlined.kmp.feed.model.DisplayableFeedItem
import io.github.reactivecircus.kstreamlined.kmp.feed.model.FeedItem
import io.github.reactivecircus.kstreamlined.kmp.feed.model.toDisplayable
import io.github.reactivecircus.kstreamlined.kmp.presentation.savedforlater.SavedForLaterPresenter
import io.github.reactivecircus.kstreamlined.kmp.presentation.savedforlater.SavedForLaterUiEvent
import io.github.reactivecircus.kstreamlined.kmp.presentation.savedforlater.SavedForLaterUiState

@Composable
context(sharedTransitionScope: SharedTransitionScope)
public fun SavedForLaterScreen(
    backStack: NavBackStack<NavKey>,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val presenter = retainPresenter<SavedForLaterPresenter>()
    val uiState by presenter.states.collectAsState()
    val eventSink = presenter.eventSink

    val animatedVisibilityScope = LocalNavAnimatedContentScope.current

    SavedForLaterScreen(
        animatedVisibilityScope = animatedVisibilityScope,
        listState = listState,
        onViewItem = { item ->
            backStack.add(
                when (item) {
                    is FeedItem.KotlinWeekly -> {
                        KotlinWeeklyIssueRoute(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                            issueNumber = item.issueNumber,
                        )
                    }

                    is FeedItem.KotlinYouTube -> {
                        KotlinYouTubeVideoRoute(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        )
                    }

                    is FeedItem.TalkingKotlin -> {
                        TalkingKotlinEpisodeRoute(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        )
                    }

                    else -> {
                        ContentViewerRoute(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        )
                    }
                },
            )
        },
        onOpenTldrSummary = {
            backStack.add(
                TldrSummaryRoute(
                    origin = SharedTransitionOrigin,
                    id = it.id,
                    title = it.title,
                ),
            )
        },
        onOpenSettings = {
            backStack.add(SettingsRoute(origin = SharedTransitionOrigin))
        },
        uiState = uiState,
        eventSink = eventSink,
        modifier = modifier,
    )
}

@Composable
context(sharedTransitionScope: SharedTransitionScope, animatedVisibilityScope: AnimatedVisibilityScope)
internal fun SavedForLaterScreen(
    listState: LazyListState,
    onViewItem: (FeedItem) -> Unit,
    onOpenTldrSummary: (FeedItem) -> Unit,
    onOpenSettings: () -> Unit,
    uiState: SavedForLaterUiState,
    eventSink: (SavedForLaterUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
            .background(KSTheme.colorScheme.background),
    ) {
        TopNavBar(
            boundsKey = TopNavBarSharedContentKeys.bounds(SharedTransitionOrigin),
            titleElementKey = TopNavBarSharedContentKeys.titleElement(SharedTransitionOrigin),
            title = stringResource(id = R.string.title_saved_for_later),
            contentPadding = WindowInsets.statusBars.asPaddingValues(),
            actions = {
                FilledIconButton(
                    painter = KSIcons.Settings,
                    contentDescription = null,
                    onClick = onOpenSettings,
                )
            },
        )
        if (uiState is SavedForLaterUiState.Content) {
            Box {
                AnimatedContent(
                    targetState = uiState.feedItems.isEmpty(),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    contentAlignment = Alignment.Center,
                    contentKey = { isEmpty -> if (isEmpty) 0 else 1 },
                    label = "isEmpty",
                ) { isEmpty ->
                    if (!isEmpty) {
                        ContentUi(
                            animatedVisibilityScope = animatedVisibilityScope,
                            listState = listState,
                            items = uiState.feedItems,
                            onItemClick = onViewItem,
                            onTldrSummaryButtonClick = onOpenTldrSummary,
                            eventSink = eventSink,
                        )
                    } else {
                        EmptyUi(
                            contentPadding = PaddingValues(
                                start = 24.dp,
                                top = 16.dp,
                                end = 24.dp,
                                bottom = NavigationIslandClearance +
                                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                            ),
                        )
                    }
                }
            }
        }
    }
}

private const val SharedTransitionOrigin = "SavedForLater"

private val NavigationIslandClearance = 80.dp

private val ListCacheWindow = LazyLayoutCacheWindow(ahead = 300.dp, behind = 300.dp)

@Suppress("MaxLineLength")
@Composable
context(sharedTransitionScope: SharedTransitionScope, animatedVisibilityScope: AnimatedVisibilityScope)
private fun ContentUi(
    listState: LazyListState,
    items: List<DisplayableFeedItem<FeedItem>>,
    onItemClick: (FeedItem) -> Unit,
    onTldrSummaryButtonClick: (FeedItem) -> Unit,
    eventSink: (SavedForLaterUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) = with(sharedTransitionScope) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = calculateListContentPadding(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        cacheWindow = ListCacheWindow,
    ) {
        items(
            items,
            key = { it.value.id },
            contentType = { it.value::class.simpleName },
        ) {
            val (item = value, displayablePublishTime) = it
            when (item) {
                is FeedItem.KotlinBlog -> {
                    KotlinBlogCard(
                        item = item.toDisplayable(displayablePublishTime),
                        onItemClick = onItemClick,
                        onSaveButtonClick = { eventSink(SavedForLaterUiEvent.RemoveSavedItem(item.id)) },
                        onTldrClick = onTldrSummaryButtonClick,
                        modifier = Modifier
                            .animateItem()
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(
                                    key = ContentViewerSharedContentKeys.bounds(
                                        origin = SharedTransitionOrigin,
                                        id = item.id,
                                    ),
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                            ),
                        saveButtonBoundsKey = ContentViewerSharedContentKeys.saveButtonBounds(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        ),
                        tldrButtonBoundsKey = TldrSummarySharedContentKeys.feedTldrButtonBounds(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        ),
                        titleBoundsKey = TldrSummarySharedContentKeys.titleBounds(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        ),
                    )
                }

                is FeedItem.KotlinWeekly -> {
                    KotlinWeeklyCard(
                        item = item.toDisplayable(displayablePublishTime),
                        onItemClick = onItemClick,
                        onSaveButtonClick = { eventSink(SavedForLaterUiEvent.RemoveSavedItem(item.id)) },
                        modifier = Modifier
                            .animateItem()
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(
                                    key = KotlinWeeklyIssueSharedContentKeys.bounds(
                                        origin = SharedTransitionOrigin,
                                        id = item.id,
                                    ),
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                            ),
                    )
                }

                is FeedItem.KotlinYouTube -> {
                    KotlinYouTubeCard(
                        item = item.toDisplayable(displayablePublishTime),
                        onItemClick = onItemClick,
                        onSaveButtonClick = { eventSink(SavedForLaterUiEvent.RemoveSavedItem(item.id)) },
                        modifier = Modifier
                            .animateItem()
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(
                                    key = KotlinYouTubeVideoSharedContentKeys.bounds(
                                        origin = SharedTransitionOrigin,
                                        id = item.id,
                                    ),
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                            ),
                        thumbnailBoundsKey = KotlinYouTubeVideoSharedContentKeys.thumbnailBounds(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        ),
                        saveButtonBoundsKey = KotlinYouTubeVideoSharedContentKeys.saveButtonBounds(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        ),
                    )
                }

                is FeedItem.TalkingKotlin -> {
                    TalkingKotlinCard(
                        item = item.toDisplayable(displayablePublishTime),
                        onItemClick = onItemClick,
                        onSaveButtonClick = { eventSink(SavedForLaterUiEvent.RemoveSavedItem(item.id)) },
                        modifier = Modifier
                            .animateItem()
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(
                                    key = TalkingKotlinEpisodeSharedContentKeys.bounds(
                                        origin = SharedTransitionOrigin,
                                        id = item.id,
                                    ),
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                            ),
                        cardElementKey = TalkingKotlinEpisodeSharedContentKeys.playerElement(
                            origin = SharedTransitionOrigin,
                            id = item.id,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun calculateListContentPadding(): PaddingValues {
    return PaddingValues(
        top = 24.dp,
        start = 24.dp,
        end = 24.dp,
        bottom = 120.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    )
}
