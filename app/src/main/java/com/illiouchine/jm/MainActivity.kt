package com.illiouchine.jm

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.illiouchine.jm.filters.BallotsFilterInterface
import com.illiouchine.jm.filters.NoBallotsFilter
import com.illiouchine.jm.service.ExchangeUriService
import com.illiouchine.jm.ui.composable.scaffold.MjuScaffold
import com.illiouchine.jm.ui.composable.spacer.MediumVerticalSpacer
import com.illiouchine.jm.ui.composable.title.ScreenTitle
import com.illiouchine.jm.ui.navigator.Screens
import com.illiouchine.jm.ui.navigator.TopLevelBackStack
import com.illiouchine.jm.ui.screen.AboutScreen
import com.illiouchine.jm.ui.screen.BallotsQrExportScreen
import com.illiouchine.jm.ui.screen.BallotsQrImportScreen
import com.illiouchine.jm.ui.screen.HomeScreen
import com.illiouchine.jm.ui.screen.EasterEggScreen
import com.illiouchine.jm.ui.screen.OnBoardingScreen
import com.illiouchine.jm.ui.screen.PollQrExportScreen
import com.illiouchine.jm.ui.screen.PollQrImportScreen
import com.illiouchine.jm.ui.screen.PollSetupScreen
import com.illiouchine.jm.ui.screen.PollVotingScreen
import com.illiouchine.jm.ui.screen.ResultScreen
import com.illiouchine.jm.ui.screen.SettingsScreen
import com.illiouchine.jm.ui.screen.help.LotteryHelpScreen
import com.illiouchine.jm.ui.screen.help.OpinionHelpScreen
import com.illiouchine.jm.ui.screen.help.ProportionsHelpScreen
import com.illiouchine.jm.ui.theme.JmTheme
import com.illiouchine.jm.ui.theme.Theme
import com.illiouchine.jm.ui.theme.spacing
import com.illiouchine.jm.viewmodel.BallotsQrExportViewModel
import com.illiouchine.jm.viewmodel.BallotsQrImportViewModel
import com.illiouchine.jm.viewmodel.HomeViewModel
import com.illiouchine.jm.viewmodel.OnboardingViewModel
import com.illiouchine.jm.viewmodel.PollQrExportViewModel
import com.illiouchine.jm.viewmodel.PollQrImportViewModel
import com.illiouchine.jm.viewmodel.PollResultViewModel
import com.illiouchine.jm.viewmodel.PollSetupViewModel
import com.illiouchine.jm.viewmodel.PollVotingViewModel
import com.illiouchine.jm.viewmodel.SettingsViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.qualifier.named

/**
 * For simplicity, we've done everything in one, big main activity.
 * This is the glue that ties it all together.
 */
class MainActivity : ComponentActivity() {

    // Feature: we can request any service we want via koin, our dependency injection container.
    //          See ./MajorityUrnApplication.kt where services are declared.

    private val exchangeUriService: ExchangeUriService = get()
    private val legacyExchangeUriService: ExchangeUriService = get(
        qualifier = named("LegacyExchangeUriService"),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            // Rule: the screen should never lock during the voting/result phase of the poll
            // Therefore, we clear the flag here and set it on in the appropriate screens.
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            // Retained variables survive activity recreations (eg: orientation change)
            // https://developer.android.com/develop/ui/compose/state-lifespans
            val topLevelBackStack = retain { TopLevelBackStack(Screens.Home) }

            val context = applicationContext
            val intent = getIntent()
            if (Intent.ACTION_VIEW == intent.action) {
                // We arrived here via QR Code scanning.  (We do not get to choose the action.)
                // We do not want to run another activity instance, so we GTFO.
                // This intent will either recall the existing activity or run a new one.
                val mainIntent = Intent(this, MainActivity::class.java)
                @Suppress("UsePropertyAccessSyntax")
                mainIntent.setAction(Intent.ACTION_MAIN)
                mainIntent.addCategory(Intent.CATEGORY_LAUNCHER)
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                mainIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                @Suppress("UsePropertyAccessSyntax")
                mainIntent.setData(intent.data)
                startActivity(mainIntent)
                finish()
            } else if (Intent.ACTION_MAIN == intent.action) {
                val uri = intent.data
                if (uri != null) {
                    LaunchedEffect(uri.toString()) {
                        // Debug
                        // Toast.makeText(context, uri.host, Toast.LENGTH_LONG).show()
                        // Toast.makeText(context, uri.path, Toast.LENGTH_LONG).show()

                        if (
                            exchangeUriService.uriMatchesPoll(uri) ||
                            legacyExchangeUriService.uriMatchesPoll(uri)
                        ) {
                            val compressedDataString = uri.pathSegments.last()
                            topLevelBackStack.add(
                                Screens.PollQrImport(
                                    encodedContent = compressedDataString,
                                )
                            )
                        } else if (
                            exchangeUriService.uriMatchesBallots(uri) ||
                            legacyExchangeUriService.uriMatchesBallots(uri)
                        ) {
                            val compressedDataString = uri.pathSegments.last()
                            topLevelBackStack.add(
                                Screens.BallotsQrImport(
                                    encodedContent = compressedDataString,
                                )
                            )
                        } else {
                            Toast.makeText(
                                context,
                                "Error: unsupported URI.",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                }
            }

            JmTheme {
                NavDisplay(
                    backStack = topLevelBackStack.currentBackStack,
                    onBack = { topLevelBackStack.removeLast() },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entry<Screens.Home> {
                            val homeViewModel: HomeViewModel by viewModel()
                            val homeViewState by homeViewModel.homeViewState.collectAsState()

                            SideEffect { homeViewModel.initialize() }

                            LaunchedEffect(Unit) {
                                homeViewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            HomeScreen(
                                modifier = Modifier,
                                onBottomBarItemSelected = { topLevelBackStack.switchTopLevel(it) },
                                homeViewState = homeViewState,
                                onSetupBlankPoll = homeViewModel::setupBlankPoll,
                                onSetupTemplatePoll = homeViewModel::setupPollFromTemplate,
                                onSetupClonePoll = homeViewModel::clonePoll,
                                onResumePoll = homeViewModel::resumePoll,
                                onShowResult = homeViewModel::showResult,
                                onDeletePoll = homeViewModel::deletePoll,
                                onExportPoll = homeViewModel::exportPoll,
                                onExportBallots = homeViewModel::exportBallots,
                            )
                        }
                        entry<Screens.About> {
                            AboutScreen(
                                modifier = Modifier,
                                onShowSpirograph = { topLevelBackStack.add(Screens.Loader) },
                                onBottomBarItemSelected = { topLevelBackStack.switchTopLevel(it) },
                            )
                        }
                        entry<Screens.Loader> {
                            EasterEggScreen(
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        entry<Screens.Onboarding> {
                            val onBoardingViewModel: OnboardingViewModel by viewModel()
                            LaunchedEffect(Unit) {
                                onBoardingViewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }
                            OnBoardingScreen(
                                onFinish = onBoardingViewModel::finish,
                            )
                        }
                        entry<Screens.PollSetup> { key ->
                            val pollSetupViewModel: PollSetupViewModel by viewModel()
                            val pollSetupViewState by pollSetupViewModel.pollSetupViewState.collectAsState()

                            LaunchedEffect(Unit) {
                                pollSetupViewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            LaunchedEffect(key.hashCode()) {
                                pollSetupViewModel.initialize(
                                    cloneablePollId = key.cloneablePollId,
                                    pollTemplateSlug = key.pollTemplateSlug,
                                )
                            }

                            PollSetupScreen(
                                modifier = Modifier,
                                onBottomBarItemSelected = { topLevelBackStack.switchTopLevel(it) },
                                pollSetupState = pollSetupViewState,
                                onAddSubject = pollSetupViewModel::addSubject,
                                onAddProposal = pollSetupViewModel::addProposal,
                                onRemoveProposal = pollSetupViewModel::removeProposal,
                                onGradingSelected = pollSetupViewModel::selectGrading,
                                onSetupFinished = pollSetupViewModel::finishSetup,
                                onDismissFeedback = pollSetupViewModel::clearFeedback,
                                onGetSubjectSuggestion = pollSetupViewModel::refreshSubjectSuggestion,
                                onGetProposalSuggestion = pollSetupViewModel::refreshProposalSuggestion,
                                onClearSubjectSuggestion = pollSetupViewModel::clearSubjectSuggestion,
                                onClearProposalSuggestion = pollSetupViewModel::clearProposalSuggestion,
                            )
                        }
                        entry<Screens.PollVote> { key ->
                            val pollVotingViewModel: PollVotingViewModel by viewModel()
                            val pollVotingViewState by pollVotingViewModel.pollVotingViewState.collectAsState()

                            LaunchedEffect(Unit) {
                                pollVotingViewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            LaunchedEffect(key.id) {
                                pollVotingViewModel.initVotingSessionForPoll(key.id)
                            }

                            // Hotfix: Wait for the state to be updated by initVotingSessionForPoll
                            // Otherwise pollVotingViewState.pinScreens may be true when it should not,
                            // albeit only once after setting the "pin auto." Setting to false.
                            val waitAnimation = remember { Animatable(0f) }
                            LaunchedEffect(pollVotingViewState.pinScreens) {
                                waitAnimation.animateTo(1f, tween(1000))
                                perhapsPinApplication(pollVotingViewState.pinScreens)
                            }

                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

                            PollVotingScreen(
                                modifier = Modifier,
                                pollVotingState = pollVotingViewState,
                                onStartVoting = pollVotingViewModel::initParticipantVotingSession,
                                onJudgmentCast = pollVotingViewModel::castJudgment,
                                onBallotUpdated = pollVotingViewModel::updateBallot,
                                onBallotConfirmed = pollVotingViewModel::confirmBallot,
                                onBallotCanceled = pollVotingViewModel::cancelBallot,
                                onCancelLastJudgment = pollVotingViewModel::cancelLastJudgment,
                                onFinish = pollVotingViewModel::finalizePoll,
                                onTryToGoBack = pollVotingViewModel::tryToGoBack,
                            )
                        }
                        entry<Screens.PollResult> { key ->
                            val context = LocalContext.current
                            val pollResultViewModel: PollResultViewModel by viewModel()

                            // TBD: how to make this rememberSaveable ?
                            // (anyhow soon we'll have a whole list/tree of filters)
                            var ballotsFilter by remember(key.id) {
                                mutableStateOf<BallotsFilterInterface>(NoBallotsFilter())
                            }

                            LaunchedEffect(key.id, ballotsFilter) {
                                pollResultViewModel.initializePollResultById(
                                    context = context,
                                    pollId = key.id,
                                    ballotFilter = ballotsFilter,
                                )
                            }

                            val pollResultViewState by pollResultViewModel.viewState.collectAsState()

                            LaunchedEffect(Unit) {
                                pollResultViewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                            if (pollResultViewState.poll != null) {
                                ResultScreen(
                                    modifier = Modifier,
                                    state = pollResultViewState,
                                    onFinish = pollResultViewModel::onFinish,
                                    onShowProportionsHelp = {
                                        topLevelBackStack.add(Screens.ProportionsHelp)
                                    },
                                    onShowLotteryHelp = {
                                        topLevelBackStack.add(Screens.LotteryHelp)
                                    },
                                    onShowOpinionHelp = {
                                        topLevelBackStack.add(Screens.OpinionHelp)
                                    },
                                    onBallotsFilterUpdate = { filter ->
                                        ballotsFilter = filter

                                        // TBD: we should not do this here, yet we have to (?)
                                        pollResultViewModel.initializePollResultById(
                                            context = context,
                                            pollId = key.id,
                                            ballotFilter = ballotsFilter,
                                        )
                                    },
                                )
                            }
                        }
                        entry<Screens.PollQrExport> { key ->
                            val context = LocalContext.current
                            val viewModel: PollQrExportViewModel by viewModel()

                            LaunchedEffect(key.id) {
                                viewModel.initializeFromPollId(
                                    context = context,
                                    pollId = key.id,
                                )
                            }

                            val viewState by viewModel.viewState.collectAsState()

                            LaunchedEffect(Unit) {
                                viewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            // Showing a QR Code in the Export screen; best keep the screen alight.
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

                            if (viewState.hasPoll()) {
                                PollQrExportScreen(
                                    modifier = Modifier,
                                    state = viewState,
                                    onBack = viewModel::onBack,
                                )
                            } else {
                                // TBD: perhaps we should create a ErrorScreen ?
                                Text(text = "No poll to export.")
                            }
                        }
                        entry<Screens.PollQrImport> { key ->
                            val context = LocalContext.current
                            val viewModel: PollQrImportViewModel by viewModel()

                            LaunchedEffect(key.encodedContent) {
                                viewModel.initialize(
                                    context = context,
                                    qrUriPathDatum = key.encodedContent,
                                )
                            }

                            val viewState by viewModel.viewState.collectAsState()

                            LaunchedEffect(Unit) {
                                viewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            PollQrImportScreen(
                                modifier = Modifier,
                                state = viewState,
                                onConfirm = viewModel::onConfirm,
                                onCancel = viewModel::onCancel,
                            )
                        }
                        entry<Screens.BallotsQrExport> { key ->
                            val context = LocalContext.current
                            val viewModel: BallotsQrExportViewModel by viewModel()

                            LaunchedEffect(key.pollId) {
                                viewModel.initializeFromPollId(
                                    context = context,
                                    pollId = key.pollId,
                                )
                            }

                            val viewState by viewModel.viewState.collectAsState()

                            LaunchedEffect(Unit) {
                                viewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            // Showing a QR Code in the Export screen; light the beacons!
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

                            if (viewState.poll != null) {
                                BallotsQrExportScreen(
                                    modifier = Modifier,
                                    state = viewState,
                                    onBack = viewModel::onBack,
                                )
                            } else {
                                // TODO: use a proper LoaderScreen
                                MjuScaffold(
                                    modifier = Modifier.fillMaxSize(),
                                ) { innerPadding ->
                                    Column(
                                        modifier = Modifier
                                            .padding(paddingValues = innerPadding)
                                    ) {
                                        ScreenTitle(
                                            text = stringResource(R.string.action_export_ballots),
                                        )
                                        MediumVerticalSpacer()
                                        Text(
                                            modifier = Modifier
                                                .padding(vertical = Theme.spacing.medium)
                                                .align(Alignment.CenterHorizontally),
                                            text = "Generating QR Codes…",
                                        )
                                        MediumVerticalSpacer()
                                        Button(
                                            modifier = Modifier
                                                .padding(vertical = Theme.spacing.medium)
                                                .align(Alignment.CenterHorizontally),
                                            onClick = viewModel::onBack,
                                        ) { Text(stringResource(R.string.action_cancel)) }
                                    }
                                }
                            }
                        }
                        entry<Screens.BallotsQrImport> { key ->
                            val context = LocalContext.current
                            val viewModel: BallotsQrImportViewModel by viewModel()

                            LaunchedEffect(key.encodedContent) {
                                viewModel.initialize(
                                    context = context,
                                    qrUriPathDatum = key.encodedContent,
                                )
                            }

                            val viewState by viewModel.viewState.collectAsState()

                            LaunchedEffect(Unit) {
                                viewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            BallotsQrImportScreen(
                                modifier = Modifier,
                                state = viewState,
                                onConfirm = viewModel::onConfirm,
                                onCancel = viewModel::onCancel,
                            )
                        }
                        entry<Screens.ProportionsHelp> {
                            ProportionsHelpScreen(
                                modifier = Modifier.fillMaxSize(),
                                onNavigateBack = { topLevelBackStack.removeLast() },
                            )
                        }
                        entry<Screens.LotteryHelp> {
                            LotteryHelpScreen(
                                modifier = Modifier.fillMaxSize(),
                                onNavigateBack = { topLevelBackStack.removeLast() },
                            )
                        }
                        entry<Screens.OpinionHelp> {
                            OpinionHelpScreen(
                                modifier = Modifier.fillMaxSize(),
                                onNavigateBack = { topLevelBackStack.removeLast() },
                            )
                        }
                        entry<Screens.Settings> {
                            val settingsViewModel: SettingsViewModel by viewModel()
                            val settingsViewState by settingsViewModel.settingsViewState.collectAsState()

                            LaunchedEffect(Unit) {
                                settingsViewModel.navEvents.collect { event ->
                                    topLevelBackStack.handle(event)
                                }
                            }

                            SideEffect { settingsViewModel.initialize() }

                            SettingsScreen(
                                modifier = Modifier,
                                onBottomBarItemSelected = { topLevelBackStack.switchTopLevel(it) },
                                settingsState = settingsViewState,
                                onShowOnBoardingRequested = settingsViewModel::showOnBoarding,
                                onPlaySoundChange = settingsViewModel::updatePlaySound,
                                onPinScreenChange = settingsViewModel::updatePinScreen,
                                onHighestGradeOnTheLeftChange = settingsViewModel::updateHighestGradeOnTheLeft,
                                onDefaultGradingSelected = settingsViewModel::updateDefaultGrading,
                                onDismissFeedback = {},
                            )
                        }
                    }
                )
            }
        }
    }

    private fun perhapsPinApplication(pinScreen: Boolean) {
        val activityManager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        if (pinScreen && activityManager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
            startLockTask()
        }
    }

    companion object {
        fun createIntent(context: Context): Intent {
            return Intent(context, MainActivity::class.java)
        }
    }
}
