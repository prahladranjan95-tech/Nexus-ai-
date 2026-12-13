package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.NexusRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AppLanguage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.FarmRecordEntity
import com.example.data.local.NexusDatabase
import com.example.ui.navigation.NexusRoutes
import com.example.utils.VoiceEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: NexusDatabase
    private lateinit var repository: NexusRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, NexusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = NexusRepository(context, db.nexusDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name resource matches Nexus AI`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Nexus AI", appName)
    }

    @Test
    fun `voice navigation detects English and Hindi module commands`() {
        assertEquals(NexusRoutes.CODING, VoiceEngine.detectNavigationRoute("Open Coding Studio"))
        assertEquals(NexusRoutes.KALI, VoiceEngine.detectNavigationRoute("launch kali linux"))
        assertEquals(NexusRoutes.KISAN, VoiceEngine.detectNavigationRoute("किसान खोलो"))
        assertEquals(NexusRoutes.EDUCATION, VoiceEngine.detectNavigationRoute("open bihar board education"))
        assertEquals(NexusRoutes.FORMSAATHI, VoiceEngine.detectNavigationRoute("open form saathi"))
        assertEquals(NexusRoutes.ENGLISH, VoiceEngine.detectNavigationRoute("start english learning"))
        assertEquals(NexusRoutes.GAONCONNECT, VoiceEngine.detectNavigationRoute("open gaon connect"))
        assertEquals(NexusRoutes.CREATOR, VoiceEngine.detectNavigationRoute("launch creator studio"))
        assertEquals(NexusRoutes.SETTINGS, VoiceEngine.detectNavigationRoute("open settings"))
        assertEquals(NexusRoutes.PROFILE, VoiceEngine.detectNavigationRoute("open profile"))
        assertEquals(NexusRoutes.CAMERA_VISION, VoiceEngine.detectNavigationRoute("open camera vision"))
        assertEquals(NexusRoutes.COMPANION, VoiceEngine.detectNavigationRoute("स्क्रीन कंपैनियन खोलो"))
        assertNull(VoiceEngine.detectNavigationRoute("what is the weather today"))
    }

    @Test
    fun `room repository seeds starters and encrypts memories at rest with edit support`() = runTest {
        repository.ensureSeeded()
        assertTrue(repository.codeProjects.first().size >= 2)
        assertTrue(repository.businesses.first().size >= 4)
        assertTrue(repository.formReminders.first().size >= 2)

        repository.addMessage(ChatMessageEntity(role = "user", content = "Namaste Nexus"))
        assertEquals(1, repository.messages.first().size)

        repository.addMemory("Class 12 Science Student", "Education")
        val rawStored = db.nexusDao().observeMemories().first().first()
        assertTrue(com.example.security.NexusCryptoVault.isEncrypted(rawStored.fact))
        assertNotEquals("Class 12 Science Student", rawStored.fact)

        val decrypted = repository.memories.first()
        assertEquals(1, decrypted.size)
        assertEquals("Class 12 Science Student", decrypted.first().fact)

        repository.updateMemory(decrypted.first().id, "Preparing for JEE & Bihar Board", "Study")
        val updated = repository.memories.first().first()
        assertEquals("Preparing for JEE & Bihar Board", updated.fact)
        assertEquals("Study", updated.category)

        repository.addFarmRecord(
            FarmRecordEntity(title = "Wheat Sale", recordType = "INCOME", crop = "Wheat", amountInr = 25000.0)
        )
        repository.addFarmRecord(
            FarmRecordEntity(title = "DAP Fertilizer", recordType = "EXPENSE", crop = "Wheat", amountInr = 4500.0)
        )
        val records = repository.farmRecords.first()
        assertEquals(2, records.size)
        val net = records.filter { it.recordType == "INCOME" }.sumOf { it.amountInr } -
            records.filter { it.recordType == "EXPENSE" }.sumOf { it.amountInr }
        assertEquals(20500.0, net, 0.01)
    }

    @Test
    fun `sensitive content redactor blocks banking apps and strips OTPs passwords and cards`() {
        assertTrue(com.example.security.SensitiveContentRedactor.isProtectedSensitiveApp("com.phonepe.app"))
        assertTrue(com.example.security.SensitiveContentRedactor.isProtectedSensitiveApp("com.sbi.lotusintouch"))
        assertTrue(com.example.security.SensitiveContentRedactor.isProtectedSensitiveApp("com.whatsapp"))
        assertFalse(com.example.security.SensitiveContentRedactor.isProtectedSensitiveApp("com.android.chrome"))

        val otpResult = com.example.security.SensitiveContentRedactor.redactSensitiveText("Your bank OTP is 482910 for transfer")
        assertTrue(otpResult.redactedCount >= 1)
        assertFalse(otpResult.sanitizedText.contains("482910"))

        val pwdResult = com.example.security.SensitiveContentRedactor.redactSensitiveText("password: MySecret99")
        assertTrue(pwdResult.redactedCount >= 1)
        assertFalse(pwdResult.sanitizedText.contains("MySecret99"))

        val cardResult = com.example.security.SensitiveContentRedactor.redactSensitiveText("Card 4532 1122 3344 5566")
        assertTrue(cardResult.redactedCount >= 1)
        assertFalse(cardResult.sanitizedText.contains("5566"))
    }

    @Test
    fun `placeholder AI repository returns clearly labeled bilingual preview responses`() = runTest {
        val ai = PlaceholderAiRepository()
        val enResp = ai.chat("Help me plan my day", emptyList(), listOf("Student"), AppLanguage.EN)
        assertTrue(enResp.isPlaceholder)
        assertTrue(enResp.text.contains("Sample AI Response"))
        assertTrue(enResp.notice.contains("Firebase"))

        val hiResp = ai.translate("hello", AppLanguage.HI)
        assertTrue(hiResp.isPlaceholder)
        assertTrue(hiResp.text.contains("नमस्ते"))

        val screenResp = ai.analyzeScreenContext(
            appName = "com.android.chrome",
            appCategory = "Web Browsing",
            visibleTexts = listOf("Bihar Board Notes"),
            buttons = listOf("Download PDF"),
            screenFrameInfo = "720x1280 Dark UI",
            userQuestion = "Explain this page",
            memories = listOf("Class 12"),
            language = AppLanguage.EN
        )
        assertTrue(screenResp.isPlaceholder)
        assertTrue(screenResp.text.contains("Sample Live Screen Analysis"))
    }
}
