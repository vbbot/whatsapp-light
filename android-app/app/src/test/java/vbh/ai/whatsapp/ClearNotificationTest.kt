package vbh.ai.whatsapp

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ClearNotificationTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private lateinit var db: SQLiteDatabase

    @Before fun setUp() {
        db = ChatDb(app, null).writableDatabase
        MessageStore.open(db)
        WaCore.prepare(app)
    }

    @After fun tearDown() = db.close()

    private fun receive(
        id: String,
        chat: String,
    ) = WaCore.onMessage(chat, chat, "", id, "hi from $chat", 10, false, false, "", "", "", "", "", "")

    private fun shown() =
        app
            .getSystemService(NotificationManager::class.java)
            .activeNotifications
            .map { it.notification.extras.getString(Notification.EXTRA_TEXT) }
            .toSet()

    @Test fun clearsOnlyTheOpenedChatsNotification() {
        receive("1", "a@lid")
        receive("2", "b@lid")
        assertEquals(setOf("hi from a@lid", "hi from b@lid"), shown())

        WaCore.clearNotification("a@lid")

        assertEquals(setOf("hi from b@lid"), shown())
    }
}
