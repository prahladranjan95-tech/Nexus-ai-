package com.example.data

import android.content.Context
import com.example.data.local.*
import com.example.security.NexusCryptoVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

data class WorkspaceFile(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModified: Long
)

class NexusRepository(
    private val context: Context,
    private val dao: NexusDao
) {
    val messages: Flow<List<ChatMessageEntity>> = dao.observeMessages()
    val memories: Flow<List<AiMemoryEntity>> = dao.observeMemories().map { list ->
        list.map { item -> item.copy(fact = NexusCryptoVault.decrypt(item.fact)) }
    }
    val codeProjects: Flow<List<CodeProjectEntity>> = dao.observeCodeProjects()
    val farmRecords: Flow<List<FarmRecordEntity>> = dao.observeFarmRecords()
    val formReminders: Flow<List<FormReminderEntity>> = dao.observeFormReminders()
    val businesses: Flow<List<LocalBusinessEntity>> = dao.observeBusinesses()
    val quizScores: Flow<List<QuizScoreEntity>> = dao.observeQuizScores()
    val kaliLogs: Flow<List<KaliCommandLogEntity>> = dao.observeKaliLogs()

    suspend fun ensureSeeded() {
        if (dao.countCodeProjects() == 0) {
            dao.upsertCodeProject(
                CodeProjectEntity(
                    title = "neon_dashboard.html",
                    language = "HTML",
                    code = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <style>
    body { margin: 0; font-family: system-ui; background: #05070D; color: #E2F1FF; display: grid; place-items: center; min-height: 100vh; }
    .card { padding: 24px 28px; border-radius: 18px; background: rgba(18,26,48,0.85); border: 1px solid #00E5FF; box-shadow: 0 0 28px rgba(0,229,255,0.25); text-align: center; }
    h2 { margin: 0 0 8px; color: #00E5FF; }
    button { margin-top: 12px; padding: 10px 18px; border: none; border-radius: 99px; background: linear-gradient(90deg,#00E5FF,#9D4EDD); color: #05070D; font-weight: 700; }
  </style>
</head>
<body>
  <div class="card">
    <h2>Nexus AI Live Web Preview</h2>
    <p id="status">Interactive HTML/CSS/JS running inside Coding Studio</p>
    <button onclick="document.getElementById('status').innerText='Signal Active • ' + new Date().toLocaleTimeString()">Run Action</button>
  </div>
</body>
</html>"""
                )
            )
            dao.upsertCodeProject(
                CodeProjectEntity(
                    title = "kisan_calculator.py",
                    language = "Python",
                    code = """# Bihar Kisan Fertilizer Estimator
def estimate_npk(acres: float, crop: str = "wheat") -> dict:
    rates = {
        "wheat": {"urea_kg": 110, "dap_kg": 55, "mop_kg": 25},
        "paddy": {"urea_kg": 100, "dap_kg": 50, "mop_kg": 30},
    }
    r = rates.get(crop.lower(), rates["wheat"])
    return {k: round(v * acres, 1) for k, v in r.items()}

if __name__ == "__main__":
    print("2 Acres Wheat NPK:", estimate_npk(2.0, "wheat"))
"""
                )
            )
        }

        if (dao.countFormReminders() == 0) {
            dao.insertFormReminder(
                FormReminderEntity(
                    title = "Bihar Post-Matric Scholarship KYC",
                    category = "Scholarship",
                    deadline = "31 Dec 2026",
                    notes = "Income, Caste, Residence Certificate + Aadhaar Seeded Bank Account"
                )
            )
            dao.insertFormReminder(
                FormReminderEntity(
                    title = "BSSC Inter-Level Document Verification",
                    category = "Job",
                    deadline = "15 Jan 2027",
                    notes = "10th/12th Marksheet, 35x45mm Photo (<=50KB), Hindi/English Signature"
                )
            )
        }

        if (dao.countBusinesses() == 0) {
            val starters = listOf(
                LocalBusinessEntity(
                    name = "Shree Ganesh Agro & Beej Bhandar",
                    category = "Agro Shop",
                    ownerName = "Rameshwar Prasad",
                    phone = "+919801122334",
                    village = "Bihta Block, Patna",
                    rateInfo = "Certified Wheat/Paddy Seeds, Urea, DAP & Sprayers"
                ),
                LocalBusinessEntity(
                    name = "Kishan Tractor & Harvester Seva",
                    category = "Tractor",
                    ownerName = "Manoj Kumar Yadav",
                    phone = "+919934455667",
                    village = "Danapur Rural",
                    rateInfo = "Rotavator ₹800/hr • Cultivator ₹650/hr"
                ),
                LocalBusinessEntity(
                    name = "Vikash Electrical & Solar Pump Repair",
                    category = "Electrician",
                    ownerName = "Vikash Sharma",
                    phone = "+919431234560",
                    village = "Phulwari Sharif",
                    rateInfo = "Submersible motor winding, inverter & house wiring"
                ),
                LocalBusinessEntity(
                    name = "Jan Seva CSC & Online Form Point",
                    category = "CSC / Cyber",
                    ownerName = "Priya Kumari",
                    phone = "+918877665544",
                    village = "Hajipur Chowk",
                    rateInfo = "Aadhaar print, RTPS Bihar certificates, Govt job forms"
                )
            )
            starters.forEach { dao.insertBusiness(it) }
        }
    }

    suspend fun addMessage(message: ChatMessageEntity) = dao.insertMessage(message)
    suspend fun clearMessages() = dao.clearMessages()

    suspend fun addMemory(fact: String, category: String) =
        dao.insertMemory(AiMemoryEntity(fact = NexusCryptoVault.encrypt(fact.trim()), category = category))

    suspend fun updateMemory(id: Long, fact: String, category: String) =
        dao.updateMemory(id, NexusCryptoVault.encrypt(fact.trim()), category)

    suspend fun toggleMemory(id: Long, active: Boolean) = dao.toggleMemory(id, active)
    suspend fun deleteMemory(id: Long) = dao.deleteMemory(id)
    suspend fun clearMemories() = dao.clearMemories()

    suspend fun saveCodeProject(project: CodeProjectEntity) = dao.upsertCodeProject(project)
    suspend fun deleteCodeProject(id: Long) = dao.deleteCodeProject(id)

    suspend fun addFarmRecord(record: FarmRecordEntity) = dao.insertFarmRecord(record)
    suspend fun deleteFarmRecord(id: Long) = dao.deleteFarmRecord(id)

    suspend fun addFormReminder(reminder: FormReminderEntity) = dao.insertFormReminder(reminder)
    suspend fun toggleFormReminder(id: Long, completed: Boolean) = dao.toggleFormReminder(id, completed)
    suspend fun deleteFormReminder(id: Long) = dao.deleteFormReminder(id)

    suspend fun addBusiness(business: LocalBusinessEntity) = dao.insertBusiness(business)
    suspend fun deleteBusiness(id: Long) = dao.deleteBusiness(id)

    suspend fun saveQuizScore(score: QuizScoreEntity) = dao.insertQuizScore(score)

    suspend fun addKaliLog(log: KaliCommandLogEntity) = dao.insertKaliLog(log)
    suspend fun clearKaliLogs() = dao.clearKaliLogs()

    fun getWorkspaceDir(): File {
        val dir = File(context.filesDir, "nexus_workspace")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun listWorkspaceFiles(): List<WorkspaceFile> = withContext(Dispatchers.IO) {
        getWorkspaceDir().listFiles()
            ?.filter { it.isFile }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                WorkspaceFile(
                    name = it.name,
                    path = it.absolutePath,
                    sizeBytes = it.length(),
                    lastModified = it.lastModified()
                )
            } ?: emptyList()
    }

    suspend fun saveTextToWorkspace(fileName: String, content: String): File = withContext(Dispatchers.IO) {
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(getWorkspaceDir(), safeName)
        file.writeText(content)
        file
    }

    suspend fun deleteWorkspaceFile(path: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(path)
        if (file.exists() && file.parentFile?.canonicalPath == getWorkspaceDir().canonicalPath) {
            file.delete()
        } else false
    }
}
