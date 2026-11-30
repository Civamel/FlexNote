package com.civamel.flexnote

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.civamel.flexnote.data.FlexNoteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FlexNoteWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        refresh(context, manager, appWidgetIds)
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, FlexNoteWidgetProvider::class.java)
            refresh(context, manager, manager.getAppWidgetIds(component))
        }

        private fun refresh(context: Context, manager: AppWidgetManager, ids: IntArray) {
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                val notes = runCatching {
                    FlexNoteDatabase.getInstance(context).noteDao().getAll()
                        .filter { !it.isDeleted && !it.isArchived }
                        .sortedWith(compareByDescending<com.civamel.flexnote.data.NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt })
                        .take(3)
                }.getOrDefault(emptyList())

                ids.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_flex_note)
                    views.setTextViewText(R.id.widget_title, "Flex Note")
                    if (notes.isEmpty()) {
                        views.setTextViewText(R.id.widget_note_one, "Belum ada catatan")
                        views.setTextViewText(R.id.widget_note_two, "Ketuk untuk mulai menulis")
                        views.setTextViewText(R.id.widget_note_three, "")
                    } else {
                        val first = notes[0]
                        views.setTextViewText(R.id.widget_note_one, first.title.ifBlank { "Catatan tanpa judul" })
                        views.setTextViewText(R.id.widget_note_two, first.body.replace('\n', ' ').ifBlank { "Tidak ada isi catatan" }.take(90))
                        views.setTextViewText(
                            R.id.widget_note_three,
                            if (notes.size > 1) "+ ${notes.size - 1} catatan lainnya" else "Ketuk untuk membuka"
                        )
                    }
                    val intent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val pending = PendingIntent.getActivity(
                        context, widgetId, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_root, pending)
                    manager.updateAppWidget(widgetId, views)
                }
            }
        }
    }
}
