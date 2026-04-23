package bo.bordadoxdanny.app.features.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.bordadoxdanny.app.features.orders.domain.Order
import bo.bordadoxdanny.app.features.orders.domain.GetOrdersUseCase
import bo.bordadoxdanny.app.features.orders.domain.OrderRepository
import bo.bordadoxdanny.app.features.orders.data.DraftOrderDao
import bo.bordadoxdanny.app.features.orders.data.DraftOrderEntity
import bo.bordadoxdanny.app.firebase.FirebaseManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.minutes

class OrdersViewModel(
    private val getOrdersUseCase: GetOrdersUseCase,
    private val repository: OrderRepository,
    private val draftDao: DraftOrderDao,
    private val firebaseManager: FirebaseManager
) : ViewModel() {

    val orders: StateFlow<List<Order>> = getOrdersUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Form state
    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _amount = MutableStateFlow("")
    val amount = _amount.asStateFlow()

    private var autoSaveJob: Job? = null

    init {
        loadDraft()
        startAutoSaveTimer()
    }

    private fun loadDraft() {
        viewModelScope.launch {
            val draft = draftDao.getDraft().firstOrNull()
            draft?.let {
                _description.value = it.description
                _amount.value = it.amount
            }
        }
    }

    fun onDescriptionChange(value: String) {
        _description.value = value
    }

    fun onAmountChange(value: String) {
        _amount.value = value
    }

    private fun startAutoSaveTimer() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            while (true) {
                delay(15.minutes) // Changed from 30 seconds to 15 minutes
                saveToRoomDraft()
            }
        }
    }

    private suspend fun saveToRoomDraft() {
        if (_description.value.isNotBlank() || _amount.value.isNotBlank()) {
            draftDao.saveDraft(
                DraftOrderEntity(
                    description = _description.value,
                    amount = _amount.value,
                    lastUpdated = Clock.System.now().toEpochMilliseconds()
                )
            )
            println("Draft saved to Room automatically")
        }
    }

    fun submitOrder() {
        viewModelScope.launch {
            val orderDescription = _description.value
            val orderAmount = _amount.value.toDoubleOrNull() ?: 0.0
            val timestamp = Clock.System.now().toEpochMilliseconds()

            val newOrder = Order(
                description = orderDescription,
                amount = orderAmount,
                date = timestamp
            )

            // 1. Save to Room (Permanent)
            repository.saveOrder(newOrder)

            // 2. Clear Draft
            draftDao.clearDraft()
            _description.value = ""
            _amount.value = ""

            // 3. Sync with Firebase Realtime Database
            val firebaseResult = firebaseManager.saveData("orders/$timestamp", newOrder)
            if (firebaseResult.isSuccess) {
                println("Order synced to Firebase")
            } else {
                println("Firebase sync failed: ${firebaseResult.exceptionOrNull()?.message}")
            }
        }
    }
}
