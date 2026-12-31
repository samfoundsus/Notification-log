package com.example

import android.content.ContentValues
import android.database.Cursor
import android.os.CancellationSignal
import android.service.notification.NotificationListenerService
import android.util.Pair
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteQuery
import androidx.sqlite.db.SupportSQLiteStatement
import com.example.data.db.AppDatabase
import com.example.data.db.NotificationEntity
import com.example.data.repository.ContrastOption
import com.example.service.NotificationCaptureService
import com.example.ui.components.buildNotificationBodyText
import com.example.ui.theme.FallbackDarkColorScheme
import com.example.ui.theme.FallbackLightColorScheme
import com.example.ui.theme.applyContrast
import com.example.ui.theme.contrastRatio
import com.example.ui.theme.darkenScheme
import com.example.util.UpdateCheckResult
import com.example.util.UpdateChecker
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun migration3To4AddsAllColumnsAndIndexWithExpectedDefaults() {
        val executedStatements = mutableListOf<String>()
        val fakeDb = FakeSupportSQLiteDatabase(executedStatements)

        AppDatabase.MIGRATION_3_4.migrate(fakeDb)

        assertEquals(7, executedStatements.size)
        assertTrue(
            executedStatements.any {
                it.contains("ADD COLUMN notificationKey TEXT NOT NULL DEFAULT ''")
            }
        )
        assertTrue(executedStatements.any { it.contains("ADD COLUMN sender TEXT") })
        assertTrue(executedStatements.any { it.contains("ADD COLUMN isOutgoing INTEGER NOT NULL DEFAULT 0") })
        assertTrue(executedStatements.any { it.contains("ADD COLUMN isGroup INTEGER NOT NULL DEFAULT 0") })
        assertTrue(executedStatements.any { it.contains("ADD COLUMN removedAt INTEGER") })
        assertTrue(executedStatements.any { it.contains("ADD COLUMN removalReason TEXT") })
        assertTrue(
            executedStatements.any {
                it.contains(
                    "CREATE INDEX IF NOT EXISTS index_notifications_notificationKey ON notifications(notificationKey)"
                )
            }
        )

        val defaultEntity = NotificationEntity(
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            title = "Alex",
            text = "Hey there",
            timestamp = 1700000000000L
        )
        assertEquals("", defaultEntity.notificationKey)
        assertNull(defaultEntity.sender)
        assertFalse(defaultEntity.isOutgoing)
        assertFalse(defaultEntity.isGroup)
        assertNull(defaultEntity.removedAt)
        assertNull(defaultEntity.removalReason)
    }

    @Test
    fun groupIncomingTextFormatsSenderBoldWithoutDuplicatingPrefix() {
        val formattedAdded = buildNotificationBodyText(
            text = "Hello",
            sender = "Naitik",
            isGroup = true,
            isOutgoing = false,
            boldColor = Color.White
        )
        assertEquals("Naitik: Hello", formattedAdded.text)

        val formattedAlreadyIncluded = buildNotificationBodyText(
            text = "Naitik: Hello",
            sender = "Naitik",
            isGroup = true,
            isOutgoing = false,
            boldColor = Color.White
        )
        assertEquals("Naitik: Hello", formattedAlreadyIncluded.text)

        val outgoingInGroup = buildNotificationBodyText(
            text = "On my way",
            sender = "You",
            isGroup = true,
            isOutgoing = true,
            boldColor = Color.White
        )
        assertEquals("On my way", outgoingInGroup.text)
    }

    @Test
    fun fallbackSchemesMeetContrastRequirementsAtAllLevels() {
        val pairs = listOf(
            FallbackLightColorScheme to false,
            FallbackDarkColorScheme to true
        )

        for ((base, isDark) in pairs) {
            val defaultScheme = applyContrast(base, ContrastOption.DEFAULT, isDark)
            val mediumScheme = applyContrast(base, ContrastOption.MEDIUM, isDark)
            val highScheme = applyContrast(base, ContrastOption.HIGH, isDark)

            for ((option, scheme) in listOf(
                ContrastOption.DEFAULT to defaultScheme,
                ContrastOption.MEDIUM to mediumScheme,
                ContrastOption.HIGH to highScheme
            )) {
                val label = "${if (isDark) "Dark" else "Light"} $option"
                // Text >= 4.5:1
                assertTrue("$label onSurface/surface", contrastRatio(scheme.onSurface, scheme.surface) >= 4.5f)
                assertTrue("$label onSurface/container", contrastRatio(scheme.onSurface, scheme.surfaceContainer) >= 4.5f)
                assertTrue("$label onSurface/containerHigh", contrastRatio(scheme.onSurface, scheme.surfaceContainerHigh) >= 4.5f)
                assertTrue("$label onSurfaceVariant/surface", contrastRatio(scheme.onSurfaceVariant, scheme.surface) >= 4.5f)
                assertTrue("$label onSurfaceVariant/container", contrastRatio(scheme.onSurfaceVariant, scheme.surfaceContainer) >= 4.5f)
                assertTrue("$label primary/surface", contrastRatio(scheme.primary, scheme.surface) >= 4.5f)
                assertTrue("$label onPrimary/primary", contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5f)
                assertTrue("$label onPrimaryContainer/primaryContainer", contrastRatio(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5f)
                assertTrue("$label onSecondaryContainer/secondaryContainer", contrastRatio(scheme.onSecondaryContainer, scheme.secondaryContainer) >= 4.5f)
                assertTrue("$label onErrorContainer/errorContainer", contrastRatio(scheme.onErrorContainer, scheme.errorContainer) >= 4.5f)
                // Icons & outlines >= 3.0:1
                assertTrue("$label outline/surface", contrastRatio(scheme.outline, scheme.surface) >= 3.0f)
                assertTrue("$label outline/container", contrastRatio(scheme.outline, scheme.surfaceContainer) >= 3.0f)
            }

            // Medium and High monotonically raise text, outline, and container separation
            assertTrue(
                contrastRatio(mediumScheme.onSurface, mediumScheme.surfaceContainer) >=
                    contrastRatio(defaultScheme.onSurface, defaultScheme.surfaceContainer)
            )
            assertTrue(
                contrastRatio(highScheme.onSurface, highScheme.surfaceContainer) >=
                    contrastRatio(mediumScheme.onSurface, mediumScheme.surfaceContainer)
            )
            assertTrue(
                contrastRatio(mediumScheme.outline, mediumScheme.surfaceContainer) >=
                    contrastRatio(defaultScheme.outline, defaultScheme.surfaceContainer)
            )
            assertTrue(
                contrastRatio(highScheme.outline, highScheme.surfaceContainer) >=
                    contrastRatio(mediumScheme.outline, mediumScheme.surfaceContainer)
            )
            assertTrue(
                contrastRatio(mediumScheme.surfaceContainer, mediumScheme.surface) >
                    contrastRatio(defaultScheme.surfaceContainer, defaultScheme.surface)
            )
            assertTrue(
                contrastRatio(highScheme.surfaceContainer, highScheme.surface) >
                    contrastRatio(mediumScheme.surfaceContainer, mediumScheme.surface)
            )
        }
    }

    @Test
    fun updateCheckerComparesSemVerCorrectly() {
        assertTrue(UpdateChecker.isNewerVersion("1.2.3", "1.2.2"))
        assertTrue(UpdateChecker.isNewerVersion("v2.0.0", "1.9.9"))
        assertFalse(UpdateChecker.isNewerVersion("1.2.3", "1.2.3"))
        assertFalse(UpdateChecker.isNewerVersion("1.2.2", "1.2.3"))
        assertNull(UpdateChecker.parseSemVer("latest"))
    }

    @Test
    fun removalReasonMappingAndThemeDarkenSchemeWorkCorrectly() {
        assertEquals(
            "Opened",
            NotificationCaptureService.mapRemovalReason(NotificationListenerService.REASON_CLICK)
        )
        assertEquals(
            "Dismissed",
            NotificationCaptureService.mapRemovalReason(NotificationListenerService.REASON_CANCEL)
        )
        assertEquals(
            "Cleared all",
            NotificationCaptureService.mapRemovalReason(NotificationListenerService.REASON_CANCEL_ALL)
        )
        assertEquals(
            "Removed by app",
            NotificationCaptureService.mapRemovalReason(NotificationListenerService.REASON_APP_CANCEL)
        )
        assertEquals(
            "Removed by app",
            NotificationCaptureService.mapRemovalReason(NotificationListenerService.REASON_APP_CANCEL_ALL)
        )
        assertEquals(
            "Snoozed",
            NotificationCaptureService.mapRemovalReason(NotificationListenerService.REASON_SNOOZED)
        )
        assertEquals(
            "Other",
            NotificationCaptureService.mapRemovalReason(999)
        )

        val baseDark = darkColorScheme()
        val darkenedDark = darkenScheme(baseDark, isDark = true)
        assertTrue(darkenedDark.surface.luminance() < baseDark.surface.luminance())
        assertTrue(contrastRatio(darkenedDark.onSurface, darkenedDark.surface) >= 4.5f)
        assertTrue(contrastRatio(darkenedDark.outline, darkenedDark.surfaceContainer) >= 3.0f)

        val baseLight = lightColorScheme()
        val darkenedLight = darkenScheme(baseLight, isDark = false)
        assertTrue(darkenedLight.surfaceContainer.luminance() < baseLight.surfaceContainer.luminance())
        assertTrue(contrastRatio(darkenedLight.onSurface, darkenedLight.surface) >= 4.5f)
        assertTrue(contrastRatio(darkenedLight.outline, darkenedLight.surfaceContainer) >= 3.0f)
    }

    private class FakeSupportSQLiteDatabase(
        private val executedStatements: MutableList<String>
    ) : SupportSQLiteDatabase {
        override fun execSQL(sql: String) {
            executedStatements.add(sql)
        }
        override fun execSQL(sql: String, bindArgs: Array<out Any?>) {
            executedStatements.add(sql)
        }
        override fun compileStatement(sql: String): SupportSQLiteStatement =
            throw UnsupportedOperationException()
        override fun beginTransaction() {}
        override fun beginTransactionNonExclusive() {}
        override fun beginTransactionWithListener(
            transactionListener: android.database.sqlite.SQLiteTransactionListener
        ) {}
        override fun beginTransactionWithListenerNonExclusive(
            transactionListener: android.database.sqlite.SQLiteTransactionListener
        ) {}
        override fun endTransaction() {}
        override fun setTransactionSuccessful() {}
        override fun inTransaction(): Boolean = false
        override val isDbLockedByCurrentThread: Boolean = false
        override fun yieldIfContendedSafely(): Boolean = false
        override fun yieldIfContendedSafely(sleepAfterYieldDelayMillis: Long): Boolean = false
        override var version: Int = 3
        override var maximumSize: Long = 0L
        override fun setMaximumSize(numBytes: Long): Long = 0L
        override var pageSize: Long = 4096L
        override fun query(query: String): Cursor = throw UnsupportedOperationException()
        override fun query(query: String, bindArgs: Array<out Any?>): Cursor =
            throw UnsupportedOperationException()
        override fun query(query: SupportSQLiteQuery): Cursor =
            throw UnsupportedOperationException()
        override fun query(
            query: SupportSQLiteQuery,
            cancellationSignal: CancellationSignal?
        ): Cursor = throw UnsupportedOperationException()
        override fun insert(table: String, conflictAlgorithm: Int, values: ContentValues): Long = 0L
        override fun delete(
            table: String,
            whereClause: String?,
            whereArgs: Array<out Any?>?
        ): Int = 0
        override fun update(
            table: String,
            conflictAlgorithm: Int,
            values: ContentValues,
            whereClause: String?,
            whereArgs: Array<out Any?>?
        ): Int = 0
        override val isReadOnly: Boolean = false
        override val isOpen: Boolean = true
        override fun needUpgrade(newVersion: Int): Boolean = newVersion > version
        override val path: String = ":memory:"
        override fun setLocale(locale: Locale) {}
        override fun setMaxSqlCacheSize(cacheSize: Int) {}
        override fun setForeignKeyConstraintsEnabled(enabled: Boolean) {}
        override fun enableWriteAheadLogging(): Boolean = false
        override fun disableWriteAheadLogging() {}
        override val isWriteAheadLoggingEnabled: Boolean = false
        override val attachedDbs: List<Pair<String, String>>? = emptyList()
        override val isDatabaseIntegrityOk: Boolean = true
        override fun close() {}
    }
}
