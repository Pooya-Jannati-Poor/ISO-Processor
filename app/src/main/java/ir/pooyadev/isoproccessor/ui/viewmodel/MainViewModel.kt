package ir.pooyadev.isoproccessor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.pooyadev.isoproccessor.model.ModelIsoMessage
import ir.pooyadev.isoproccessor.repository.IsoMessageRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val repository: IsoMessageRepository
) : AndroidViewModel(application) {

    private val _isoMessage = MutableLiveData<ModelIsoMessage>()
    val isoMessage: LiveData<ModelIsoMessage> = _isoMessage

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun generateMessage(pan: String, amount: String) {
        if (pan.length != 16 || !pan.all { it.isDigit() }) {
            _error.value = "شماره کارت باید 16 رقم و فقط شامل اعداد باشد."
            return
        }
        if (amount.isBlank() || !amount.all { it.isDigit() }) {
            _error.value = "مبلغ نمی‌تواند خالی یا شامل حروف باشد."
            return
        }

        viewModelScope.launch {
            try {
                val result = repository.generateAndSaveMessage(pan, amount)
                _isoMessage.postValue(result)
            } catch (e: Exception) {
                _error.postValue("خطا در ساخت پیام: ${e.message}")
            }
        }
    }

}