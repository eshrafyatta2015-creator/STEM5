package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookPdfEngine
import com.example.data.BookProgressState
import com.example.data.ProgressDataStore
import com.example.data.StemBookCatalog
import com.example.model.StemActivity
import com.example.model.SubjectCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StemBookViewModel(application: Application) : AndroidViewModel(application) {

    private val pdfEngine = BookPdfEngine(application)
    private val progressDataStore = ProgressDataStore(application)

    val progressState: StateFlow<BookProgressState> = progressDataStore.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BookProgressState()
        )

    private val _totalPages = MutableStateFlow(StemBookCatalog.TOTAL_PAGES)
    val totalPages: StateFlow<Int> = _totalPages.asStateFlow()

    private val _selectedSubject = MutableStateFlow<SubjectCategory?>(null)
    val selectedSubject: StateFlow<SubjectCategory?> = _selectedSubject.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _requestedPageNavigation = MutableStateFlow<Int?>(null)
    val requestedPageNavigation: StateFlow<Int?> = _requestedPageNavigation.asStateFlow()

    init {
        viewModelScope.launch {
            val count = pdfEngine.ensureInitialized()
            if (count > 0) _totalPages.value = count
        }
    }

    suspend fun renderPageBitmap(pageOneBased: Int, widthPx: Int = 1200): Bitmap? {
        return pdfEngine.renderPage(pageOneBased - 1, widthPx)
    }

    fun onPageChanged(pageOneBased: Int) {
        viewModelScope.launch {
            progressDataStore.setCurrentPage(pageOneBased)
        }
    }

    fun requestJumpToPage(pageOneBased: Int) {
        val clamped = pageOneBased.coerceIn(1, _totalPages.value)
        _requestedPageNavigation.value = clamped
        viewModelScope.launch {
            progressDataStore.setCurrentPage(clamped)
        }
    }

    fun clearPageNavigationRequest() {
        _requestedPageNavigation.value = null
    }

    fun toggleBookmark(pageOneBased: Int) {
        viewModelScope.launch {
            progressDataStore.toggleBookmark(pageOneBased)
        }
    }

    fun toggleActivityCompleted(activityId: String) {
        viewModelScope.launch {
            progressDataStore.toggleActivityCompleted(activityId)
        }
    }

    fun markActivityCompleted(activityId: String) {
        viewModelScope.launch {
            progressDataStore.markActivityCompleted(activityId)
        }
    }

    fun toggleQuestionMastered(questionId: String) {
        viewModelScope.launch {
            progressDataStore.toggleQuestionMastered(questionId)
        }
    }

    fun setSubjectFilter(subject: SubjectCategory?) {
        _selectedSubject.value = subject
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun activityForPage(pageOneBased: Int): StemActivity? = StemBookCatalog.findByPage(pageOneBased)

    override fun onCleared() {
        super.onCleared()
        pdfEngine.close()
    }
}
