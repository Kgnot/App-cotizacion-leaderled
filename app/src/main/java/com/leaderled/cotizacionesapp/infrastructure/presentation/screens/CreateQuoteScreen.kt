package com.leaderled.cotizacionesapp.infrastructure.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.leaderled.cotizacionesapp.domain.model.QuoteStatus
import com.leaderled.cotizacionesapp.infrastructure.di.view_model.CreateQuoteViewModel
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.AddedItemsSection
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.ClientSection
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.ConditionsSection
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.ProductSection
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.SummaryBottomBar
import com.leaderled.cotizacionesapp.infrastructure.presentation.components.createquote.TaxSection
import com.leaderled.cotizacionesapp.infrastructure.presentation.ui.PdfIntentLauncher
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQuoteScreen(
    navController: NavHostController,
    viewModel: CreateQuoteViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val locale = Locale.Builder().setLanguage("es").setRegion("CO").build()
    val currencyFormat = NumberFormat.getCurrencyInstance(locale)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Editar cotización" else "Nueva cotización") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        bottomBar = {
            SummaryBottomBar(
                taxResult = viewModel.form.taxResult,
                currencyFormat = currencyFormat,
                isSaving = viewModel.isSaving,
                isEditing = viewModel.isEditing,
                generatedPdfFile = viewModel.generatedPdfFile,
                onDraft = { viewModel.submitQuote(QuoteStatus.DRAFT) },
                onGenerate = { viewModel.submitQuote(QuoteStatus.FINAL) },
                onPreview = { PdfIntentLauncher.preview(context, it) },
                onShare = { PdfIntentLauncher.share(context, it) },
                onBack = { navController.popBackStack() },
                statusMessage = viewModel.statusMessage,
                errorMessage = viewModel.errorMessage,
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ClientSection(viewModel)
            ProductSection(viewModel)
            TaxSection(viewModel.form)
            ConditionsSection(viewModel.form)
            AddedItemsSection(viewModel)
            Spacer(Modifier.height(80.dp))
        }
    }
}