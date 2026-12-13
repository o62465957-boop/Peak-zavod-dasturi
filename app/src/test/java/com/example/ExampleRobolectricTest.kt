package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AuthResult
import com.example.data.local.OpResult
import com.example.data.local.PeakFactoryDatabase
import com.example.data.local.PeakFactoryRepository
import com.example.data.local.SessionPreferences
import com.example.domain.UserRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: PeakFactoryDatabase
    private lateinit var repo: PeakFactoryRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, PeakFactoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = PeakFactoryRepository(db, SessionPreferences(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun appName_matchesPeakFactoryOS() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Peak Factory OS", appName)
    }

    @Test
    fun repository_seedsAndAuthenticatesAllRoles() = runBlocking {
        repo.ensureSeeded()
        val authCeo = repo.authenticate("director", "PeakCeo@2026")
        assertTrue(authCeo is AuthResult.Success)
        val authFail = repo.authenticate("director", "wrong")
        assertTrue(authFail is AuthResult.Failure)

        val authQc = repo.authenticate("quality", "PeakQc@2026")
        assertTrue(authQc is AuthResult.Success)
        assertEquals(UserRole.QUALITY.key, (authQc as AuthResult.Success).user.roleKey)
    }

    @Test
    fun factoryBom_deductsStockAndBlocksShortage() = runBlocking {
        repo.ensureSeeded()
        val invBefore = repo.inventory.first().first { it.id == 0 }.onHand
        val resOk = repo.openProductionBatch(UserRole.OPERATIONS, "operations", 0, "2", 2000, 0)
        assertEquals(OpResult.Ok, resOk)
        val invAfter = repo.inventory.first().first { it.id == 0 }.onHand
        assertEquals(invBefore - 1000.0, invAfter, 0.1)

        // Try opening an enormous batch exceeding sugar inventory
        val resShort = repo.openProductionBatch(UserRole.OPERATIONS, "operations", 0, "2", 1_000_000, 0)
        assertTrue(resShort is OpResult.Error && resShort.key == "short")
    }
}
