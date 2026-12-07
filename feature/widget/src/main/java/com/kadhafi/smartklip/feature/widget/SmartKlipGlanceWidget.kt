package com.kadhafi.smartklip.feature.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.kadhafi.smartklip.core.database.dao.BookmarkBackupDao
import com.kadhafi.smartklip.core.database.entity.toDomain
import com.kadhafi.smartklip.core.model.Bookmark
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

private const val WIDGET_MAX_ITEMS = 4
private val WarmCanvas = Color(0xFFF4F3F0)
private val CardWhite = Color(0xFFFFFFFF)
private val ObsidianInk = Color(0xFF111111)
private val WarmTaupe = Color(0xFF76736E)

/**
 * Hilt entry point allowing [SmartKlipGlanceWidget] to read recent bookmarks from Room.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun bookmarkBackupDao(): BookmarkBackupDao
}

/**
 * Jetpack Glance Home Screen Widget displaying recent favorite/active klips.
 */
class SmartKlipGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val dao =
            EntryPointAccessors
                .fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
                .bookmarkBackupDao()
        val recentKlips = dao.getRecentActive(WIDGET_MAX_ITEMS).map { it.toDomain() }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)

        provideContent {
            WidgetContent(
                bookmarks = recentKlips,
                launchIntent = launchIntent,
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun WidgetContent(
    bookmarks: List<Bookmark>,
    launchIntent: Intent?,
) {
    val rootModifier =
        if (launchIntent != null) {
            GlanceModifier
                .fillMaxSize()
                .background(WarmCanvas)
                .cornerRadius(22.dp)
                .clickable(actionStartActivity(launchIntent))
                .padding(14.dp)
        } else {
            GlanceModifier
                .fillMaxSize()
                .background(WarmCanvas)
                .cornerRadius(22.dp)
                .padding(14.dp)
        }

    Column(modifier = rootModifier) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Smart Klip",
                style =
                    TextStyle(
                        color = ColorProvider(ObsidianInk),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
        }
        Spacer(modifier = GlanceModifier.height(10.dp))
        if (bookmarks.isEmpty()) {
            Text(
                text = "No klips saved yet. Share any link to get started.",
                style = TextStyle(color = ColorProvider(WarmTaupe), fontSize = 12.sp),
            )
        } else {
            bookmarks.forEach { bookmark ->
                WidgetBookmarkRow(bookmark = bookmark)
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun WidgetBookmarkRow(bookmark: Bookmark) {
    Column(
        modifier =
            GlanceModifier
                .fillMaxWidth()
                .background(CardWhite)
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = bookmark.title,
            style =
                TextStyle(
                    color = ColorProvider(ObsidianInk),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
            maxLines = 1,
        )
        Text(
            text = bookmark.domain,
            style = TextStyle(color = ColorProvider(WarmTaupe), fontSize = 11.sp),
            maxLines = 1,
        )
    }
}

/**
 * Broadcast receiver hosting [SmartKlipGlanceWidget].
 */
class SmartKlipWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmartKlipGlanceWidget()
}
