package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `verify app name string resource`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Smart Fuel Tracker", appName)
    }

    @Test
    fun `verify fuel computations with standard inputs`() {
        val viewModel = FuelTrackerViewModel()
        
        // Simulating the user values:
        // Km Run: 1464, Prev Balance: 19, Fuel Received: 182, Fuel Consumed: 183
        viewModel.updateKmRun("1464")
        viewModel.updatePrevBalance("19")
        viewModel.updateFuelReceived("182")
        viewModel.updateFuelConsumed("183")

        val state = viewModel.uiState.value

        // Total Fuel = 19 + 182 = 201
        assertEquals(201.0, state.totalFuel, 0.001)

        // Remaining Fuel = 201 - 183 = 18
        assertEquals(18.0, state.remainingFuel, 0.001)

        // Efficiency = 1464 / 183 = 8.0 km/L
        assertNotNull(state.efficiency)
        assertEquals(8.0, state.efficiency!!, 0.001)

        // Since efficiency (8.0) is < 12, EfficiencyCategory should be LOW
        assertEquals(EfficiencyCategory.LOW, state.efficiencyCategory)

        // It should contain 1 warning for low mileage and 0 for negative remaining fuel
        assertEquals(1, state.warnings.size)
        assert(state.warnings.first().contains("रखरखाव"))
    }

    @Test
    fun `verify fuel calculations reset sets defaults`() {
        val viewModel = FuelTrackerViewModel()
        viewModel.updateKmRun("100")
        viewModel.reset()

        val state = viewModel.uiState.value
        assertEquals("", state.kmRun)
        assertEquals(0.0, state.totalFuel, 0.001)
        assertNull(state.efficiency)
    }
}
