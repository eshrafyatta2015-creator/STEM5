package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stemDataStore: DataStore<Preferences> by preferencesDataStore(name = "stem_book_progress")

data class BookProgressState(
    val currentPage: Int = 1,
    val bookmarkedPages: Set<Int> = emptySet(),
    val completedActivities: Set<String> = emptySet(),
    val masteredQuestions: Set<String> = emptySet()
)

class ProgressDataStore(private val context: Context) {

    private object Keys {
        val CURRENT_PAGE = intPreferencesKey("current_page")
        val BOOKMARKED_PAGES = stringSetPreferencesKey("bookmarked_pages")
        val COMPLETED_ACTIVITIES = stringSetPreferencesKey("completed_activities")
        val MASTERED_QUESTIONS = stringSetPreferencesKey("mastered_questions")
    }

    val progressFlow: Flow<BookProgressState> = context.stemDataStore.data.map { prefs ->
        BookProgressState(
            currentPage = prefs[Keys.CURRENT_PAGE] ?: 1,
            bookmarkedPages = prefs[Keys.BOOKMARKED_PAGES]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
            completedActivities = prefs[Keys.COMPLETED_ACTIVITIES] ?: emptySet(),
            masteredQuestions = prefs[Keys.MASTERED_QUESTIONS] ?: emptySet()
        )
    }

    suspend fun setCurrentPage(page: Int) {
        context.stemDataStore.edit { prefs ->
            prefs[Keys.CURRENT_PAGE] = page
        }
    }

    suspend fun toggleBookmark(page: Int) {
        context.stemDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_PAGES]?.toMutableSet() ?: mutableSetOf()
            val key = page.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            prefs[Keys.BOOKMARKED_PAGES] = current
        }
    }

    suspend fun toggleActivityCompleted(activityId: String) {
        context.stemDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_ACTIVITIES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(activityId)) current.remove(activityId) else current.add(activityId)
            prefs[Keys.COMPLETED_ACTIVITIES] = current
        }
    }

    suspend fun markActivityCompleted(activityId: String) {
        context.stemDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_ACTIVITIES]?.toMutableSet() ?: mutableSetOf()
            current.add(activityId)
            prefs[Keys.COMPLETED_ACTIVITIES] = current
        }
    }

    suspend fun toggleQuestionMastered(questionId: String) {
        context.stemDataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_QUESTIONS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(questionId)) current.remove(questionId) else current.add(questionId)
            prefs[Keys.MASTERED_QUESTIONS] = current
        }
    }
}
