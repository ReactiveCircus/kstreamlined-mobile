package io.github.reactivecircus.kstreamlined.android.feature.home

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides.Companion.Horizontal
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.tracing.trace
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.FilledIconButton
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Surface
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.Text
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.TopNavBar
import io.github.reactivecircus.kstreamlined.android.core.designsystem.component.TopNavBarSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.KSTheme
import io.github.reactivecircus.kstreamlined.android.core.designsystem.foundation.icon.KSIcons
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.KotlinBlogCard
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.KotlinWeeklyCard
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.KotlinYouTubeCard
import io.github.reactivecircus.kstreamlined.android.core.ui.feed.TalkingKotlinCard
import io.github.reactivecircus.kstreamlined.android.core.ui.pattern.ErrorUi
import io.github.reactivecircus.kstreamlined.android.core.ui.pattern.TransientErrorBanner
import io.github.reactivecircus.kstreamlined.android.feature.contentviewer.api.ContentViewerRoute
import io.github.reactivecircus.kstreamlined.android.feature.contentviewer.api.ContentViewerSharedContentKeys
import io.github.reactivecircus.kstreamlined.android.feature.feedselection.api.FeedSelectionRoute
import io.github.reactivecircus.kstreamlined.android.feature.home.component.FeedFilterChip
import io.github.reactivecircus.kstreamlined.android.feature.home.component.SyncButton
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
import io.github.reactivecircus.kstreamlined.kmp.feed.model.FeedItem
import io.github.reactivecircus.kstreamlined.kmp.feed.model.toDisplayable
import io.github.reactivecircus.kstreamlined.kmp.presentation.home.HomeFeedItem
import io.github.reactivecircus.kstreamlined.kmp.presentation.home.HomePresenter
import io.github.reactivecircus.kstreamlined.kmp.presentation.home.HomeUiEvent
import io.github.reactivecircus.kstreamlined.kmp.presentation.home.HomeUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlin.time.Duration.Companion.milliseconds

@Composable
context(sharedTransitionScope: SharedTransitionScope)
public fun HomeScreen(
    backStack: NavBackStack<NavKey>,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val presenter = retainPresenter<HomePresenter>()
    val uiState by presenter.states.collectAsState()
    val eventSink = presenter.eventSink

    val animatedVisibilityScope = LocalNavAnimatedContentScope.current

    HomeScreen(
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
        onOpenFeedSelection = {
            backStack.add(FeedSelectionRoute(origin = SharedTransitionOrigin))
        },
        uiState = uiState,
        eventSink = eventSink,
        modifier = modifier,
    )
    LaunchedEffect(Unit) {
        snapshotFlow { (uiState as? HomeUiState.Content)?.selectedFeedCount }
            .filterNotNull()
            .drop(1)
            .collect {
                listState.requestScrollToItem(0)
            }
    }
    ReportDrawnWhen { uiState !is HomeUiState.Loading }
}

@Composable
context(sharedTransitionScope: SharedTransitionScope, animatedVisibilityScope: AnimatedVisibilityScope)
internal fun HomeScreen(
    listState: LazyListState,
    onViewItem: (FeedItem) -> Unit,
    onOpenTldrSummary: (FeedItem) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFeedSelection: () -> Unit,
    uiState: HomeUiState,
    eventSink: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars.only(Horizontal))
            .background(KSTheme.colorScheme.background),
    ) {
        TopNavBar(
            boundsKey = TopNavBarSharedContentKeys.bounds(SharedTransitionOrigin),
            titleElementKey = TopNavBarSharedContentKeys.titleElement(SharedTransitionOrigin),
            title = stringResource(id = R.string.title_home),
            contentPadding = WindowInsets.statusBars.asPaddingValues(),
            actions = {
                FilledIconButton(
                    painter = KSIcons.Settings,
                    contentDescription = null,
                    onClick = onOpenSettings,
                )
            },
            bottomRow = {
                FeedFilterChip(
                    showSkeleton = uiState !is HomeUiState.Content,
                    selectedFeedCount = if (uiState is HomeUiState.Content) uiState.selectedFeedCount else 0,
                    totalFeedCount = if (uiState is HomeUiState.Content) uiState.totalFeedCount else 0,
                    onClick = onOpenFeedSelection,
                )
                Spacer(modifier = Modifier.width(8.dp))
                SyncButton(
                    showSkeleton = uiState !is HomeUiState.Content,
                    syncing = (uiState is HomeUiState.Content && uiState.refreshing),
                    onClick = { eventSink(HomeUiEvent.Refresh) },
                )
            },
        )

        Box {
            AnimatedContent(
                targetState = uiState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                contentAlignment = Alignment.Center,
                contentKey = { state -> state.contentKey },
                label = "uiState",
            ) { state ->
                when (state) {
                    is HomeUiState.Loading -> {
                        LoadingSkeletonUi()
                    }

                    is HomeUiState.Error -> {
                        ErrorUi(
                            onRetry = { eventSink(HomeUiEvent.Refresh) },
                            contentPadding = PaddingValues(
                                start = 24.dp,
                                top = 16.dp,
                                end = 24.dp,
                                bottom = NavigationIslandClearance +
                                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                            ),
                        )
                    }

                    is HomeUiState.Content -> {
                        ContentUi(
                            animatedVisibilityScope = animatedVisibilityScope,
                            listState = listState,
                            items = state.feedItems,
                            showTransientError = state.hasTransientError,
                            onItemClick = onViewItem,
                            onTldrSummaryButtonClick = onOpenTldrSummary,
                            eventSink = eventSink,
                        )
                    }
                }
            }
        }
    }
}

private const val SharedTransitionOrigin = "Home"

private val NavigationIslandClearance = 80.dp

private val ListCacheWindow = LazyLayoutCacheWindow(ahead = 300.dp, behind = 300.dp)

@Composable
context(sharedTransitionScope: SharedTransitionScope, animatedVisibilityScope: AnimatedVisibilityScope)
private fun ContentUi(
    listState: LazyListState,
    items: List<HomeFeedItem>,
    showTransientError: Boolean,
    onItemClick: (FeedItem) -> Unit,
    onTldrSummaryButtonClick: (FeedItem) -> Unit,
    eventSink: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) = trace("HomeFeedList") {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.testTag("home:feedList"),
            state = listState,
            contentPadding = calculateListContentPadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            cacheWindow = ListCacheWindow,
        ) {
            items(
                items,
                key = { item ->
                    when (item) {
                        is HomeFeedItem.SectionHeader -> item.title
                        is HomeFeedItem.Item -> item.displayableFeedItem.value.id
                    }
                },
                contentType = { item ->
                    when (item) {
                        is HomeFeedItem.SectionHeader -> HomeFeedItem.SectionHeader::class.simpleName
                        is HomeFeedItem.Item -> item.displayableFeedItem.value::class.simpleName
                    }
                },
            ) {
                FeedItemUi(
                    homeFeedItem = it,
                    onItemClick = onItemClick,
                    onTldrSummaryButtonClick = onTldrSummaryButtonClick,
                    eventSink = eventSink,
                )
            }
        }
        CapturedAnimatedVisibility(
            visible = showTransientError,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            TransientErrorBanner(onDismiss = { eventSink(HomeUiEvent.DismissTransientError) })
        }
        LaunchedEffect(showTransientError) {
            if (showTransientError) {
                delay(TransientErrorDurationMillis.milliseconds)
                eventSink(HomeUiEvent.DismissTransientError)
            }
        }
    }
}

@Composable
context(sharedTransitionScope: SharedTransitionScope, animatedVisibilityScope: AnimatedVisibilityScope)
private fun LazyItemScope.FeedItemUi(
    homeFeedItem: HomeFeedItem,
    onItemClick: (FeedItem) -> Unit,
    onTldrSummaryButtonClick: (FeedItem) -> Unit,
    eventSink: (HomeUiEvent) -> Unit,
) = with(sharedTransitionScope) {
    when (homeFeedItem) {
        is HomeFeedItem.SectionHeader -> {
            trace("HomeFeedSectionHeader") {
                Text(
                    text = homeFeedItem.title,
                    style = KSTheme.typography.titleMedium,
                    color = KSTheme.colorScheme.onBackgroundMuted,
                    modifier = Modifier.animateItem(),
                )
            }
        }

        is HomeFeedItem.Item -> {
            val (item = value, displayablePublishTime) = homeFeedItem.displayableFeedItem
            when (item) {
                is FeedItem.KotlinBlog -> {
                    KotlinBlogCard(
                        item = item.toDisplayable(displayablePublishTime),
                        onItemClick = onItemClick,
                        onSaveButtonClick = {
                            eventSink(HomeUiEvent.ToggleSavedForLater(item))
                        },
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
                        onSaveButtonClick = {
                            eventSink(HomeUiEvent.ToggleSavedForLater(item))
                        },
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
                        onSaveButtonClick = {
                            eventSink(HomeUiEvent.ToggleSavedForLater(item))
                        },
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
                        onSaveButtonClick = {
                            eventSink(HomeUiEvent.ToggleSavedForLater(item))
                        },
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

private const val TransientErrorDurationMillis = 3000L

@Composable
private fun LoadingSkeletonUi(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        repeat(SkeletonItemCount) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(16.dp),
                color = KSTheme.colorScheme.surface,
            ) {}
        }
    }
}

private const val SkeletonItemCount = 10

@Composable
private fun calculateListContentPadding(): PaddingValues {
    return PaddingValues(
        top = 24.dp,
        start = 24.dp,
        end = 24.dp,
        bottom = 120.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
    )
}

private val HomeUiState.contentKey: Int
    get() = when (this) {
        is HomeUiState.Loading -> 0
        is HomeUiState.Error -> 1
        is HomeUiState.Content -> 2
    }
