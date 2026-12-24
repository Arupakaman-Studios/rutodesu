package com.arupakaman.rutodesu

import com.arupakaman.rutodesu.root.RootReport
import com.arupakaman.rutodesu.root.RootSignal
import com.arupakaman.rutodesu.uiModules.home.HomeUiState
import com.arupakaman.rutodesu.uiModules.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val report = RootReport(
        signals = setOf(RootSignal.SU_BINARY),
        suPath = "/system/xbin/su",
        busyBoxPath = null,
        magiskPath = null,
        rootManagerApps = emptyList(),
        rootCloakingApps = emptyList(),
        potentiallyUnwantedApps = emptyList(),
        isXposedInstalled = false,
        hasKernelSu = false,
        hasAPatch = false,
        bootState = null
    )

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `check shows progress, ignores a second tap and then shows the report`() = runTest(dispatcher) {
        var runs = 0
        val viewModel = HomeViewModel(
            runCheck = {
                runs++
                report
            },
            dispatcher = dispatcher
        )
        assertEquals(HomeUiState(), viewModel.uiState.value)

        viewModel.check()
        viewModel.check()
        assertTrue(viewModel.uiState.value.isChecking)

        testScheduler.advanceUntilIdle()
        assertEquals(HomeUiState(isChecking = false, report = report), viewModel.uiState.value)
        assertEquals(1, runs)
    }
}
