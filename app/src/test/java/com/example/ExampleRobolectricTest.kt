package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PreviewTextSize
import com.example.data.ThemePreferencesRepository
import com.example.ui.theme.AppThemeMode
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
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("StylishKit", appName)
    }

    @Test
    fun `preferences persist across repository instances via SharedPreferences`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo1 = ThemePreferencesRepository(context)
        repo1.setThemeMode(AppThemeMode.DARK_SOFT)
        repo1.setPreviewTextSize(PreviewTextSize.LARGE)
        repo1.toggleFavoriteStyle("bold")
        repo1.addHistoryItem("𝐒𝐭𝐲𝐥𝐢𝐬𝐡", "Bold")

        val repo2 = ThemePreferencesRepository(context)
        assertEquals(AppThemeMode.DARK_SOFT, repo2.themeModeFlow.value)
        assertEquals(PreviewTextSize.LARGE, repo2.previewTextSizeFlow.value)
        assertTrue("bold" in repo2.favoriteStyleIdsFlow.value)
        assertEquals(1, repo2.copyHistoryFlow.value.size)
        assertEquals("𝐒𝐭𝐲𝐥𝐢𝐬𝐡", repo2.copyHistoryFlow.value.first().text)

        repo2.clearHistory()
        val repo3 = ThemePreferencesRepository(context)
        assertTrue(repo3.copyHistoryFlow.value.isEmpty())
    }
}
