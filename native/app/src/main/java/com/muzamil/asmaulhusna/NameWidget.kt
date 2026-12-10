package com.muzamil.asmaulhusna

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.core.content.res.ResourcesCompat
import kotlin.math.ceil
import com.muzamil.asmaulhusna.data.Settings
import com.muzamil.asmaulhusna.data.nameOfTheDay

/**
 * Home screen widget: the Name of the day (Arabic, transliteration, meaning), in the
 * app's hero colours, light or dark with the phone. Tapping it opens that Name. It turns
 * to the next Name at midnight (Daily). Plain RemoteViews: no Glance library.
 */
class NameWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        Settings.load(context)
        ids.forEach { update(context, manager, it) }
        Daily.schedule(context)
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        update(context, manager, id)
    }

    override fun onEnabled(context: Context) {
        Settings.load(context)
        Analytics.init(context)
        Analytics.log("widget_added")
        Daily.schedule(context)
    }

    override fun onDisabled(context: Context) {
        Settings.load(context)
        Daily.schedule(context)
    }

    companion object {
        fun ids(context: Context): IntArray =
            AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, NameWidget::class.java))

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            ids(context).forEach { update(context, manager, it) }
        }

        private fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val n = nameOfTheDay()
            // Below about 3 cells wide there is room for the Arabic and transliteration only.
            val wide = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) >= 200
            val views = RemoteViews(context.packageName, R.layout.widget_name).apply {
                setImageViewBitmap(R.id.widget_label, line(context, "NAME OF THE DAY · ${n.number}", R.font.google_sans_bold, 11f, .1f))
                setImageViewBitmap(R.id.widget_arabic, line(context, n.arabic, R.font.harmattan, 64f))
                setContentDescription(R.id.widget_arabic, "Name of the day ${n.number}: ${n.transliteration}, ${n.english}")
                setImageViewBitmap(R.id.widget_transliteration, line(context, n.transliteration, R.font.google_sans_bold, 16f))
                setImageViewBitmap(R.id.widget_english, line(context, n.english, R.font.google_sans_regular, 13f))
                setViewVisibility(R.id.widget_english, if (wide) android.view.View.VISIBLE else android.view.View.GONE)
                setOnClickPendingIntent(R.id.widget_root, Daily.openName(context, n.number, "widget"))
            }
            manager.updateAppWidget(id, views)
        }

        /**
         * One line of text in white, in the app's [font] at [sp], as a picture the layout
         * tints. Launchers don't load an app's fonts in widgets, so text is drawn here.
         */
        private fun line(context: Context, text: String, font: Int, sp: Float, spacing: Float = 0f): Bitmap {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = ResourcesCompat.getFont(context, font)
                textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, context.resources.displayMetrics)
                letterSpacing = spacing
                color = Color.WHITE
            }
            val m = paint.fontMetrics
            val w = ceil(paint.measureText(text)).toInt().coerceAtLeast(1)
            val h = ceil(m.descent - m.ascent).toInt().coerceAtLeast(1)
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                Canvas(it).drawText(text, 0f, -m.ascent, paint)
            }
        }
    }
}
