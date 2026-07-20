package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.MoreSheet
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.ProfileSheet
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.QuoteHeroCard
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.StatMiniCardData
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.StatMiniCardRow
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.TopClientItem
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.TrendRange
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.home.defaultMoreSheetItems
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
    // leemos los datos del datastore
    val profileName by profileViewModel.profileName.collectAsState()
    val profileColorIndex by profileViewModel.profileColorIndex.collectAsState()
    val profileColor =
        profileAvatarColors.getOrElse(profileColorIndex) { profileAvatarColors.first() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Estados de UI local
    var selectedRange by remember { mutableStateOf(TrendRange.MONTH) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }


    val topClients = remember(viewModel.stats) {
        viewModel.stats
            .sortedByDescending { it.totalRevenue }
            .take(4)
            .map {
                TopClientItem(
                    name = it.clientName,
                    formattedAmount = currencyFormat.format(it.totalRevenue)
                )
            }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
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

            StatMiniCardRow(
                items = listOf(
                    StatMiniCardData(Icons.Default.People, "Clientes", "${viewModel.totalClients}"),
                    StatMiniCardData(
                        Icons.Default.Inventory2,
                        "Productos",
                        "${viewModel.totalProducts}"
                    ),
                ),
            )

            Spacer(Modifier.height(14.dp))


            DashboardTopClients(
                stats = viewModel.stats,
                currencyFormat = currencyFormat
            )

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showMoreSheet) {
        MoreSheet(
            items = defaultMoreSheetItems,
            onItemClick = { showMoreSheet = false },
            onDismiss = { showMoreSheet = false },
        )
    }

    if (showProfileSheet) {
        // Pasamos los estados iniciales locales para que el Sheet no parpadee al escribir
        var tempName by remember { mutableStateOf(profileName) }
        var tempColor by remember { mutableStateOf(profileColor) }

        ProfileSheet(
            name = tempName,
            selectedColor = tempColor,
            onNameChange = { tempName = it },
            onColorSelected = { tempColor = it },
            onSave = {
                /// guardamos en el dispositivo
                profileViewModel.saveProfile(tempName, profileAvatarColors.indexOf(tempColor))
                showProfileSheet = false
            },
            onDismiss = { showProfileSheet = false },
        )
    }
}