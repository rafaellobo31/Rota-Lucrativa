package com.example.ui.dashboard

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.MileageLogEntity
import com.example.data.model.RideEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- Custom Theme Colors for Drivers (Professional Polish Mode) ---
val CarbonDark = Color(0xFFF7F9FC) // Soft grey background
val CardBackground = Color(0xFFFFFFFF) // Crisp clean white cards
val AccentTeal = Color(0xFF1A73E8) // Google DriveLog Active Blue
val HighContrastGreen = Color(0xFF188038) // Google Safe Green
val HighContrastRed = Color(0xFFD93025) // Google Alert Red
val WarningYellow = Color(0xFFE37400) // Soft alert amber/orange
val AmberGlow = Color(0xFFF2994A) // Muted orange highlight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val earnings by viewModel.earnings.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val mileageLogs by viewModel.mileageLogs.collectAsStateWithLifecycle()
    val rides by viewModel.rides.collectAsStateWithLifecycle()

    val fuelPrice by viewModel.fuelPrice.collectAsStateWithLifecycle()
    val avgConsumption by viewModel.avgConsumption.collectAsStateWithLifecycle()
    val maintPerKm by viewModel.maintPerKm.collectAsStateWithLifecycle()
    val deprPerKm by viewModel.deprPerKm.collectAsStateWithLifecycle()

    val activeWorkday by viewModel.activeWorkday.collectAsStateWithLifecycle()
    val incomingRide by viewModel.incomingRide.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val lastAnalysisResult by viewModel.lastAnalysisResult.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }
    var showAddEarningSheet by remember { mutableStateOf(false) }
    var showAddExpenseSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(AccentTeal.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = "Car",
                                tint = AccentTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Roda Lucrativa Pro",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 20.sp,
                            color = Color(0xFF1A1C1E)
                        )
                    }
                },
                actions = {
                    if (activeWorkday != null) {
                        Badge(
                            containerColor = HighContrastGreen,
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .animateContentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Active Shift",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("WORKDAY ATIVO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CarbonDark,
                    titleContentColor = Color(0xFF1A1C1E)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = Color.Gray,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Painel", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001D35),
                        selectedTextColor = Color(0xFF001D35),
                        indicatorColor = Color(0xFFD3E4FF),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("Registros", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001D35),
                        selectedTextColor = Color(0xFF001D35),
                        indicatorColor = Color(0xFFD3E4FF),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Export") },
                    label = { Text("Exportar", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001D35),
                        selectedTextColor = Color(0xFF001D35),
                        indicatorColor = Color(0xFFD3E4FF),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Ajustes", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001D35),
                        selectedTextColor = Color(0xFF001D35),
                        indicatorColor = Color(0xFFD3E4FF),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        },
        containerColor = CarbonDark,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> DashboardTabScreen(
                    earnings = earnings,
                    expenses = expenses,
                    activeWorkday = activeWorkday,
                    rides = rides,
                    viewModel = viewModel,
                    onAddEarningClick = { showAddEarningSheet = true },
                    onAddExpenseClick = { showAddExpenseSheet = true }
                )
                1 -> HistoryTabScreen(
                    earnings = earnings,
                    expenses = expenses,
                    mileageLogs = mileageLogs,
                    viewModel = viewModel
                )
                2 -> ExportTabScreen(
                    earnings = earnings,
                    expenses = expenses,
                    viewModel = viewModel
                )
                3 -> SettingsTabScreen(
                    fuelPrice = fuelPrice,
                    avgConsumption = avgConsumption,
                    maintPerKm = maintPerKm,
                    deprPerKm = deprPerKm,
                    viewModel = viewModel
                )
            }

            // Real-Time Incoming Ride Overlay simulation
            incomingRide?.let { ride ->
                IncomingRideOverlay(
                    ride = ride,
                    isAnalyzing = isAnalyzing,
                    analysisResult = lastAnalysisResult,
                    onAccept = { viewModel.acceptIncomingRide() },
                    onDecline = { viewModel.declineIncomingRide() }
                )
            }

            // Sheets
            if (showAddEarningSheet) {
                AddEarningSheet(
                    onDismiss = { showAddEarningSheet = false },
                    onAdd = { source, amount, distance, duration, desc ->
                        viewModel.addEarning(source, amount, distance, duration, desc)
                        showAddEarningSheet = false
                    }
                )
            }

            if (showAddExpenseSheet) {
                AddExpenseSheet(
                    onDismiss = { showAddExpenseSheet = false },
                    onAdd = { type, amount, odometer, desc ->
                        viewModel.addExpense(type, amount, odometer, desc)
                        showAddExpenseSheet = false
                    }
                )
            }
        }
    }
}

// --- TAB 0: PRINCIPAL DASHBOARD ---
@Composable
fun DashboardTabScreen(
    earnings: List<EarningEntity>,
    expenses: List<ExpenseEntity>,
    activeWorkday: MileageLogEntity?,
    rides: List<RideEntity>,
    viewModel: DashboardViewModel,
    onAddEarningClick: () -> Unit,
    onAddExpenseClick: () -> Unit
) {
    val totalEarnings = earnings.sumOf { it.amount }
    val totalExpenses = expenses.sumOf { it.amount }
    val netProfit = totalEarnings - totalExpenses
    val profitPercentage = if (totalEarnings > 0) (netProfit / totalEarnings) * 100 else 0.0

    var startKmInput by remember { mutableStateOf("") }
    var endKmInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. CAR PANEL METALLIC RADIAL STATUS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentTeal.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "LUCRO LÍQUIDO MENSAL",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "R$ ${String.format(Locale.US, "%,.2f", netProfit)}",
                        color = if (netProfit >= 0) HighContrastGreen else HighContrastRed,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("GANHOS", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                "R$ ${String.format(Locale.US, "%,.2f", totalEarnings)}",
                                color = Color(0xFF1A1C1E),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }
                        Divider(
                            modifier = Modifier
                                .height(32.dp)
                                .width(1.dp),
                            color = Color(0xFFE1E2E9)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("DESPESAS", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                "R$ ${String.format(Locale.US, "%,.2f", totalExpenses)}",
                                color = Color(0xFF1A1C1E),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }
                        Divider(
                            modifier = Modifier
                                .height(32.dp)
                                .width(1.dp),
                            color = Color(0xFFE1E2E9)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MARGEM", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                "${String.format(Locale.US, "%.1f", profitPercentage)}%",
                                color = AccentTeal,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // 2. WORKDAY ODOMETER TRACKER CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Odometer",
                            tint = AccentTeal
                        )
                        Text(
                            text = "Controle de Quilometragem Diária",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeWorkday == null) {
                        // Workday is closed, prompt starting Km
                        Text(
                            text = "Inicie o seu dia de trabalho para rastrear a quilometragem total percorrida e custos por km rodado.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = startKmInput,
                                onValueChange = { startKmInput = it },
                                label = { Text("KM Inicial (ex: 24530)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("start_km_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentTeal,
                                    unfocusedBorderColor = Color(0xFFE1E2E9),
                                    focusedLabelColor = AccentTeal,
                                    unfocusedLabelColor = Color(0xFF74777F),
                                    focusedTextColor = Color(0xFF1A1C1E),
                                    unfocusedTextColor = Color(0xFF1A1C1E)
                                )
                            )
                            Button(
                                onClick = {
                                    val km = startKmInput.toDoubleOrNull()
                                    if (km != null) {
                                        viewModel.startWorkday(km)
                                        startKmInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color.White),
                                modifier = Modifier
                                    .height(56.dp)
                                    .testTag("start_day_button")
                            ) {
                                Text("INICIAR DIA", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Workday is active
                        Text(
                            text = "Dia de trabalho ativo! Iniciado com ${activeWorkday.startKm} km.",
                            color = HighContrastGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = endKmInput,
                                onValueChange = { endKmInput = it },
                                label = { Text("KM Final") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("end_km_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentTeal,
                                    unfocusedBorderColor = Color(0xFFE1E2E9),
                                    focusedLabelColor = AccentTeal,
                                    unfocusedLabelColor = Color(0xFF74777F),
                                    focusedTextColor = Color(0xFF1A1C1E),
                                    unfocusedTextColor = Color(0xFF1A1C1E)
                                )
                            )
                            Button(
                                onClick = {
                                    val endKm = endKmInput.toDoubleOrNull()
                                    if (endKm != null && endKm > activeWorkday.startKm) {
                                        viewModel.endWorkday(endKm)
                                        endKmInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HighContrastRed, contentColor = Color.White),
                                modifier = Modifier
                                    .height(56.dp)
                                    .testTag("end_day_button")
                            ) {
                                Text("FINALIZAR DIA", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. QUICK REGISTER ACCELERATORS ROW
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onAddEarningClick,
                    colors = ButtonDefaults.buttonColors(containerColor = HighContrastGreen.copy(alpha = 0.2f), contentColor = HighContrastGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(1.dp, HighContrastGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .testTag("shortcut_add_earning"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reg. Ganho", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onAddExpenseClick,
                    colors = ButtonDefaults.buttonColors(containerColor = HighContrastRed.copy(alpha = 0.2f), contentColor = HighContrastRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(1.dp, HighContrastRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .testTag("shortcut_add_expense"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.TrendingDown, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reg. Despesa", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 4. CORRIDAS ANALISADAS RECENTEMENTE INDEXER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "De olho nas Corridas Interceptadas",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF44474E)
                )
                if (rides.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearAllRides() },
                        colors = ButtonDefaults.textButtonColors(contentColor = HighContrastRed)
                    ) {
                        Text("Limpar", fontSize = 12.sp)
                    }
                }
            }
        }

        if (rides.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .background(CardBackground, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Incoming",
                            tint = Color.DarkGray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Nenhuma corrida interceptada ainda.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Acesse a aba 'Ajustes' no rodapé e clique em 'Simular Nova Corrida' para testar a captura automática!",
                            color = Color.DarkGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        } else {
            items(rides.take(5)) { ride ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (ride.isProfitable) HighContrastGreen.copy(alpha = 0.2f) else HighContrastRed.copy(alpha = 0.2f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(
                                            if (ride.isProfitable) HighContrastGreen.copy(alpha = 0.2f) else HighContrastRed.copy(alpha = 0.2f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (ride.isProfitable) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (ride.isProfitable) HighContrastGreen else HighContrastRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (ride.isProfitable) "Lucrativa" else "Prejudicial / Baixo Retorno",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (ride.isProfitable) HighContrastGreen else HighContrastRed
                                )
                            }
                            Text(
                                text = "R$ ${String.format(Locale.US, "%.2f", ride.valueBrl)}",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF1A1C1E),
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Origem: ${ride.startLocationName} (${ride.distanceKm} km)",
                            color = Color(0xFF44474E),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ride.explanation,
                            color = Color.Gray,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 1: REGISTROS E HISTÓRICO ---
@Composable
fun HistoryTabScreen(
    earnings: List<EarningEntity>,
    expenses: List<ExpenseEntity>,
    mileageLogs: List<MileageLogEntity>,
    viewModel: DashboardViewModel
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val simpleDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var selectedCategoryTab by remember { mutableStateOf(0) } // 0: Ganhos, 1: Despesas, 2: KM Dia

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tab Switches
        TabRow(
            selectedTabIndex = selectedCategoryTab,
            containerColor = CarbonDark,
            contentColor = AccentTeal,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedCategoryTab]),
                    color = AccentTeal
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(selected = selectedCategoryTab == 0, onClick = { selectedCategoryTab = 0 }) {
                Text("Ganhos", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedCategoryTab == 1, onClick = { selectedCategoryTab = 1 }) {
                Text("Despesas", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedCategoryTab == 2, onClick = { selectedCategoryTab = 2 }) {
                Text("KM Logs", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedCategoryTab) {
                0 -> {
                    if (earnings.isEmpty()) {
                        EmptyStateView("Nenhum ganho registrado.", "Toque nos atalhos rápidos ou simule corridas para salvar!")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(earnings) { earning ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(HighContrastGreen, CircleShape)
                                                )
                                                Text(earning.source, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E), fontSize = 14.sp)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(earning.description ?: "Corrida realizada", color = Color(0xFF74777F), fontSize = 12.sp)
                                            Text(dateFormat.format(Date(earning.date)), color = Color(0xFF74777F), fontSize = 11.sp)
                                            earning.distanceKm?.let {
                                                Text("Distância: $it km", color = AccentTeal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                "R$ ${String.format(Locale.US, "%.2f", earning.amount)}",
                                                fontWeight = FontWeight.Bold,
                                                color = HighContrastGreen,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 15.sp
                                            )
                                            IconButton(
                                                onClick = { viewModel.deleteEarning(earning.id) },
                                                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.DarkGray)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (expenses.isEmpty()) {
                        EmptyStateView("Nenhuma despesa registrada.", "Insira gastos com combustível, oficina, alimentação ou taxas do carro.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(expenses) { expense ->
                                val categoryText = when (expense.type) {
                                    "FUEL" -> "Combustível"
                                    "MAINTENANCE" -> "Manutenção"
                                    "FOOD" -> "Refeição"
                                    "VEHICLE_FEE" -> "Taxas/IPVA"
                                    else -> "Outros"
                                }
                                val categoryIcon = when (expense.type) {
                                    "FUEL" -> Icons.Default.EvStation
                                    "MAINTENANCE" -> Icons.Default.Build
                                    "FOOD" -> Icons.Default.Restaurant
                                    else -> Icons.Default.Money
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(categoryIcon, contentDescription = null, tint = AmberGlow, modifier = Modifier.size(16.dp))
                                                Text(categoryText, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E), fontSize = 14.sp)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(expense.description, color = Color(0xFF74777F), fontSize = 12.sp)
                                            Text(dateFormat.format(Date(expense.date)), color = Color(0xFF74777F), fontSize = 11.sp)
                                            expense.odometerKm?.let {
                                                Text("KM no Gasto: $it km", color = Color(0xFF74777F), fontSize = 11.sp)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                "-R$ ${String.format(Locale.US, "%.2f", expense.amount)}",
                                                fontWeight = FontWeight.Bold,
                                                color = HighContrastRed,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 15.sp
                                            )
                                            IconButton(
                                                onClick = { viewModel.deleteExpense(expense.id) },
                                                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.DarkGray)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (mileageLogs.isEmpty()) {
                        EmptyStateView("Sem odômetros diários.", "Inicie e finalize sua jornada na primeira aba para logar odômetros.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(mileageLogs) { log ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Registro de Quilometragem", fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E), fontSize = 14.sp)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "KM Inicial: ${log.startKm} | KM Final: ${log.endKm ?: "Em aberto..."}",
                                                color = Color(0xFF44474E),
                                                fontSize = 12.sp
                                            )
                                            log.endKm?.let { end ->
                                                val diff = end - log.startKm
                                                Text(
                                                    "Distância Percorrida: $diff km",
                                                    color = AccentTeal,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            Text(simpleDate.format(Date(log.date)), color = Color(0xFF74777F), fontSize = 11.sp)
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteMileageLog(log) },
                                            colors = IconButtonDefaults.iconButtonColors(contentColor = Color.DarkGray)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 2: EXPORTAR E RELATÓRIOS ---
@Composable
fun ExportTabScreen(
    earnings: List<EarningEntity>,
    expenses: List<ExpenseEntity>,
    viewModel: DashboardViewModel
) {
    val totalEarnings = earnings.sumOf { it.amount }
    val totalExpenses = expenses.sumOf { it.amount }
    val netProfit = totalEarnings - totalExpenses
    val margin = if (totalEarnings > 0) (netProfit / totalEarnings) * 100 else 0.0

    val fuelAmt = expenses.filter { it.type == "FUEL" }.sumOf { it.amount }
    val maintAmt = expenses.filter { it.type == "MAINTENANCE" }.sumOf { it.amount }
    val otherAmt = expenses.filter { it.type != "FUEL" && it.type != "MAINTENANCE" }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Exportação de Relatórios de Lucratividade",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF1A1C1E)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                "Organize seus impostos, apresente comprovantes de custos ou acompanhe seu faturamento oficial.",
                fontSize = 12.sp,
                color = Color(0xFF74777F),
                lineHeight = 16.sp
            )
        }

        // Mini Chart / Breakdown Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("DIAGNÓSTICO FINANCEIRO MENSAL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AccentTeal)
                    Spacer(modifier = Modifier.height(12.dp))

                    MetricsBar("Combustível", fuelAmt, totalExpenses, AmberGlow)
                    Spacer(modifier = Modifier.height(10.dp))
                    MetricsBar("Manutenção", maintAmt, totalExpenses, AccentTeal)
                    Spacer(modifier = Modifier.height(10.dp))
                    MetricsBar("Outras Despesas", otherAmt, totalExpenses, Color.LightGray)

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Margem de Lucro Bruta", color = Color.Gray, fontSize = 12.sp)
                        Text(
                            "${String.format(Locale.US, "%.1f", margin)}%",
                            color = if (margin >= 40) HighContrastGreen else if (margin >= 15) WarningYellow else HighContrastRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Export Buttons
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escolha o Formato de Exportação", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF44474E))
                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = { viewModel.exportCSV() },
                        colors = ButtonDefaults.buttonColors(containerColor = HighContrastGreen, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("export_csv_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.GridOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("EXPORTAR PLANILHA (CSV)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Ideal para carregar no Excel ou Google Sheets", fontSize = 10.sp, color = Color.DarkGray)
                        }
                    }

                    Button(
                        onClick = { viewModel.exportDetailedReport("Maio 2026") },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("export_pdf_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("COMPARTILHAR TEXTO / HOLERITE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Relatório completo formatado para WhatsApp ou Email", fontSize = 10.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricsBar(label: String, amount: Double, total: Double, color: Color) {
    val fraction = if (total > 0) (amount / total).toFloat() else 0f
    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(label, color = Color(0xFF44474E), fontSize = 12.sp)
            Text(
                "R$ ${String.format(Locale.US, "%.2f", amount)} (${String.format(Locale.US, "%.0f", fraction * 100)}%)",
                color = Color(0xFF1A1C1E),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            trackColor = Color.DarkGray.copy(alpha = 0.5f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}

// --- TAB 3: CONFIGURAÇÕES E SIMULADOR ---
@Composable
fun SettingsTabScreen(
    fuelPrice: Double,
    avgConsumption: Double,
    maintPerKm: Double,
    deprPerKm: Double,
    viewModel: DashboardViewModel
) {
    var fuelText by remember { mutableStateOf(fuelPrice.toString()) }
    var consumptionText by remember { mutableStateOf(avgConsumption.toString()) }
    var maintText by remember { mutableStateOf(maintPerKm.toString()) }
    var deprText by remember { mutableStateOf(deprPerKm.toString()) }

    var simValue by remember { mutableStateOf("25.00") }
    var simDistance by remember { mutableStateOf("8.5") }
    var simAddress by remember { mutableStateOf("Av. Paulista, 1200") }
    var simAppName by remember { mutableStateOf("Uber") }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section: Configs
        item {
            Text(
                "Parâmetros de Custo Veicular",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF1A1C1E)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                "Ajuste os valores para calibrar o faturamento real. O app desconta estes custos do valor bruto de cada corrida para calcular o lucro líquido.",
                fontSize = 11.sp,
                color = Color.Gray,
                lineHeight = 15.sp
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fuelText,
                        onValueChange = { fuelText = it },
                        label = { Text("Preço do Combustível (R$/L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = consumptionText,
                        onValueChange = { consumptionText = it },
                        label = { Text("Autonomia / Consumo Médio (Km/L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = maintText,
                        onValueChange = { maintText = it },
                        label = { Text("Manutenção Estimada por Km (R$/Km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = deprText,
                        onValueChange = { deprText = it },
                        label = { Text("Depreciação / Desgaste por Km (R$/Km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    Button(
                        onClick = {
                            val fuel = fuelText.toDoubleOrNull() ?: 5.70
                            val cons = consumptionText.toDoubleOrNull() ?: 10.0
                            val maint = maintText.toDoubleOrNull() ?: 0.15
                            val depr = deprText.toDoubleOrNull() ?: 0.10
                            viewModel.updateSettings(fuel, cons, maint, depr)
                            Toast.makeText(context, "Custo operacional atualizado!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_settings_button")
                    ) {
                        Text("SALVAR CUSTOS DO VEÍCULO", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section: Live simulator triggering
        item {
            Text(
                "Painel Simulador de Corridas Uber / 99",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF1A1C1E)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                "Simule o recebimento em tempo real de uma nova viagem de passageiros para testar o detector, a análise e o robô de cálculo lucrativo.",
                fontSize = 11.sp,
                color = Color.Gray,
                lineHeight = 15.sp
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.DarkGray.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { simAppName = "Uber" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (simAppName == "Uber") Color.White else Color.DarkGray,
                                contentColor = if (simAppName == "Uber") Color.Black else Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Uber Code")
                        }
                        Button(
                            onClick = { simAppName = "99" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (simAppName == "99") WarningYellow else Color.DarkGray,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("99 Pop")
                        }
                    }

                    OutlinedTextField(
                        value = simValue,
                        onValueChange = { simValue = it },
                        label = { Text("Valor Total Proposto (R$)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = simDistance,
                        onValueChange = { simDistance = it },
                        label = { Text("Quilometragem Total (Km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = simAddress,
                        onValueChange = { simAddress = it },
                        label = { Text("Local de Partida (Endereço)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        )
                    )

                    Button(
                        onClick = {
                            val valD = simValue.toDoubleOrNull() ?: 25.00
                            val distD = simDistance.toDoubleOrNull() ?: 8.5
                            if (simAddress.isNotEmpty()) {
                                viewModel.triggerRideSimulation(simAppName, valD, distD, simAddress)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HighContrastGreen, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("trigger_simulation_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("TOCAR CORRIDA AGORA!", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- FULLSCREEN INCOMING RIDE OVERLAY ---
@Composable
fun IncomingRideOverlay(
    ride: RideSimulation,
    isAnalyzing: Boolean,
    analysisResult: String?,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    // Interactive progress bar for the 15 seconds ride accept countdown
    var countdownProgress by remember { mutableStateOf(1.0f) }
    var secondsLeft by remember { mutableStateOf(15) }

    LaunchedEffect(ride) {
        countdownProgress = 1.0f
        secondsLeft = 15
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
            countdownProgress = secondsLeft / 15f
        }
        onDecline() // auto decline when countdown reaches zero
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable(enabled = false) {}, // intercept clicks or dismisses
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .background(CardBackground, RoundedCornerShape(24.dp))
                .border(2.dp, AccentTeal, RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(HighContrastRed, CircleShape)
                )
                Text(
                    text = "NOVA VIAGEM TOCANDO: ${ride.sourceApp.uppercase()}",
                    color = AccentTeal,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 1.5.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Pulse radar effect mimicking Uber map alert
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .drawBehind {
                        drawCircle(
                            color = AccentTeal,
                            radius = size.minDimension / 2 * countdownProgress,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(AccentTeal.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Car",
                        tint = AccentTeal,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Values Block
            Text(
                text = "R$ ${String.format(Locale.US, "%.2f", ride.valueBrl)}",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "${ride.distanceKm} km propostos",
                color = Color.LightGray,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = Color.DarkGray)
            Spacer(modifier = Modifier.height(10.dp))

            // Pickup coordinates / address
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Place, contentDescription = "Location", tint = HighContrastGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = "Instante inicial: ${ride.startAddress}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // AI / Analytical verdict display box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                if (isAnalyzing) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = AccentTeal)
                        Text(
                            "Analisando métricas de lucratividade com IA Gemini...",
                            color = AccentTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (!analysisResult.isNullOrBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("VEREDITO DO ANALISADOR IA:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentTeal, letterSpacing = 1.sp)
                        Text(
                            text = analysisResult,
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Timer Bar
            LinearProgressIndicator(
                progress = { countdownProgress },
                color = HighContrastGreen,
                trackColor = Color.DarkGray,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Large Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onDecline,
                    colors = ButtonDefaults.buttonColors(containerColor = HighContrastRed.copy(alpha = 0.2f), contentColor = HighContrastRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(2.dp, HighContrastRed, RoundedCornerShape(12.dp))
                        .testTag("decline_ride_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("REJEITAR (Foco)", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }

                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = HighContrastGreen, contentColor = Color.Black),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(56.dp)
                        .testTag("accept_ride_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ACEITAR CORRIDA", fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
            }
        }
    }
}

// Custom simple widgets
@Composable
fun EmptyStateView(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, color = Color(0xFF1A1C1E), fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
        }
    }
}

// --- SHEET: REGISTRO DE GANHOS MANUAL ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEarningSheet(
    onDismiss: () -> Unit,
    onAdd: (source: String, amount: Double, distance: Double?, duration: Int?, desc: String?) -> Unit
) {
    var source by remember { mutableStateOf("Uber") }
    var amountText by remember { mutableStateOf("") }
    var distanceText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val sources = listOf("Uber", "99", "InDrive", "Particular", "Outros")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.DarkGray) }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .navigationBarsPadding()
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Registrar Ganho Manual", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1A1C1E))

            // Horizontal app selector
            Column {
                Text("Aplicativo de Origem", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sources.forEach { src ->
                        FilterChip(
                            selected = source == src,
                            onClick = { source = src },
                            label = { Text(src) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentTeal,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFE1E2E9),
                                labelColor = Color(0xFF1A1C1E)
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Valor Total do Faturamento (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_earning_amount_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal,
                    unfocusedBorderColor = Color(0xFFE1E2E9),
                    focusedLabelColor = AccentTeal,
                    unfocusedLabelColor = Color(0xFF74777F),
                    focusedTextColor = Color(0xFF1A1C1E),
                    unfocusedTextColor = Color(0xFF1A1C1E)
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = { Text("Km Rodados (opcional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTeal,
                        unfocusedBorderColor = Color(0xFFE1E2E9),
                        focusedLabelColor = AccentTeal,
                        unfocusedLabelColor = Color(0xFF74777F),
                        focusedTextColor = Color(0xFF1A1C1E),
                        unfocusedTextColor = Color(0xFF1A1C1E)
                    )
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Minutos (opcional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentTeal,
                        unfocusedBorderColor = Color(0xFFE1E2E9),
                        focusedLabelColor = AccentTeal,
                        unfocusedLabelColor = Color(0xFF74777F),
                        focusedTextColor = Color(0xFF1A1C1E),
                        unfocusedTextColor = Color(0xFF1A1C1E)
                    )
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Observação / Descrição") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal,
                    unfocusedBorderColor = Color(0xFFE1E2E9),
                    focusedLabelColor = AccentTeal,
                    unfocusedLabelColor = Color(0xFF74777F),
                    focusedTextColor = Color(0xFF1A1C1E),
                    unfocusedTextColor = Color(0xFF1A1C1E)
                )
            )

            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (amt != null) {
                        onAdd(
                            source,
                            amt,
                            distanceText.toDoubleOrNull(),
                            durationText.toIntOrNull(),
                            description.ifBlank { "Lançamento de ganho manual" }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HighContrastGreen, contentColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_earning_btn")
            ) {
                Text("SALVAR LANÇAMENTO", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- SHEET: REGISTRO DE DESPESAS MANUAL ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheet(
    onDismiss: () -> Unit,
    onAdd: (type: String, amount: Double, odometer: Double?, desc: String) -> Unit
) {
    var type by remember { mutableStateOf("FUEL") }
    var amountText by remember { mutableStateOf("") }
    var odometerText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val expenseTypes = listOf(
        Pair("FUEL", "Combustível"),
        Pair("MAINTENANCE", "Manutenção"),
        Pair("FOOD", "Refeição"),
        Pair("VEHICLE_FEE", "Taxas/IPVA"),
        Pair("OUTROS", "Outros")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.DarkGray) }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .navigationBarsPadding()
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Registrar Despesa", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1A1C1E))

            // Select block
            Column {
                Text("Categoria do Gasto", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    expenseTypes.forEach { (key, name) ->
                        FilterChip(
                            selected = type == key,
                            onClick = { type = key },
                            label = { Text(name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentTeal,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFE1E2E9),
                                labelColor = Color(0xFF1A1C1E)
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Valor Gasto (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("add_expense_amount_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal,
                    unfocusedBorderColor = Color(0xFFE1E2E9),
                    focusedLabelColor = AccentTeal,
                    unfocusedLabelColor = Color(0xFF74777F),
                    focusedTextColor = Color(0xFF1A1C1E),
                    unfocusedTextColor = Color(0xFF1A1C1E)
                )
            )

            OutlinedTextField(
                value = odometerText,
                onValueChange = { odometerText = it },
                label = { Text("Quilometragem / Odômetro Atual (opcional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal,
                    unfocusedBorderColor = Color(0xFFE1E2E9),
                    focusedLabelColor = AccentTeal,
                    unfocusedLabelColor = Color(0xFF74777F),
                    focusedTextColor = Color(0xFF1A1C1E),
                    unfocusedTextColor = Color(0xFF1A1C1E)
                )
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descrição (Posto de Gasolina, Oficina, etc.)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentTeal,
                    unfocusedBorderColor = Color(0xFFE1E2E9),
                    focusedLabelColor = AccentTeal,
                    unfocusedLabelColor = Color(0xFF74777F),
                    focusedTextColor = Color(0xFF1A1C1E),
                    unfocusedTextColor = Color(0xFF1A1C1E)
                )
            )

            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (amt != null) {
                        onAdd(
                            type,
                            amt,
                            odometerText.toDoubleOrNull(),
                            description.ifBlank { "Despesa de $type" }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HighContrastRed, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_expense_btn")
            ) {
                Text("SALVAR DESPESA", fontWeight = FontWeight.Bold)
            }
        }
    }
}
