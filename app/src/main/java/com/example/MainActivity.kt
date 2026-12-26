package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MainTab
import com.example.ui.components.SikkaBottomNavBar
import com.example.ui.components.SikkaTopHeader
import com.example.ui.screens.AccountWalletScreen
import com.example.ui.screens.HomeBookingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.QuickCraneScreen
import com.example.ui.screens.RatingCaptainDialog
import com.example.ui.theme.BgLight
import com.example.ui.theme.SikkaTheme
import com.example.viewmodel.SikkaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SikkaTheme {
                SikkaApp()
            }
        }
    }
}

@Composable
private fun SikkaApp(
    viewModel: SikkaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedbackMessage) {
        val message = state.feedbackMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    // Gate app on first launch until user logs in with name & Iraqi phone number
    if (!state.isLoggedIn) {
        LoginScreen(
            onLoginSuccess = { name, phone -> viewModel.loginUser(name, phone) }
        )
        return
    }

    // Back handling for secondary customer tabs
    BackHandler(enabled = state.activeTab != MainTab.HOME && state.activeTrackingOrder == null) {
        viewModel.selectTab(MainTab.HOME)
    }

    val activeOrder = state.activeTrackingOrder
    val showBottomBar = activeOrder == null

    Scaffold(
        containerColor = BgLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (activeOrder == null) {
                SikkaTopHeader(
                    onAccountClick = { viewModel.selectTab(MainTab.ACCOUNT) }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                SikkaBottomNavBar(
                    activeTab = state.activeTab,
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeOrder != null) {
                OrderTrackingScreen(
                    order = activeOrder,
                    onBack = { viewModel.closeTracking() },
                    onAdvanceStage = { viewModel.advanceOrderStage(activeOrder.id) },
                    onCancelOrder = { viewModel.cancelActiveOrder(activeOrder.id) },
                    onOpenRating = { viewModel.openRatingDialog(activeOrder.id) }
                )
            } else {
                Crossfade(
                    targetState = state.activeTab,
                    animationSpec = tween(durationMillis = 220),
                    label = "screen_crossfade"
                ) { tab ->
                    when (tab) {
                        MainTab.HOME -> {
                            HomeBookingScreen(
                                state = state,
                                onSelectVehicle = viewModel::selectVehicle,
                                onSetPickup = viewModel::setPickup,
                                onSetDropoff = viewModel::setDropoff,
                                onSetStop = viewModel::setExtraStop,
                                onToggleExtraStop = viewModel::toggleExtraStopRow,
                                onStartMapPick = viewModel::startMapPick,
                                onMapTap = viewModel::handleMapTap,
                                onGpsLocate = viewModel::applyGpsLocation,
                                onApplyWazeLink = viewModel::applyWazeLink,
                                onLandmarkChange = viewModel::updateLandmark,
                                onSelectCargo = viewModel::selectCargo,
                                onCustomCargoNoteChange = viewModel::updateCustomCargoNote,
                                onCargoImagePicked = viewModel::setCargoImageUri,
                                onToggleHelper = viewModel::toggleHelper,
                                onSelectCraneIssue = viewModel::selectCraneIssue,
                                onPromoInputChange = viewModel::updatePromoInput,
                                onApplyPromo = { viewModel.applyPromoCode() },
                                onApplySpecificPromo = { code -> viewModel.applyPromoCode(code) },
                                onClearPromo = viewModel::clearPromo,
                                onAddCustomPromo = viewModel::addCustomPromo,
                                onDeleteCustomPromo = viewModel::deleteCustomPromo,
                                onAdjustNegotiation = viewModel::adjustNegotiation,
                                onResetNegotiation = viewModel::resetNegotiation,
                                onPlaceOrder = { viewModel.placeOrder(forceCrane = false) },
                                onGovernorateJump = viewModel::jumpToGovernorate
                            )
                        }
                        MainTab.CRANE -> {
                            QuickCraneScreen(
                                state = state,
                                onSelectIssue = viewModel::selectCraneIssue,
                                onGpsLocate = viewModel::applyGpsLocation,
                                onLandmarkChange = viewModel::updateLandmark,
                                onDispatchCrane = { viewModel.placeOrder(forceCrane = true) }
                            )
                        }
                        MainTab.ORDERS -> {
                            OrdersHistoryScreen(
                                orders = state.customerOrders,
                                onTrackOrder = viewModel::openOrderTracking,
                                onRateOrder = viewModel::openRatingDialog
                            )
                        }
                        MainTab.ACCOUNT -> {
                            AccountWalletScreen(
                                state = state,
                                onTopUpWallet = viewModel::topUpDemoWallet,
                                onApplyPromoCode = viewModel::applyPromoFromWallet,
                                onAddCustomPromo = viewModel::addCustomPromo,
                                onDeleteCustomPromo = viewModel::deleteCustomPromo,
                                onLogout = viewModel::logoutUser
                            )
                        }
                    }
                }
            }
        }
    }

    // Completion Rating Dialog (1-5 stars + optional note)
    val ratingOrderId = state.showRatingDialogForOrderId
    if (ratingOrderId != null) {
        val orderToRate = state.allOrders.firstOrNull { it.id == ratingOrderId }
        if (orderToRate != null) {
            RatingCaptainDialog(
                captainName = orderToRate.captainName,
                onDismiss = { viewModel.dismissRatingDialog() },
                onSubmit = { stars, note ->
                    viewModel.submitRating(orderToRate.id, stars, note)
                }
            )
        }
    }
}
