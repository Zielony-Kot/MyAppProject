package com.example.mypets.fakes

import android.net.Uri
import com.example.mypets.data.PetPhotoEntity
import com.example.mypets.data.ReminderEntity
import com.example.mypets.data.repository.AppSettings
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.data.repository.PetRepository
import com.example.mypets.data.repository.PhotoRepository
import com.example.mypets.data.repository.ReminderRepository
import com.example.mypets.data.repository.SettingsRepository
import com.example.mypets.data.repository.ThemeMode
import com.example.mypets.domain.Pet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

/** Podmienia Dispatchers.Main (używany przez viewModelScope) na dispatcher testowy. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

class FakeAuthRepository(
    override var currentUserId: String? = "user-1",
    override var currentUserEmail: String? = "jan@example.com"
) : AuthRepository {
    var loginCalls = 0
    var failWith: Exception? = null

    override suspend fun login(email: String, password: String) {
        loginCalls++
        failWith?.let { throw it }
    }

    override suspend fun register(email: String, password: String) {
        failWith?.let { throw it }
    }

    override fun logout() {
        currentUserId = null
    }
}

class FakePetRepository : PetRepository {
    private val data = MutableStateFlow<List<Pet>>(emptyList())
    val pets: List<Pet> get() = data.value
    var shouldFail = false

    fun seed(vararg pet: Pet) = data.update { it + pet }

    override fun observePets(ownerId: String): Flow<List<Pet>> =
        data.map { list -> list.filter { it.ownerId == ownerId } }

    override suspend fun getPet(petId: String): Pet? = data.value.firstOrNull { it.id == petId }

    override suspend fun addPet(pet: Pet): String {
        if (shouldFail) throw IOException("Błąd zapisu")
        val id = "pet-${data.value.size + 1}"
        data.update { it + pet.copy(id = id) }
        return id
    }

    override suspend fun updatePet(pet: Pet) {
        if (shouldFail) throw IOException("Błąd zapisu")
        data.update { list -> list.map { if (it.id == pet.id) pet else it } }
    }

    override suspend fun deletePet(petId: String) {
        data.update { list -> list.filterNot { it.id == petId } }
    }
}

class FakeReminderRepository : ReminderRepository {
    private val data = MutableStateFlow<List<ReminderEntity>>(emptyList())
    val reminders: List<ReminderEntity> get() = data.value

    override fun observeReminders(ownerId: String) =
        data.map { list -> list.filter { it.ownerId == ownerId } }

    override suspend fun getById(id: Long) = data.value.firstOrNull { it.id == id }

    override suspend fun save(reminder: ReminderEntity): Long {
        val id = if (reminder.id == 0L) data.value.size + 1L else reminder.id
        data.update { list -> list.filterNot { it.id == id } + reminder.copy(id = id) }
        return id
    }

    override suspend fun setDone(reminder: ReminderEntity, done: Boolean) {
        data.update { list -> list.map { if (it.id == reminder.id) it.copy(isDone = done) else it } }
    }

    override suspend fun delete(reminder: ReminderEntity) {
        data.update { list -> list.filterNot { it.id == reminder.id } }
    }

    override suspend fun deleteForPet(petId: String) {
        data.update { list -> list.filterNot { it.petId == petId } }
    }
}

class FakePhotoRepository : PhotoRepository {
    private val data = MutableStateFlow<List<PetPhotoEntity>>(emptyList())
    override fun observePhotos(petId: String, ownerId: String) =
        data.map { list -> list.filter { it.petId == petId && it.ownerId == ownerId } }

    override suspend fun addPhoto(petId: String, ownerId: String, uri: Uri) {
        data.update { it + PetPhotoEntity(it.size + 1L, petId, ownerId, "/tmp/x.jpg", 0L) }
    }

    override suspend fun deletePhoto(photo: PetPhotoEntity) = data.update { it - photo }
    override suspend fun deleteAllForPet(petId: String) = data.update { l -> l.filterNot { it.petId == petId } }
}

class FakeSettingsRepository : SettingsRepository {
    private val data = MutableStateFlow(AppSettings())
    override val settings: Flow<AppSettings> = data
    override suspend fun setThemeMode(mode: ThemeMode) = data.update { it.copy(themeMode = mode) }
    override suspend fun setRemindersEnabled(enabled: Boolean) = data.update { it.copy(remindersEnabled = enabled) }
    override suspend fun setShowTodayPopup(enabled: Boolean) = data.update { it.copy(showTodayPopup = enabled) }
}
