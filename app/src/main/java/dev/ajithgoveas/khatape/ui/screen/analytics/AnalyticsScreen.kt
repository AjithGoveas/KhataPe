package dev.ajithgoveas.khatape.ui.screen.analytics

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalPlay
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.ui.components.AnalyticsCard
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.AvatarSize
import dev.ajithgoveas.khatape.ui.components.DynamicSearchBar
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.components.charts.barChart.BarChart
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.PieChart
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.PieChartData
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.navigation.AdaptiveNavigationRail
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.theme.LocalWindowSizeClass
import dev.ajithgoveas.khatape.ui.theme.WindowWidthSizeClass
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun AnalyticsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val khataColors = LocalKhataColors.current

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Sequential Entrance Animation Control
    val visibleState = remember {
        MutableTransitionState(initialState = false).apply { targetState = true }
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is AnalyticsSideEffect.GeneratePdfFile -> {
                    val cachedFile = generateStatementPdf(
                        context = context,
                        fileName = effect.fileName,
                        rangeLabel = effect.rangeLabel,
                        overview = effect.overview,
                        transactions = effect.transactions
                    )

                    if (cachedFile != null) {
                        // 1. Direct Download Option: Save to Downloads folder
                        val isSaved = savePdfToDownloads(context, cachedFile, effect.fileName)

                        // 2. Share PDF via system sharing panel
                        try {
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                cachedFile
                            )

                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, "KhataPe Monthly Statement")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }

                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    "Share PDF Statement"
                                )
                            )

                            val toastMsg = if (isSaved) {
                                "Saved to Downloads & opening share panel"
                            } else {
                                "Opening share panel"
                            }
                            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            if (isSaved) {
                                Toast.makeText(context, "Saved to Downloads", Toast.LENGTH_SHORT)
                                    .show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Export failed: ${e.localizedMessage}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Failed to render PDF statement",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                is AnalyticsSideEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Crossfade(targetState = uiState.isLoading, label = "LoadingFade") { isLoading ->
                if (isLoading) {
                    LoadingState(
                        modifier = Modifier.fillMaxSize(),
                        type = dev.ajithgoveas.khatape.ui.components.SkeletonType.ANALYTICS
                    )
                } else {
                    AnalyticsContent(
                        uiState = uiState,
                        visibleState = visibleState,
                        navController = navController,
                        onTimeframeChange = { viewModel.onEvent(AnalyticsEvent.SetTimeframe(it)) },
                        onExportClick = { viewModel.onEvent(AnalyticsEvent.ExportStatementClicked) },
                        innerPadding = innerPadding,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        isSearchActive = isSearchActive,
                        onToggleSearch = {
                            isSearchActive = it
                            if (!it) searchQuery = ""
                        }
                    )
                }
            }
        }
    }
}

private fun savePdfToDownloads(context: Context, file: File, fileName: String): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    file.inputStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                true
            } else false
        } else {
            val downloadsDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destFile = File(downloadsDir, fileName)
            file.inputStream().use { inputStream ->
                destFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            true
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

private fun generateStatementPdf(
    context: Context,
    fileName: String,
    rangeLabel: String,
    overview: BalanceOverview,
    transactions: List<StatementData>
): File? {
    try {
        val pdfDocument = PdfDocument()

        val paint = Paint()
        val textPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.BLACK
        }

        // Font faces definitions
        val titleTypeface = Typeface.create(
            Typeface.DEFAULT,
            Typeface.BOLD
        )
        val regularTypeface = Typeface.create(
            Typeface.DEFAULT,
            Typeface.NORMAL
        )

        val itemsPerPage = 22
        val totalPages = ((transactions.size + itemsPerPage - 1) / itemsPerPage).coerceAtLeast(1)

        for (pageIndex in 0 until totalPages) {
            val pageInfo =
                PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // --- 1. PREMIUM IMMERSIVE DARK HEADER BAR BLOCK ---
            paint.color = "#121214".toColorInt() // Match app dark background
            canvas.drawRect(0f, 0f, 595f, 130f, paint)

            // Overlapping rings brand logo mark
            paint.color = "#6B58F5".toColorInt()
            canvas.drawCircle(48f, 50f, 10f, paint)

            paint.color = "#FFFFFF".toColorInt()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f
            canvas.drawCircle(58f, 50f, 10f, paint)
            paint.style = Paint.Style.FILL // restore fill

            // Header elements
            textPaint.typeface = titleTypeface
            textPaint.textSize = 24f
            textPaint.color = "#FFFFFF".toColorInt()
            canvas.drawText("KhataPe", 78f, 58f, textPaint)

            textPaint.typeface = regularTypeface
            textPaint.textSize = 9.5f
            textPaint.color = "#A1A1AA".toColorInt() // Muted gray
            canvas.drawText("Page ${pageIndex + 1} of $totalPages", 485f, 58f, textPaint)

            var yPos = 85f
            textPaint.typeface = titleTypeface
            textPaint.textSize = 12f
            textPaint.color = android.graphics.Color.WHITE
            canvas.drawText("Ledger Account Statement", 40f, yPos, textPaint)

            yPos += 16f
            textPaint.typeface = regularTypeface
            textPaint.textSize = 9.5f
            textPaint.color = "#D4D4D8".toColorInt()
            canvas.drawText(rangeLabel, 40f, yPos, textPaint)

            yPos = 130f

            // Sleek 3dp branded accent line below header banner
            paint.color = "#6B58F5".toColorInt()
            canvas.drawRect(0f, 130f, 595f, 133f, paint)

            // Draw balance summary highlights cards only on Page 1
            if (pageIndex == 0) {
                yPos += 24f

                // --- Card 1: TOTAL RECEIVABLE (GET) ---
                paint.color = "#F0FDF4".toColorInt() // Soft Emerald Fill
                canvas.drawRoundRect(40f, yPos, 195f, yPos + 66f, 8f, 8f, paint)

                paint.color = "#DCFCE7".toColorInt() // Light green stroke
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1f
                canvas.drawRoundRect(40f, yPos, 195f, yPos + 66f, 8f, 8f, paint)
                paint.style = Paint.Style.FILL

                // Card 1 Text
                textPaint.typeface = regularTypeface
                textPaint.textSize = 8f
                textPaint.color = "#047857".toColorInt() // Dark Green Label
                canvas.drawText("RECEIVABLE (GET)", 50f, yPos + 22f, textPaint)

                textPaint.typeface = titleTypeface
                textPaint.textSize = 12.5f
                textPaint.color = "#10B981".toColorInt() // IncomeGreen Value
                canvas.drawText(
                    "₹${"%,.0f".format(overview.totalReceivable)}",
                    50f,
                    yPos + 46f,
                    textPaint
                )

                // --- Card 2: TOTAL PAYABLE (GIVE) ---
                paint.color = "#FEF2F2".toColorInt() // Soft Rose Fill
                canvas.drawRoundRect(210f, yPos, 365f, yPos + 66f, 8f, 8f, paint)

                paint.color = "#FEE2E2".toColorInt() // Light red stroke
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1f
                canvas.drawRoundRect(210f, yPos, 365f, yPos + 66f, 8f, 8f, paint)
                paint.style = Paint.Style.FILL

                // Card 2 Text
                textPaint.typeface = regularTypeface
                textPaint.textSize = 8f
                textPaint.color = "#B91C1C".toColorInt() // Dark Red Label
                canvas.drawText("PAYABLE (GIVE)", 220f, yPos + 22f, textPaint)

                textPaint.typeface = titleTypeface
                textPaint.textSize = 12.5f
                textPaint.color = "#EF4444".toColorInt() // ExpenseRed Value
                canvas.drawText(
                    "₹${"%,.0f".format(overview.totalPayable)}",
                    220f,
                    yPos + 46f,
                    textPaint
                )

                // --- Card 3: NET POSITION ---
                paint.color = "#F5F3FF".toColorInt() // Soft Brand Indigo Fill
                canvas.drawRoundRect(380f, yPos, 555f, yPos + 66f, 8f, 8f, paint)

                paint.color = "#E0E0FF".toColorInt() // Light purple stroke
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1f
                canvas.drawRoundRect(380f, yPos, 555f, yPos + 66f, 8f, 8f, paint)
                paint.style = Paint.Style.FILL

                // Card 3 Text
                textPaint.typeface = regularTypeface
                textPaint.textSize = 8f
                textPaint.color = "#6B58F5".toColorInt() // Purple brand Label
                canvas.drawText("NET POSITION", 390f, yPos + 22f, textPaint)

                // Net Capsule Badge inside Card 3
                val isNetCredit = overview.netBalance >= 0
                val badgeColor = if (isNetCredit) "#10B981" else "#EF4444"
                paint.color = badgeColor.toColorInt()

                val netText =
                    "${if (isNetCredit) "+" else ""}₹${"%,.0f".format(overview.netBalance)}"

                textPaint.textSize = 9.5f
                textPaint.typeface = titleTypeface
                val textWidth = textPaint.measureText(netText)

                val pillLeft = 390f
                val pillTop = yPos + 32f
                val pillRight = pillLeft + textWidth + 14f
                val pillBottom = pillTop + 18f
                canvas.drawRoundRect(pillLeft, pillTop, pillRight, pillBottom, 9f, 9f, paint)

                textPaint.color = android.graphics.Color.WHITE
                canvas.drawText(netText, pillLeft + 7f, pillTop + 12f, textPaint)

                yPos += 86f
            } else {
                yPos += 20f
            }

            // --- 2. TABLE HEADERS RENDER ---
            paint.color = "#F4F5F9".toColorInt() // Clean header gray fill
            canvas.drawRect(40f, yPos, 555f, yPos + 24f, paint)

            // Draw line border around header
            paint.color = "#E4E4E7".toColorInt()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRect(40f, yPos, 555f, yPos + 24f, paint)
            paint.style = Paint.Style.FILL

            textPaint.typeface = titleTypeface
            textPaint.textSize = 9f
            textPaint.color = android.graphics.Color.BLACK
            canvas.drawText("DATE", 48f, yPos + 15f, textPaint)
            canvas.drawText("CONTACT", 160f, yPos + 15f, textPaint)
            canvas.drawText("DESCRIPTION/TAG", 270f, yPos + 15f, textPaint)
            canvas.drawText("TYPE", 410f, yPos + 15f, textPaint)
            canvas.drawText("AMOUNT", 490f, yPos + 15f, textPaint)

            yPos += 24f

            // --- 3. TRANSACTION LIST ROWS ---
            textPaint.typeface = regularTypeface
            textPaint.textSize = 8.5f

            val startIdx = pageIndex * itemsPerPage
            val endIdx = (startIdx + itemsPerPage).coerceAtMost(transactions.size)

            for (i in startIdx until endIdx) {
                val tx = transactions[i]

                // Alternating light row backgrounds for editorial style
                if (i % 2 == 1) {
                    paint.color = "#FAFAFA".toColorInt()
                    canvas.drawRect(40f, yPos, 555f, yPos + 22f, paint)
                }

                textPaint.color = "#000000".toColorInt()
                canvas.drawText(tx.date, 48f, yPos + 14f, textPaint)
                canvas.drawText(tx.friendName, 160f, yPos + 14f, textPaint)

                // Try to parse tag from description (e.g. "[Food] Coffee" or "Coffee [Food]")
                val tagRegex = "\\[(.*?)]".toRegex()
                val matchResult = tagRegex.find(tx.description)
                val tagText = matchResult?.groups?.get(1)?.value
                val cleanDesc =
                    tx.description.replace(tagRegex, "").replace("\\s+".toRegex(), " ").trim()

                var descX = 270f
                if (!tagText.isNullOrEmpty()) {
                    // Draw a tiny category tag pill
                    val tagPaint = Paint().apply {
                        isAntiAlias = true
                        color = "#F4F5F9".toColorInt() // Light gray pill
                    }
                    val tagTextPaint = Paint().apply {
                        isAntiAlias = true
                        color = "#71717A".toColorInt() // Muted gray text
                        textSize = 6.5f
                        typeface = titleTypeface
                    }
                    val tagWidth = tagTextPaint.measureText(tagText.uppercase())
                    val pillWidth = tagWidth + 8f
                    val pillHeight = 11f
                    val pillTop = yPos + 4f
                    val pillBottom = pillTop + pillHeight
                    canvas.drawRoundRect(
                        descX,
                        pillTop,
                        descX + pillWidth,
                        pillBottom,
                        3f,
                        3f,
                        tagPaint
                    )

                    canvas.drawText(tagText.uppercase(), descX + 4f, pillTop + 8f, tagTextPaint)
                    descX += pillWidth + 6f
                }

                // Draw clean description text
                val maxDescWidth = 400f - descX
                var desc = cleanDesc
                textPaint.color = android.graphics.Color.BLACK
                val descWidth = textPaint.measureText(desc)
                if (descWidth > maxDescWidth) {
                    while (desc.isNotEmpty() && textPaint.measureText("$desc...") > maxDescWidth) {
                        desc = desc.dropLast(1)
                    }
                    desc = desc.trim() + "..."
                }
                canvas.drawText(desc, descX, yPos + 14f, textPaint)

                // Type Capsule Pill Badge
                val typeLabel = if (tx.isCredit) "RECEIVABLE" else "PAYABLE"
                val typeBg = if (tx.isCredit) "#E8F8F0" else "#FEE2E2"
                val typeFg = if (tx.isCredit) "#047857" else "#B91C1C"

                val typePaint = Paint().apply {
                    isAntiAlias = true
                    color = typeBg.toColorInt()
                }
                val typeTextPaint = Paint().apply {
                    isAntiAlias = true
                    color = typeFg.toColorInt()
                    textSize = 6.5f
                    typeface = titleTypeface
                }

                val typeTextWidth = typeTextPaint.measureText(typeLabel)
                val typePillWidth = typeTextWidth + 8f
                val typePillHeight = 11f
                val typePillTop = yPos + 4f
                val typePillBottom = typePillTop + typePillHeight
                canvas.drawRoundRect(
                    410f,
                    typePillTop,
                    410f + typePillWidth,
                    typePillBottom,
                    3f,
                    3f,
                    typePaint
                )
                canvas.drawText(typeLabel, 414f, typePillTop + 8f, typeTextPaint)

                // Amount
                textPaint.typeface = titleTypeface
                val amtColor = if (tx.isCredit) "#10B981" else "#EF4444"
                textPaint.color = amtColor.toColorInt()
                val amtLabel = "${if (tx.isCredit) "+" else "-"}₹${"%,.0f".format(tx.amount)}"
                canvas.drawText(amtLabel, 490f, yPos + 14f, textPaint)
                textPaint.typeface = regularTypeface

                // Structural grid separator
                paint.color = "#F4F4F5".toColorInt()
                canvas.drawLine(40f, yPos + 22f, 555f, yPos + 22f, paint)

                yPos += 22f
            }

            // --- 4. PAGE FOOTERS ---
            if (pageIndex == totalPages - 1) {
                yPos += 20f

                // Muted gray line for footer separator
                paint.color = "#E4E4E7".toColorInt()
                canvas.drawLine(40f, yPos, 555f, yPos, paint)

                yPos += 14f
                textPaint.typeface = regularTypeface
                textPaint.textSize = 8f
                textPaint.color = "#808080".toColorInt()
                canvas.drawText(
                    "KhataPe ledger accounts are maintained securely on-device.",
                    40f,
                    yPos,
                    textPaint
                )
                yPos += 10f
                canvas.drawText(
                    "Generated on ${
                        SimpleDateFormat(
                            "dd MMM yyyy, HH:mm",
                            Locale.getDefault()
                        ).format(Date())
                    }", 40f, yPos, textPaint
                )
            }

            pdfDocument.finishPage(page)
        }

        val file = File(context.cacheDir, fileName)
        file.outputStream().use {
            pdfDocument.writeTo(it)
        }
        pdfDocument.close()
        return file
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

@Composable
private fun AnalyticsContent(
    uiState: AnalyticsUiState,
    visibleState: MutableTransitionState<Boolean>,
    navController: NavController,
    onTimeframeChange: (Int) -> Unit,
    onExportClick: () -> Unit,
    innerPadding: PaddingValues,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isSearchActive: Boolean,
    onToggleSearch: (Boolean) -> Unit
) {
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT
    val timeframeLabels = listOf("Week", "Month", "6 Months", "Year")
    val selectedLabel = timeframeLabels[uiState.selectedTimeframe]

    // Hoisted Donut Selection States so pie chart and bottom list stay fully synchronized
    var isShowingDebts by remember { mutableStateOf(true) }
    var isShowingCategories by remember { mutableStateOf(true) }

    val rawListData = if (isShowingCategories) {
        if (isShowingDebts) uiState.payableCategories else uiState.receivableCategories
    } else {
        if (isShowingDebts) uiState.payableDistribution else uiState.receivableDistribution
    }

    val filteredListData = remember(rawListData, searchQuery) {
        if (searchQuery.isBlank()) rawListData
        else rawListData.filter { it.partName.contains(searchQuery, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = innerPadding.calculateBottomPadding() + 40.dp
        )
    ) {
        // --- 1. PREMIUM IMMERSIVE DARK HEADER ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                khataColors.headerSurface,
                                khataColors.headerSurface.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(top = 24.dp, bottom = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = isSearchActive,
                            transitionSpec = {
                                fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                            },
                            label = "HeaderSearchAnim"
                        ) { active ->
                            if (active) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    IconButton(
                                        onClick = { onToggleSearch(false) },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Close Search",
                                            tint = khataColors.onHeaderSurface
                                        )
                                    }
                                    DynamicSearchBar(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        placeholder = if (isShowingCategories) "Search categories..." else "Search friends...",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(44.dp),
                                        shape = CircleShape,
                                        color = khataColors.onHeaderSurface.copy(alpha = 0.12f),
                                        onClick = { navController.popBackStack() }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.ChevronLeft,
                                                contentDescription = "Back",
                                                tint = khataColors.onHeaderSurface,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.size(44.dp),
                                        shape = CircleShape,
                                        color = khataColors.onHeaderSurface.copy(alpha = 0.12f),
                                        onClick = { onToggleSearch(true) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.Search,
                                                contentDescription = "Search",
                                                tint = khataColors.onHeaderSurface,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    AnimatedVisibility(
                        visibleState = visibleState,
                        enter = fadeIn(tween(800)) + slideInVertically { -20 }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Analytics",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Black,
                                    color = khataColors.onHeaderSurface,
                                    letterSpacing = (-1).sp
                                )
                                Text(
                                    text = "Smart flow insights",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Export",
                                style = MaterialTheme.typography.labelLarge,
                                color = khataColors.onHeaderSurface,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onExportClick() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- 2. THE BRIDGE OVERLAP (INSIGHTS & DATA) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.TopCenter
            ) {
                // Background extension of the dark header for overlap
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(khataColors.headerSurface)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp)
                    ) {
                        // Smart Insights Carousel
                        AnimatedVisibility(
                            visibleState = visibleState,
                            enter = fadeIn(tween(1000, 200)) + slideInVertically { 20 }
                        ) {
                            if (uiState.insights.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(uiState.insights) { insight ->
                                        InsightCard(text = insight)
                                    }
                                }
                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }

                        if (isCompact) {
                            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                TimeframeSegmentedControl(
                                    selectedIndex = uiState.selectedTimeframe,
                                    options = timeframeLabels,
                                    onUpdate = onTimeframeChange
                                )
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            // Net Position - Editorial Display
                            AnimatedVisibility(
                                visibleState = visibleState,
                                enter = fadeIn(tween(1000, 400)) + slideInVertically { 20 }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                                    Text(
                                        text = "Net Position - Past $selectedLabel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    AnimatedContent(
                                        targetState = uiState.overview.netBalance,
                                        transitionSpec = {
                                            slideInVertically { height -> height } + fadeIn() togetherWith
                                                    slideOutVertically { height -> -height } + fadeOut()
                                        },
                                        label = "NetBalanceAnim"
                                    ) { balance ->
                                        Text(
                                            text = "₹${"%,.0f".format(abs(balance))}",
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontSize = 60.sp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = (-2.5).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (uiState.overview.totalReceivable > 0) {
                                        val savingsRate =
                                            ((uiState.overview.totalReceivable - uiState.overview.totalPayable) / uiState.overview.totalReceivable * 100).coerceIn(
                                                0.0,
                                                100.0
                                            )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.TrendingUp,
                                                contentDescription = null,
                                                tint = khataColors.income,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${savingsRate.toInt()}% cash retention rate",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = khataColors.income,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            // --- BAR CHART ---
                            AnimatedVisibility(
                                visibleState = visibleState,
                                enter = fadeIn(tween(1000, 600)) + slideInVertically { 20 }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(260.dp)
                                        .padding(horizontal = 16.dp)
                                ) {
                                    val realData = uiState.cashFlowData
                                    val dynamicLabels =
                                        remember(uiState.selectedTimeframe, uiState.cashFlowLabels) {
                                            uiState.cashFlowLabels.ifEmpty {
                                                when (uiState.selectedTimeframe) {
                                                    0 -> listOf(
                                                        "Sun",
                                                        "Mon",
                                                        "Tue",
                                                        "Wed",
                                                        "Thu",
                                                        "Fri",
                                                        "Sat"
                                                    )

                                                    1 -> listOf("W1", "W2", "W3", "W4")
                                                    2 -> {
                                                        val currentMonth = LocalDate.now()
                                                        (5 downTo 0).map {
                                                            currentMonth.minusMonths(it.toLong()).month.getDisplayName(
                                                                TextStyle.SHORT,
                                                                Locale.getDefault()
                                                            )
                                                        }
                                                    }

                                                    else -> listOf(
                                                        "Jan",
                                                        "Mar",
                                                        "May",
                                                        "Jul",
                                                        "Sep",
                                                        "Nov"
                                                    )
                                                }
                                            }
                                        }

                                    val chartData =
                                        if (realData.isNotEmpty() && realData.first().data.isNotEmpty()) {
                                            realData
                                        } else {
                                            val listSize = dynamicLabels.size
                                            listOf(
                                                BarParameters(
                                                    dataName = "To Get",
                                                    data = List(listSize) { 0.0 },
                                                    barColor = khataColors.income
                                                ),
                                                BarParameters(
                                                    dataName = "To Give",
                                                    data = List(listSize) { 0.0 },
                                                    barColor = khataColors.expense
                                                )
                                            )
                                        }

                                    BarChart(
                                        chartParameters = chartData,
                                        xAxisData = dynamicLabels,
                                        isShowGrid = true,
                                        gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                        showYAxis = false,
                                        barWidth = if (uiState.selectedTimeframe > 1) 12.dp else 24.dp,
                                        spaceBetweenBars = 6.dp,
                                        spaceBetweenGroups = if (uiState.selectedTimeframe > 1) 24.dp else 40.dp,
                                        barCornerRadius = 4.dp,
                                        legendPosition = LegendPosition.BOTTOM,
                                        xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            fontWeight = FontWeight.Black
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                AnalyticsCard(
                                    totalReceivable = uiState.overview.totalReceivable.toInt(),
                                    totalPayable = uiState.overview.totalPayable.toInt(),
                                    timeframeLabel = selectedLabel
                                )
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            BudgetProgressCard(
                                totalExpense = uiState.overview.totalPayable,
                                budgetLimit = uiState.budgetLimit
                            )

                            Spacer(modifier = Modifier.height(40.dp))

                            Text(
                                text = "Distribution Breakdown",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Spacer(modifier = Modifier.height(40.dp))

                            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                DistributionDonutCard(
                                    uiState = uiState,
                                    isShowingDebts = isShowingDebts,
                                    isShowingCategories = isShowingCategories,
                                    onShowingDebtsChange = { isShowingDebts = it },
                                    onShowingCategoriesChange = { isShowingCategories = it }
                                )
                            }
                        } else {
                            // Side-by-side Layout for Medium / Expanded Screen
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(32.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Net Position
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Net Position - Past $selectedLabel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    AnimatedContent(
                                        targetState = uiState.overview.netBalance,
                                        transitionSpec = {
                                            slideInVertically { height -> height } + fadeIn() togetherWith
                                                    slideOutVertically { height -> -height } + fadeOut()
                                        },
                                        label = "NetBalanceAnim"
                                    ) { balance ->
                                        Text(
                                            text = "₹${"%,.0f".format(abs(balance))}",
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontSize = 52.sp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = (-2.5).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (uiState.overview.totalReceivable > 0) {
                                        val savingsRate =
                                            ((uiState.overview.totalReceivable - uiState.overview.totalPayable) / uiState.overview.totalReceivable * 100).coerceIn(
                                                0.0,
                                                100.0
                                            )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.TrendingUp,
                                                contentDescription = null,
                                                tint = khataColors.income,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${savingsRate.toInt()}% cash retention rate",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = khataColors.income,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }

                                // Segmented Control
                                Box(modifier = Modifier.weight(1f)) {
                                    TimeframeSegmentedControl(
                                        selectedIndex = uiState.selectedTimeframe,
                                        options = timeframeLabels,
                                        onUpdate = onTimeframeChange
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            // Charts Row: Bar Chart & Donut Allocation
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                // Bar Chart Column
                                Box(
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(300.dp)
                                ) {
                                    val realData = uiState.cashFlowData
                                    val dynamicLabels =
                                        remember(uiState.selectedTimeframe, uiState.cashFlowLabels) {
                                            uiState.cashFlowLabels.ifEmpty {
                                                when (uiState.selectedTimeframe) {
                                                    0 -> listOf(
                                                        "Sun",
                                                        "Mon",
                                                        "Tue",
                                                        "Wed",
                                                        "Thu",
                                                        "Fri",
                                                        "Sat"
                                                    )

                                                    1 -> listOf("W1", "W2", "W3", "W4")
                                                    2 -> {
                                                        val currentMonth = LocalDate.now()
                                                        (5 downTo 0).map {
                                                            currentMonth.minusMonths(it.toLong()).month.getDisplayName(
                                                                TextStyle.SHORT,
                                                                Locale.getDefault()
                                                            )
                                                        }
                                                    }

                                                    else -> listOf(
                                                        "Jan",
                                                        "Mar",
                                                        "May",
                                                        "Jul",
                                                        "Sep",
                                                        "Nov"
                                                    )
                                                }
                                            }
                                        }

                                    val chartData =
                                        if (realData.isNotEmpty() && realData.first().data.isNotEmpty()) {
                                            realData
                                        } else {
                                            val listSize = dynamicLabels.size
                                            listOf(
                                                BarParameters(
                                                    dataName = "To Get",
                                                    data = List(listSize) { 0.0 },
                                                    barColor = khataColors.income
                                                ),
                                                BarParameters(
                                                    dataName = "To Give",
                                                    data = List(listSize) { 0.0 },
                                                    barColor = khataColors.expense
                                                )
                                            )
                                        }

                                    Column {
                                        Text(
                                            text = "Cash Flow Analytics",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )
                                        BarChart(
                                            chartParameters = chartData,
                                            xAxisData = dynamicLabels,
                                            isShowGrid = true,
                                            gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                            showYAxis = false,
                                            barWidth = if (uiState.selectedTimeframe > 1) 10.dp else 20.dp,
                                            spaceBetweenBars = 4.dp,
                                            spaceBetweenGroups = if (uiState.selectedTimeframe > 1) 16.dp else 32.dp,
                                            barCornerRadius = 4.dp,
                                            legendPosition = LegendPosition.BOTTOM,
                                            xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                                fontWeight = FontWeight.Black
                                            )
                                        )
                                    }
                                }

                                // Allocation Donut Card Column
                                Box(modifier = Modifier.weight(1f)) {
                                    Column {
                                        Text(
                                            text = "Distribution Breakdown",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )
                                        DistributionDonutCard(
                                            uiState = uiState,
                                            isShowingDebts = isShowingDebts,
                                            isShowingCategories = isShowingCategories,
                                            onShowingDebtsChange = { isShowingDebts = it },
                                            onShowingCategoriesChange = { isShowingCategories = it }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            // Cards Row: Analytics & Budget Cards
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    AnalyticsCard(
                                        totalReceivable = uiState.overview.totalReceivable.toInt(),
                                        totalPayable = uiState.overview.totalPayable.toInt(),
                                        timeframeLabel = selectedLabel
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    BudgetProgressCard(
                                        totalExpense = uiState.overview.totalPayable,
                                        budgetLimit = uiState.budgetLimit
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isSearchActive) "Search Results" else (if (isShowingCategories) "Category Allocation" else "Ledger Balance Allocation"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = (-0.5).sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isSearchActive) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "See All",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { /* See All */ }
                                        .padding(8.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        if (filteredListData.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = if (isSearchActive) "No results match your search." else "No allocations recorded for this range.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .padding(horizontal = 24.dp, vertical = 32.dp)
                    )
                }
            }
        } else {
            if (isCompact) {
                items(filteredListData, key = { it.partName }) { data ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 840.dp)
                        ) {
                            if (isShowingCategories) {
                                SpentByCategoryItem(
                                    categoryName = data.partName,
                                    amount = data.data,
                                    modifier = Modifier.animateItem()
                                )
                            } else {
                                SpentByFriendItem(
                                    friendName = data.partName,
                                    amount = data.data,
                                    isCredit = !isShowingDebts,
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            } else {
                val chunks = filteredListData.chunked(2)
                items(chunks, key = { chunk -> chunk.map { it.partName }.joinToString("-") }) { chunk ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 840.dp)
                                .padding(horizontal = 24.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            for (data in chunk) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (isShowingCategories) {
                                        SpentByCategoryItem(
                                            categoryName = data.partName,
                                            amount = data.data,
                                            modifier = Modifier.animateItem()
                                        )
                                    } else {
                                        SpentByFriendItem(
                                            friendName = data.partName,
                                            amount = data.data,
                                            isCredit = !isShowingDebts,
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            }
                            if (chunk.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.width(280.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val iconSize = AvatarSize.M
            Box(
                modifier = Modifier
                    .size(iconSize.dimension)
                    .clip(RoundedCornerShape(iconSize.cornerRadius))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TimeframeSegmentedControl(selectedIndex: Int, options: List<String>, onUpdate: (Int) -> Unit) {
    val alignmentBias by animateFloatAsState(
        targetValue = -1f + (2f / (options.size - 1).coerceAtLeast(1)) * selectedIndex,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "timeframe_alignment"
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            // Sliding background pill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(1f / options.size)
                    .align(BiasAlignment(alignmentBias, 0f))
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.onSurface)
            )

            // Content text buttons
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEachIndexed { index, title ->
                    val isSelected = selectedIndex == index
                    val textColor by animateColorAsState(
                        if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "text_color"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onUpdate(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = textColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressCard(totalExpense: Double, budgetLimit: Double) {
    val khataColors = LocalKhataColors.current
    val progress = (totalExpense / budgetLimit).toFloat().coerceIn(0f, 1f)
    val isOverBudget = totalExpense > budgetLimit
    val progressColor = if (isOverBudget) khataColors.expense else khataColors.income

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Budget Utilization",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = progressColor
                )
            }
            Spacer(Modifier.height(20.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "₹${"%,.0f".format(totalExpense)} of ₹${"%,.0f".format(budgetLimit)} used",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DistributionDonutCard(
    uiState: AnalyticsUiState,
    isShowingDebts: Boolean,
    isShowingCategories: Boolean,
    onShowingDebtsChange: (Boolean) -> Unit,
    onShowingCategoriesChange: (Boolean) -> Unit
) {
    val rawData = if (isShowingCategories) {
        if (isShowingDebts) uiState.payableCategories else uiState.receivableCategories
    } else {
        if (isShowingDebts) uiState.payableDistribution else uiState.receivableDistribution
    }

    val chartData = rawData.ifEmpty {
        listOf(
            PieChartData(
                partName = "No Data",
                data = 1.0,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Categories vs Contacts Selection Toggle
                SegmentedControlSmall(
                    options = listOf("TAGS", "CONTACTS"),
                    selectedIndex = if (isShowingCategories) 0 else 1,
                    onOptionSelected = { index -> onShowingCategoriesChange(index == 0) }
                )

                // Debts vs Receivables Selection Toggle
                SegmentedControlSmall(
                    options = listOf("DEBITS", "CREDITS"),
                    selectedIndex = if (isShowingDebts) 0 else 1,
                    onOptionSelected = { index -> onShowingDebtsChange(index == 0) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = chartData to (rawData.isNotEmpty() && chartData.sumOf { it.data } > 0.0),
                    label = "PieChartCrossfade"
                ) { (currentChartData, hasData) ->
                    if (hasData) {
                        PieChart(
                            modifier = Modifier.fillMaxSize(),
                            pieChartData = currentChartData,
                            legendPosition = LegendPosition.BOTTOM,
                            descriptionStyle = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No allocation records in this range",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedControlSmall(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit
) {
    val alignmentBias by animateFloatAsState(
        targetValue = if (selectedIndex == 0) -1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pill_alignment"
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .height(32.dp)
            .width(170.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        ) {
            // Sliding background pill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.5f)
                    .align(BiasAlignment(alignmentBias, 0f))
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.onSurface)
            )

            // Content text buttons on top
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEachIndexed { index, text ->
                    val isSelected = selectedIndex == index
                    val textColor by animateColorAsState(
                        if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "text_color"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOptionSelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.Black,
                            color = textColor,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpentByCategoryItem(
    categoryName: String,
    amount: Double,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (categoryName) {
        "Food" -> Icons.Rounded.Fastfood
        "Commute" -> Icons.Rounded.DirectionsCar
        "Shopping" -> Icons.Rounded.ShoppingCart
        "Medical" -> Icons.Rounded.MedicalServices
        "Entertainment" -> Icons.Rounded.LocalPlay
        else -> Icons.AutoMirrored.Rounded.ReceiptLong
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon - Styled to match AvatarIcon
            val iconSize = AvatarSize.M
            Box(
                modifier = Modifier
                    .size(iconSize.dimension)
                    .clip(RoundedCornerShape(iconSize.cornerRadius))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = "₹${"%,.0f".format(amount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SpentByFriendItem(
    friendName: String,
    amount: Double,
    isCredit: Boolean,
    modifier: Modifier = Modifier
) {
    val khataColors = LocalKhataColors.current
    val accentColor = if (isCredit) khataColors.income else khataColors.expense

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIcon(
                name = friendName,
                size = AvatarSize.M,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friendName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = "${if (isCredit) "+" else "-"}₹${"%,.0f".format(amount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = accentColor
            )
        }
    }
}