package ir.pooyadev.isoproccessor.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.imohsenb.ISO8583.builders.ISOMessageBuilder
import com.imohsenb.ISO8583.entities.ISOMessage
import com.imohsenb.ISO8583.enums.FIELDS
import com.imohsenb.ISO8583.enums.MESSAGE_FUNCTION
import com.imohsenb.ISO8583.enums.MESSAGE_ORIGIN
import com.imohsenb.ISO8583.enums.VERSION
import ir.pooyadev.isoproccessor.data.db.MessageHistoryDao
import ir.pooyadev.isoproccessor.data.db.MessageHistoryEntity
import ir.pooyadev.isoproccessor.data.model.ModelStanSettings
import ir.pooyadev.isoproccessor.model.ModelIsoField
import ir.pooyadev.isoproccessor.model.ModelIsoMessage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IsoMessageRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val messageDao: MessageHistoryDao,
    private val gson: Gson,
) {
    private val STAN_SETTINGS_KEY = stringPreferencesKey("stan_settings_json")

    private suspend fun getNextStan(): String {
        val settingsJson = dataStore.data.map { preferences ->
            preferences[STAN_SETTINGS_KEY]
        }.first()
        val currentSettings = if (settingsJson.isNullOrEmpty()) {
            ModelStanSettings(stanCounter = 0)
        } else {
            gson.fromJson(settingsJson, ModelStanSettings::class.java)
        }
        val currentStan = currentSettings.stanCounter
        val nextStanValue = if (currentStan <= 0 || currentStan >= 999999) 1 else currentStan + 1
        val newSettings = currentSettings.copy(stanCounter = nextStanValue)
        val newSettingsJson = gson.toJson(newSettings)
        dataStore.edit { preferences ->
            preferences[STAN_SETTINGS_KEY] = newSettingsJson
        }
        return nextStanValue.toString()
    }

    suspend fun generateAndSaveMessage(pan: String, amount: String): ModelIsoMessage {
        val nextStan = getNextStan()
        val transmissionTime = SimpleDateFormat("MMddHHmmss", Locale.US).format(Date())

        val isoMessage: ISOMessage = ISOMessageBuilder.Packer(VERSION.V1987)
            .financial()
            .mti(MESSAGE_FUNCTION.Request, MESSAGE_ORIGIN.Acquirer)
            .processCode("000000")
            .setField(FIELDS.F2_PAN, pan)
            .setField(FIELDS.F4_AmountTransaction, amount)
            .setField(FIELDS.F7_TransmissionDataTime, transmissionTime)
            .setField(FIELDS.F11_STAN, nextStan)
            .build()

        val fullMessageString = isoMessage.toString()
        val stanPadded = nextStan.padStart(6, '0')
        val formattedAmount = amount.padStart(12, '0')

        val fields = listOf(
            ModelIsoField(2, "Primary Account Number (PAN)", pan),
            ModelIsoField(4, "Amount, Transaction", formattedAmount),
            ModelIsoField(7, "Transmission Date & Time", transmissionTime),
            ModelIsoField(11, "System Trace Audit Number (STAN)", stanPadded)
        )

        val message = ModelIsoMessage(fields, fullMessageString)

        val entity = MessageHistoryEntity(
            fullMessage = message.fullMessage,
            pan = pan,
            amount = formattedAmount,
            dateTime = transmissionTime,
            stan = stanPadded
        )
        messageDao.insertMessage(entity)

        return message
    }
}
