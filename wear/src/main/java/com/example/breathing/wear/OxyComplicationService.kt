package com.example.breathing.wear

import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import com.example.breathing.wear.data.WatchPreferenceManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class OxyComplicationService : ComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("85").build(),
                contentDescription = PlainComplicationText.Builder("Resilience Score").build()
            ).build()
            else -> null
        }
    }

    override fun onComplicationRequest(request: ComplicationRequest, listener: ComplicationRequestListener) {
        val watchPrefs = WatchPreferenceManager(this)
        val oxyScore = runBlocking { watchPrefs.oxyScore.first() }
        val value = oxyScore.toInt().toString()
        
        val data = when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(value).build(),
                contentDescription = PlainComplicationText.Builder("OxyScore").build()
            ).build()
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("Resilience: $value").build(),
                contentDescription = PlainComplicationText.Builder("OxyScore").build()
            ).build()
            else -> null
        }
        listener.onComplicationData(data)
    }
}
