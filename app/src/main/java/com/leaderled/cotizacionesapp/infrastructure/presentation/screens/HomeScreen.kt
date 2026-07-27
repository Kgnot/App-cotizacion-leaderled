package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.HomeViewModel
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.ProfileViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.DashboardTopClients
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.HomeTopBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.ProfileSheet
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.QuoteHeroCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.StatsCarousel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.TrendRange
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.profileAvatarColors
import com.leaderled.cotizacionesapp.infrastructure.presentation.navigation.Screen
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val locale = remember { Locale.Builder().setLanguage("es").setRegion("CO").build() }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(locale) }

    val profileName by profileViewModel.profileName.collectAsState()
    val profileColorIndex by profileViewModel.profileColorIndex.collectAsState()
    val profileColor = profileAvatarColors.getOrElse(profileColorIndex) { profileAvatarColors.first() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var selectedRange by remember { mutableStateOf(TrendRange.MONTH) }
    var showProfileSheet by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        //
        // SI ESTÁ CARGANDO, MUESTRA LA RUEDA. SI NO, MUESTRA EL CONTENIDO.
        if (viewModel.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 20.dp),
            ) {
                HomeTopBar(
                    userName = profileName.ifBlank { null },
                    userInitials = profileName.take(1).ifBlank { "?" }.uppercase(),
                    avatarColor = profileColor,
                    onMenuClick = { navController.navigate(Screen.Settings.route) },
                    onUserClick = { showProfileSheet = true },
                )

                Spacer(Modifier.height(20.dp))

                QuoteHeroCard(
                    monthlyLabel = "Cotizaciones este mes",
                    monthlyTotal = "${viewModel.trendData.lastOrNull()?.toInt() ?: 0}",
                    trendData = viewModel.trendData,
                    selectedRange = selectedRange,
                    onRangeSelected = { selectedRange = it },
                    onNewQuoteClick = { navController.navigate(Screen.Quotes.route) },
                )

                Spacer(Modifier.height(14.dp))

                StatsCarousel(
                    totalClients = viewModel.totalClients,
                    totalProducts = viewModel.totalProducts,
                    totalQuotes = viewModel.totalQuotes,
                    totalRevenue = viewModel.totalRevenue,
                    trendData = viewModel.trendData,
                    approvedQuotes = viewModel.approvedQuotes,
                    cancelledQuotes = viewModel.cancelledQuotes,
                    pendingQuotes = viewModel.pendingQuotes,
                    currencyFormat = currencyFormat
                )

                Spacer(Modifier.height(14.dp))

                DashboardTopClients(
                    stats = viewModel.stats,
                    currencyFormat = currencyFormat
                )

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showProfileSheet) {
        var tempName by remember { mutableStateOf(profileName) }
        var tempColor by remember { mutableStateOf(profileColor) }

        ProfileSheet(
            name = tempName,
            selectedColor = tempColor,
            onNameChange = { tempName = it },
            onColorSelected = { tempColor = it },
            onSave = {
                profileViewModel.saveProfile(tempName, profileAvatarColors.indexOf(tempColor))
                showProfileSheet = false
            },
            onDismiss = { showProfileSheet = false },
        )
    }
}