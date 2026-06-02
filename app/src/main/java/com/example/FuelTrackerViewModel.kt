package com.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class EfficiencyCategory {
    HIGH, NORMAL, LOW, NONE
}

data class FuelTrackerUiState(
    val kmRun: String = "",
    val prevBalance: String = "",
    val fuelReceived: String = "",
    val fuelConsumed: String = "",
    val totalFuel: Double = 0.0,
    val remainingFuel: Double = 0.0,
    val efficiency: Double? = null,
    val warnings: List<String> = emptyList(),
    val efficiencyCategory: EfficiencyCategory = EfficiencyCategory.NONE
)

class FuelTrackerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FuelTrackerUiState())
    val uiState: StateFlow<FuelTrackerUiState> = _uiState.asStateFlow()

    fun updateKmRun(input: String) {
        val filtered = filterDecimalInput(input)
        _uiState.update { it.copy(kmRun = filtered) }
        recalculate()
    }

    fun updatePrevBalance(input: String) {
        val filtered = filterDecimalInput(input)
        _uiState.update { it.copy(prevBalance = filtered) }
        recalculate()
    }

    fun updateFuelReceived(input: String) {
        val filtered = filterDecimalInput(input)
        _uiState.update { it.copy(fuelReceived = filtered) }
        recalculate()
    }

    fun updateFuelConsumed(input: String) {
        val filtered = filterDecimalInput(input)
        _uiState.update { it.copy(fuelConsumed = filtered) }
        recalculate()
    }

    fun reset() {
        _uiState.value = FuelTrackerUiState()
    }

    private fun filterDecimalInput(input: String): String {
        // Allow only digits and at most one decimal point, no negative signs or spaces
        var decimalSet = false
        return input.filter { char ->
            if (char == '.' && !decimalSet) {
                decimalSet = true
                true
            } else {
                char.isDigit()
            }
        }
    }

    private fun recalculate() {
        val state = _uiState.value
        val kmRunDouble = state.kmRun.toDoubleOrNull() ?: 0.0
        val prevBalanceDouble = state.prevBalance.toDoubleOrNull() ?: 0.0
        val fuelReceivedDouble = state.fuelReceived.toDoubleOrNull() ?: 0.0
        val fuelConsumedDouble = state.fuelConsumed.toDoubleOrNull() ?: 0.0

        val totalFuel = prevBalanceDouble + fuelReceivedDouble
        val remainingFuel = totalFuel - fuelConsumedDouble

        val efficiency = if (fuelConsumedDouble > 0.0 && kmRunDouble > 0.0) {
            kmRunDouble / fuelConsumedDouble
        } else {
            null
        }

        val efficiencyCategory = when {
            efficiency == null -> EfficiencyCategory.NONE
            efficiency >= 18.0 -> EfficiencyCategory.HIGH
            efficiency < 12.0 -> EfficiencyCategory.LOW
            else -> EfficiencyCategory.NORMAL
        }

        val warnings = mutableListOf<String>()
        if (remainingFuel < 0.0) {
            warnings.add("⚠️ <strong>अत्यधिक खपत चेतावनी (Over-Consumption):</strong> ऋणात्मक \"शेष ईंधन\" बैलेंस दर्शाता है कि उपलब्ध स्टॉक से अधिक ईंधन की खपत की गई है।")
        }
        if (efficiency != null && efficiency < 12.0) {
            warnings.add("🔧 <strong>रखरखाव की आवश्यकता है (< 12 km/L):</strong> आपका वाहन कम माइलेज दे रहा है। दक्षता सुधारने के लिए ट्यून-अप या सर्विसिंग की सलाह दी जाती है।")
        }

        _uiState.update {
            it.copy(
                totalFuel = totalFuel,
                remainingFuel = remainingFuel,
                efficiency = efficiency,
                efficiencyCategory = efficiencyCategory,
                warnings = warnings
            )
        }
    }
}
