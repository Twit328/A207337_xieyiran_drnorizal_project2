package com.example.a207337_xieyiran_drnorizal_project1

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// 社区云端单词模型 (Firestore)
data class CommunityWord(
    val id: String = "",
    val word: String = "",
    val meaning: String = "",
    val author: String = "",
    val likes: Int = 0
)

// UI 状态
data class LanguageData(
    val studentName: String = "Mia",
    val matricNumber: String = "A207337",
    val rank: String = "Novice",
    val wordInput: String = "",
    val noteInput: String = "",
    val resultMessage: String = "",
    val lessonProgress: Float = 0.65f,
    // API 查词状态
    val searchQuery: String = "",
    val isLoadingApi: Boolean = false,
    val apiError: String? = null,
    val apiResult: DictionaryEntry? = null,
    // Cloud 社区状态
    val communityWords: List<CommunityWord> = emptyList(),
    val cloudStatusMessage: String = ""
)

class LanguageViewModel(application: Application) : AndroidViewModel(application) {
    private val wordDao = AppDatabase.getDatabase(application).wordDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val communityRef = firestore.collection("community_words")

    var languageData by mutableStateOf(LanguageData())
        private set

    // 1. Room 实时数据流：App 重启后数据依然保留
    val learnedWords: StateFlow<List<WordEntity>> = wordDao.getAllWords()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        listenToCommunityWords()
    }

    // --- 练习页输入与 Room CRUD ---
    fun updateWordInput(value: String) {
        val filteredValue = value.filter { it in 'a'..'z' || it in 'A'..'Z' }
        languageData = languageData.copy(wordInput = filteredValue)
    }

    fun updateNoteInput(value: String) {
        languageData = languageData.copy(noteInput = value)
    }

    fun submitWord() {
        val word = languageData.wordInput.trim()
        val note = languageData.noteInput.trim().ifBlank { "Logged from Practice" }

        if (word.isBlank()) {
            languageData = languageData.copy(resultMessage = "Please enter a word first.")
            return
        }

        viewModelScope.launch {
            wordDao.insertWord(WordEntity(word = word, meaning = note))
            languageData = languageData.copy(
                resultMessage = "Saved '$word' to Room Database!",
                wordInput = "",
                noteInput = "",
                lessonProgress = (languageData.lessonProgress + 0.05f).coerceAtMost(1f)
            )
        }
    }

    fun toggleMastered(item: WordEntity) {
        viewModelScope.launch {
            wordDao.updateWord(item.copy(isMastered = !item.isMastered))
        }
    }

    fun deleteWord(item: WordEntity) {
        viewModelScope.launch {
            wordDao.deleteWord(item)
        }
    }

    fun resumeLesson() {
        languageData = languageData.copy(
            resultMessage = "Continue learning Spanish!",
            lessonProgress = (languageData.lessonProgress + 0.10f).coerceAtMost(1f)
        )
    }

    fun resetProgress() {
        languageData = languageData.copy(
            lessonProgress = 0.65f,
            resultMessage = ""
        )
    }

    // --- 2. Retrofit 网络 API 查词 ---
    fun updateSearchQuery(query: String) {
        languageData = languageData.copy(searchQuery = query)
    }

    fun lookupWordOnline() {
        val query = languageData.searchQuery.trim()
        if (query.isBlank()) {
            languageData = languageData.copy(apiError = "Please enter an English word to search.")
            return
        }

        viewModelScope.launch {
            languageData = languageData.copy(isLoadingApi = true, apiError = null, apiResult = null)
            try {
                val response = RetrofitClient.api.getWordDefinition(query)
                languageData = languageData.copy(
                    isLoadingApi = false,
                    apiResult = response.firstOrNull()
                )
            } catch (e: Exception) {
                languageData = languageData.copy(
                    isLoadingApi = false,
                    apiError = "Word not found or network error. Try words like 'education' or 'book'."
                )
            }
        }
    }

    fun saveApiWordToRoom() {
        val entry = languageData.apiResult ?: return
        val firstDef = entry.meanings.firstOrNull()?.definitions?.firstOrNull()?.definition
            ?: "Looked up via Dictionary API"
        viewModelScope.launch {
            wordDao.insertWord(WordEntity(word = entry.word, meaning = firstDef))
            languageData = languageData.copy(
                resultMessage = "Saved '${entry.word}' from API to Room!"
            )
        }
    }

    // --- 3. Firebase Firestore 云端社区 ---
    private fun listenToCommunityWords() {
        communityRef.orderBy("likes", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    languageData = languageData.copy(
                        cloudStatusMessage = "Cloud sync error: ${error.localizedMessage}"
                    )
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.map { doc ->
                        CommunityWord(
                            id = doc.id,
                            word = doc.getString("word") ?: "",
                            meaning = doc.getString("meaning") ?: "",
                            author = doc.getString("author") ?: "Anonymous",
                            likes = (doc.getLong("likes") ?: 0L).toInt()
                        )
                    }
                    languageData = languageData.copy(communityWords = list)
                }
            }
    }

    fun shareWordToCloud(item: WordEntity) {
        val dataMap = hashMapOf(
            "word" to item.word,
            "meaning" to item.meaning,
            "author" to "${languageData.studentName} (${languageData.matricNumber})",
            "likes" to 1
        )
        communityRef.add(dataMap)
            .addOnSuccessListener {
                languageData = languageData.copy(
                    cloudStatusMessage = "Shared '${item.word}' to Community Cloud! ☁️"
                )
            }
            .addOnFailureListener { e ->
                languageData = languageData.copy(
                    cloudStatusMessage = "Failed to share: ${e.localizedMessage}"
                )
            }
    }

    fun likeCommunityWord(item: CommunityWord) {
        if (item.id.isBlank()) return
        communityRef.document(item.id)
            .update("likes", item.likes + 1)
    }
}