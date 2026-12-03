package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RosterSeedData
import com.example.data.model.TeamCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches ePitch 26`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ePitch 26", appName)
    }

    @Test
    fun `seed data includes 108 OVR Messi and full clubs and national teams`() {
        val messi = RosterSeedData.specialMessiCard
        assertEquals(108, messi.ovr)
        assertEquals(99, messi.stats.ballControl)
        assertEquals(99, messi.stats.dribbling)
        assertEquals(99, messi.stats.finishing)
        assertEquals(99, messi.stats.curl)
        assertEquals(97, messi.stats.lowPass)
        assertEquals(96, messi.stats.acceleration)
        assertEquals(92, messi.stats.stamina)

        val clubs = RosterSeedData.teams.filter { it.category == TeamCategory.CLUB }
        val nations = RosterSeedData.teams.filter { it.category == TeamCategory.NATIONAL }
        assertTrue(clubs.size >= 12)
        assertTrue(nations.any { it.id == "bangladesh" })
        assertTrue(nations.any { it.id == "argentina" })
    }
}
