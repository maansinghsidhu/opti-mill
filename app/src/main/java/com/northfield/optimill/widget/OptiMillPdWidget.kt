package com.northfield.optimill.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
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
import androidx.room.Room
import com.northfield.optimill.MainActivity
import com.northfield.optimill.R
import com.northfield.optimill.data.local.OpticalDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class WidgetPdSnapshot(
    val profileName: String,
    val farPdMm: Double,
    val nearPdMm: Double,
    val odMonoMm: Double,
    val osMonoMm: Double,
    val frameCode: String,
)

class OptiMillPdWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                WidgetCardContent(context = context, snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetPdSnapshot =
        withContext(Dispatchers.IO) {
            runCatching {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    OpticalDatabase::class.java,
                    "optimill.db",
                ).build()
                try {
                    val profile = db.opticalDao().getAllProfiles().firstOrNull()
                    if (profile != null) {
                        WidgetPdSnapshot(
                            profileName = profile.displayName,
                            farPdMm = profile.farPdMm,
                            nearPdMm = profile.nearPdMm,
                            odMonoMm = profile.odMonoPdMm,
                            osMonoMm = profile.osMonoPdMm,
                            frameCode = String.format(
                                Locale.US,
                                "%.0f-%.0f-%.0f",
                                profile.lensWidthMm,
                                profile.bridgeMm,
                                profile.templeMm,
                            ),
                        )
                    } else {
                        defaultSnapshot(context)
                    }
                } finally {
                    db.close()
                }
            }.getOrElse { defaultSnapshot(context) }
        }

    private fun defaultSnapshot(context: Context) = WidgetPdSnapshot(
        profileName = context.getString(R.string.default_profile_name),
        farPdMm = 63.0,
        nearPdMm = 59.0,
        odMonoMm = 31.5,
        osMonoMm = 31.5,
        frameCode = "52-18-140",
    )
}

@Composable
private fun WidgetCardContent(
    context: Context,
    snapshot: WidgetPdSnapshot,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = snapshot.profileName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = String.format(
                Locale.US,
                "%s %.1f mm · %s %.1f mm",
                context.getString(R.string.label_far_pd_short),
                snapshot.farPdMm,
                context.getString(R.string.label_near_pd_short),
                snapshot.nearPdMm,
            ),
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = String.format(
                Locale.US,
                "OD %.1f | OS %.1f · %s",
                snapshot.odMonoMm,
                snapshot.osMonoMm,
                snapshot.frameCode,
            ),
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 12.sp,
            ),
        )
    }
}

class OptiMillPdWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OptiMillPdWidget()
}
