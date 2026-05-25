package com.example.ui.dashboard

import android.app.Application
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.MileageLogEntity
import com.example.data.model.RideEntity
import com.example.data.repository.DriverRepository
import com.example.service.GeminiAnalyzerService
import com.example.util.ReportExporter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

data class RideSimulation(
    val sourceApp: String,
    val valueBrl: Double,
    val distanceKm: Double,
    val startAddress: String,
    val timestamp: Long = System.currentTimeMillis()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = DriverRepository(
        database.earningDao(),
        database.expenseDao(),
        database.mileageLogDao(),
        database.rideDao()
    )

    private val sharedPrefs = application.getSharedPreferences("roda_lucrativa_prefs", Context.MODE_PRIVATE)

    // Observables of historical records from Room Db
    val earnings: StateFlow<List<EarningEntity>> = repository.allEarnings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mileageLogs: StateFlow<List<MileageLogEntity>> = repository.allMileageLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rides: StateFlow<List<RideEntity>> = repository.allRides
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings elements for exact operational costs matching
    val fuelPrice = MutableStateFlow(sharedPrefs.getFloat("fuel_price", 5.70f).toDouble())
    val avgConsumption = MutableStateFlow(sharedPrefs.getFloat("avg_consumption", 10.0f).toDouble())
    val maintPerKm = MutableStateFlow(sharedPrefs.getFloat("maint_per_km", 0.15f).toDouble())
    val deprPerKm = MutableStateFlow(sharedPrefs.getFloat("depr_per_km", 0.10f).toDouble())

    // Active workday shift (odometer logging)
    private val _activeWorkday = MutableStateFlow<MileageLogEntity?>(null)
    val activeWorkday: StateFlow<MileageLogEntity?> = _activeWorkday.asStateFlow()

    // Simulated incoming real-time ride
    private val _incomingRide = MutableStateFlow<RideSimulation?>(null)
    val incomingRide: StateFlow<RideSimulation?> = _incomingRide.asStateFlow()

    // AI/Local analyzer computing state
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    // Content analysis response
    private val _lastAnalysisResult = MutableStateFlow<String?>(null)
    val lastAnalysisResult: StateFlow<String?> = _lastAnalysisResult.asStateFlow()

    init {
        checkActiveWorkday()
    }

    private fun checkActiveWorkday() {
        viewModelScope.launch {
            _activeWorkday.value = repository.getActiveWorkday()
        }
    }

    fun updateSettings(fuel: Double, consumption: Double, maint: Double, depr: Double) {
        viewModelScope.launch {
            fuelPrice.value = fuel
            avgConsumption.value = consumption
            maintPerKm.value = maint
            deprPerKm.value = depr

            sharedPrefs.edit().apply {
                putFloat("fuel_price", fuel.toFloat())
                putFloat("avg_consumption", consumption.toFloat())
                putFloat("maint_per_km", maint.toFloat())
                putFloat("depr_per_km", depr.toFloat())
                apply()
            }
        }
    }

    // Workday logger
    fun startWorkday(startKm: Double) {
        viewModelScope.launch {
            val log = MileageLogEntity(startKm = startKm, isWorkdayActive = true)
            repository.insertMileageLog(log)
            checkActiveWorkday()
        }
    }

    fun endWorkday(endKm: Double) {
        viewModelScope.launch {
            val active = _activeWorkday.value
            if (active != null) {
                val updated = active.copy(endKm = endKm, isWorkdayActive = false)
                repository.updateMileageLog(updated)
                
                // Add an automatic mileage log as a completed entity log
                _activeWorkday.value = null
                checkActiveWorkday()
            }
        }
    }

    fun deleteMileageLog(log: MileageLogEntity) {
        viewModelScope.launch {
            repository.deleteMileageLog(log)
            checkActiveWorkday()
        }
    }

    // Add / Delete records
    fun addEarning(source: String, amount: Double, distanceKm: Double?, durationMinutes: Int?, description: String?) {
        viewModelScope.launch {
            val earning = EarningEntity(
                source = source,
                amount = amount,
                distanceKm = distanceKm,
                durationMinutes = durationMinutes,
                description = description
            )
            repository.insertEarning(earning)
        }
    }

    fun deleteEarning(id: Int) {
        viewModelScope.launch {
            repository.deleteEarningById(id)
        }
    }

    fun addExpense(type: String, amount: Double, odometerKm: Double?, description: String) {
        viewModelScope.launch {
            val expense = ExpenseEntity(
                type = type,
                amount = amount,
                odometerKm = odometerKm,
                description = description
            )
            repository.insertExpense(expense)
        }
    }

    fun deleteExpense(id: Int) {
        viewModelScope.launch {
            repository.deleteExpenseById(id)
        }
    }

    fun deleteRideById(id: Int) {
        viewModelScope.launch {
            repository.deleteRideById(id)
        }
    }

    fun clearAllRides() {
        viewModelScope.launch {
            repository.clearAllRides()
        }
    }

    // Exports
    fun exportCSV() {
        ReportExporter.exportToCSV(
            getApplication(),
            earnings.value,
            expenses.value,
            mileageLogs.value
        )
    }

    fun exportDetailedReport(monthName: String) {
        ReportExporter.exportToFormattedTextReport(
            getApplication(),
            earnings.value,
            expenses.value,
            mileageLogs.value,
            monthName
        )
    }

    // Interceptor notification / simulation system
    fun triggerRideSimulation(sourceApp: String, value: Double, distance: Double, startAddress: String) {
        _incomingRide.value = RideSimulation(
            sourceApp = sourceApp,
            valueBrl = value,
            distanceKm = distance,
            startAddress = startAddress
        )
        
        // Soft phone vibration to alert ride-hail incoming matching
        try {
            val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    val vibrationPattern = longArrayOf(0, 300, 150, 300)
                    vibrator.vibrate(VibrationEffect.createWaveform(vibrationPattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 300, 150, 300), -1)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Generate Analysis for this simulation
        viewModelScope.launch {
            _isAnalyzing.value = true
            _lastAnalysisResult.value = null
            
            val result = GeminiAnalyzerService.analyzeRideWithAI(
                distanceKm = distance,
                valueBrl = value,
                fuelPrice = fuelPrice.value,
                avgConsumption = avgConsumption.value,
                maintenancePerKm = maintPerKm.value,
                depreciationPerKm = deprPerKm.value,
                sourceAppName = sourceApp
            )
            
            _lastAnalysisResult.value = result
            _isAnalyzing.value = false
        }
    }

    fun acceptIncomingRide() {
        val rideObj = _incomingRide.value ?: return
        val analysis = _lastAnalysisResult.value ?: "Analisando corrida..."

        viewModelScope.launch {
            // Actual calculated cost
            val costPerKm = (fuelPrice.value / avgConsumption.value) + maintPerKm.value + deprPerKm.value
            val netProfit = rideObj.valueBrl - (rideObj.distanceKm * costPerKm)
            
            // 1. Log as standard automatic earning
            val earning = EarningEntity(
                source = rideObj.sourceApp,
                amount = rideObj.valueBrl,
                distanceKm = rideObj.distanceKm,
                description = "Corrida de ${rideObj.startAddress} (Auto-lançado)"
            )
            repository.insertEarning(earning)

            // 2. Log into the Ride analyzer history database for diagnostics
            val rideHistory = RideEntity(
                startLocationName = rideObj.startAddress,
                distanceKm = rideObj.distanceKm,
                valueBrl = rideObj.valueBrl,
                isProfitable = netProfit > 0 && (rideObj.valueBrl / rideObj.distanceKm) >= 1.4,
                netProfitPerHourBrl = netProfit,
                explanation = analysis
            )
            repository.insertRide(rideHistory)

            Toast.makeText(getApplication(), "Corrida aceita! Ganhos calculados e salvos com sucesso.", Toast.LENGTH_LONG).show()
            _incomingRide.value = null
            _lastAnalysisResult.value = null
        }
    }

    fun declineIncomingRide() {
        _incomingRide.value = null
        _lastAnalysisResult.value = null
    }
}
