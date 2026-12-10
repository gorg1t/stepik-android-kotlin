package com.example.mad.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented-тесты (эмулятор/устройство):
 * 1) кнопка публикует уведомление с заголовком "Title" (проверка через NotificationManager);
 * 2) нажатие на уведомление в системной шторке открывает FinishActivity с текстом "Success"
 *    (тот же сценарий, что в чекере курса: Espresso + UI Automator).
 */
@RunWith(AndroidJUnit4::class)
class NotificationFlowTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device: UiDevice = UiDevice.getInstance(instrumentation)
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        // На Android 13+ выдаём POST_NOTIFICATIONS заранее, чтобы тест не зависел от системного диалога.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            instrumentation.uiAutomation.grantRuntimePermission(
                context.packageName,
                Manifest.permission.POST_NOTIFICATIONS,
            )
        }
        NotificationManagerCompat.from(context).cancelAll()
    }

    @After
    fun tearDown() {
        // Шторка закрывается сама при нажатии на уведомление, поэтому достаточно убрать уведомления.
        NotificationManagerCompat.from(context).cancelAll()
    }

    @Test
    fun buttonPostsNotificationWithTitle() {
        onView(withId(R.id.send_notification)).perform(click())

        val posted = waitForOurNotification()
        assertNotNull("Уведомление не появилось", posted)
        assertEquals(
            NotificationHelper.TITLE,
            posted!!.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
        )
        assertNotNull("У уведомления нет действия по нажатию", posted.notification.contentIntent)
    }

    @Test
    fun clickOnNotificationOpensFinishActivity() {
        onView(withId(R.id.send_notification)).perform(click())

        device.openNotification()
        assertTrue(
            "Уведомление «Title» не найдено в шторке",
            device.wait(Until.hasObject(By.text(NotificationHelper.TITLE)), TIMEOUT_MS),
        )
        device.findObject(By.text(NotificationHelper.TITLE)).click()

        assertTrue(
            "FinishActivity не открылась",
            device.wait(Until.hasObject(By.res(context.packageName, "result_text")), TIMEOUT_MS),
        )
        onView(withId(R.id.result_text)).check(matches(withText("Success")))
    }

    private fun waitForOurNotification(): StatusBarNotification? {
        val manager = context.getSystemService(NotificationManager::class.java)
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            manager.activeNotifications
                .firstOrNull { it.id == NotificationHelper.NOTIFICATION_ID }
                ?.let { return it }
            SystemClock.sleep(100)
        }
        return null
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
