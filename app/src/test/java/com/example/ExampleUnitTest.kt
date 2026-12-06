package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun userProfile_defaultValues() {
    val profile = com.example.data.UserProfile()
    assertEquals("Budi Santoso", profile.name)
    assertEquals("budi.santoso@gmail.com", profile.email)
    assertTrue(profile.notificationsActive)
  }

  @Test
  fun notification_readStatus() {
    val notif = com.example.data.AppNotification(
      title = "Pemberitahuan Air",
      message = "Jadwal pembersihan pipa",
      type = "INFO"
    )
    assertFalse(notif.isRead)
    val readNotif = notif.copy(isRead = true)
    assertTrue(readNotif.isRead)
  }

  @Test
  fun quotaConfig_calculation() {
    val quota = com.example.data.QuotaConfig(totalQuota = 500, usedQuota = 150)
    val remaining = quota.totalQuota - quota.usedQuota
    assertEquals(350, remaining)
  }
}
