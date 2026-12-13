package com.example

import com.example.core.i18n.Strings
import com.example.domain.AppLang
import com.example.domain.FinanceCalculator
import com.example.domain.NavModule
import com.example.domain.PasswordHasher
import com.example.domain.PeakCatalog
import com.example.domain.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun financeCalculator_baseScenario_matchesExpectedMargins() {
        val y1 = FinanceCalculator.calculateYear(yearIndex = 0, scenarioIndex = 1, priceUzs = 3600, year1VolumeM = 3.6)
        assertEquals(3.6, y1.volumeM, 0.001)
        assertEquals(2300.0, y1.variableCostPerUnit, 0.001)
        assertEquals(1300.0, y1.marginPerUnit, 0.001)
        assertEquals(12.96, y1.revenueBn, 0.01)
        assertTrue(y1.operatingResultBn < 0.0)
        assertEquals(5.4 / 1.3, y1.breakEvenM, 0.05)

        val payback = FinanceCalculator.calculatePaybackMonths(scenarioIndex = 1, priceUzs = 3600, year1VolumeM = 3.6)
        assertNotNull(payback)
        assertTrue(payback!! > 12.0)
    }

    @Test
    fun passwordHasher_verifiesCorrectAndRejectsWrongPassword() {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashSecret("PeakCeo@2026", salt)
        assertTrue(PasswordHasher.verifySecret("PeakCeo@2026", salt, hash))
        assertFalse(PasswordHasher.verifySecret("WrongPass", salt, hash))
    }

    @Test
    fun rbac_permissionsEnforcedStrictly() {
        assertEquals(10, UserRole.CEO.allowedModules.size)
        assertTrue(UserRole.CEO.canManageUsers)
        assertFalse(UserRole.CEO.canInspectAndReleaseQuality)

        assertTrue(UserRole.QUALITY.canInspectAndReleaseQuality)
        assertFalse(UserRole.QUALITY.canManageFactory)

        assertTrue(UserRole.ACCOUNTANT.canManageAccounting)
        assertFalse(UserRole.OPERATIONS.canManageAccounting)

        assertEquals(listOf(NavModule.FACTORY, NavModule.TASKS), UserRole.EMPLOYEE.allowedModules)
        assertFalse(UserRole.EMPLOYEE.canManageFactory)
    }

    @Test
    fun qualitySpecs_zeroHasLowBrixRange() {
        val zeroBrix = PeakCatalog.specRangeForCheck("PEAK Zero 0.5 L PET", 0)!!
        assertTrue(0.2 in zeroBrix)
        assertFalse(10.5 in zeroBrix)
    }

    @Test
    fun trilingualLocalization_returnsDistinctStrings() {
        assertEquals("Umumiy", Strings.get("home", AppLang.UZ))
        assertEquals("Overview", Strings.get("home", AppLang.EN))
        assertEquals("Обзор", Strings.get("home", AppLang.RU))
    }
}
