package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppSettings
import com.example.engine.AngleUnit
import com.example.ui.CalculatorUiState
import com.example.ui.screens.AppRoutes
import com.example.ui.screens.CalculatorMode
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.SmartCalcTheme
import com.example.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("GCT Smart Scientific Calculator", appName)
    }

    @Test
    fun `home dashboard renders gct branding and modules in dark theme`() {
        var navigatedTo = ""
        composeRule.setContent {
            SmartCalcTheme(themeMode = ThemeMode.DARK) {
                HomeDashboardScreen(
                    settings = AppSettings(angleUnit = AngleUnit.DEG),
                    recentHistory = emptyList(),
                    onNavigate = { navigatedTo = it },
                    onReuseRecent = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("GCT Smart Scientific Calculator").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_open_calculator").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_open_solver").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_card_${AppRoutes.CALCULATOR}").performClick()
        assertEquals(AppRoutes.CALCULATOR, navigatedTo)
    }

    @Test
    fun `calculator keypad click updates expression and shows result`() {
        var expr = ""
        var toggledAngle = false
        var evaluated = false
        composeRule.setContent {
            SmartCalcTheme(themeMode = ThemeMode.LIGHT) {
                CalculatorScreen(
                    initialMode = CalculatorMode.BASIC,
                    calcState = CalculatorUiState(
                        expression = "7×8",
                        displayResult = "56",
                        lastAns = 56.0,
                        justEvaluated = true
                    ),
                    settings = AppSettings(angleUnit = AngleUnit.DEG),
                    onAppendToken = { expr += it },
                    onToggleSign = {},
                    onDeleteLast = {},
                    onClearAll = {},
                    onEvaluate = { evaluated = true },
                    onToggleSecond = {},
                    onToggleAngleUnit = { toggledAngle = true },
                    onMemoryClear = {},
                    onMemoryRecall = {},
                    onMemoryAdd = {},
                    onMemorySubtract = {},
                    onSaveHistory = { _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("calc_result_text").assertTextContains("56")
        composeRule.onNodeWithTag("calc_ans_indicator").assertIsDisplayed()
        composeRule.onNodeWithTag("calc_angle_toggle").performClick()
        assertTrue(toggledAngle)
        composeRule.onNodeWithTag("key_9").performClick()
        assertEquals("9", expr)
        composeRule.onNodeWithTag("key_eq").performScrollTo().performClick()
        assertTrue(evaluated)
    }

    @Test
    fun `scientific calculator mode exposes trig and memory keys`() {
        var expr = ""
        composeRule.setContent {
            SmartCalcTheme(themeMode = ThemeMode.DARK) {
                CalculatorScreen(
                    initialMode = CalculatorMode.SCIENTIFIC,
                    calcState = CalculatorUiState(expression = "", displayResult = "0"),
                    settings = AppSettings(angleUnit = AngleUnit.RAD),
                    onAppendToken = { expr += it },
                    onToggleSign = {},
                    onDeleteLast = {},
                    onClearAll = {},
                    onEvaluate = {},
                    onToggleSecond = {},
                    onToggleAngleUnit = {},
                    onMemoryClear = {},
                    onMemoryRecall = {},
                    onMemoryAdd = {},
                    onMemorySubtract = {},
                    onSaveHistory = { _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sci_sin").performClick()
        assertEquals("sin(", expr)
        composeRule.onNodeWithTag("open_constants_button").assertIsDisplayed()
    }

    @Test
    fun `settings screen renders theme and language selectors`() {
        var selectedTheme: ThemeMode? = null
        composeRule.setContent {
            SmartCalcTheme(themeMode = ThemeMode.LIGHT) {
                SettingsScreen(
                    settings = AppSettings(),
                    onSetThemeMode = { selectedTheme = it },
                    onSetAngleUnit = {},
                    onSetPrecision = {},
                    onSetHaptic = {},
                    onSetSound = {},
                    onSetFontSize = {},
                    onSetLanguage = {},
                    onSetAutoSave = {},
                    onResetSettings = {},
                    onClearHistory = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setting_theme_dark").performClick()
        assertEquals(ThemeMode.DARK, selectedTheme)
    }
}
