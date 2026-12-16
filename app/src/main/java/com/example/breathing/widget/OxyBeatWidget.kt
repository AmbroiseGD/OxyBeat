package com.example.breathing.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.action.clickable
import com.example.breathing.MainActivity
import com.example.breathing.R

class OxyBeatWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            OxyBeatWidgetContent()
        }
    }

    @Composable
    private fun OxyBeatWidgetContent() {
        val actionKey = ActionParameters.Key<String>("action")
        val bgColor = Color(0xFF0F172A)
        val accentColor = Color(0xFF38BDF8)
        
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    provider = ImageProvider(R.drawable.logo_clean),
                    contentDescription = null,
                    modifier = GlanceModifier.size(20.dp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "OxyBeat",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(12.dp))

            Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                WidgetButton(
                    text = "BOX",
                    color = accentColor,
                    onClick = actionStartActivity<MainActivity>(actionParametersOf(actionKey to "action_box"))
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                WidgetButton(
                    text = "RESONANCE",
                    color = accentColor,
                    onClick = actionStartActivity<MainActivity>(actionParametersOf(actionKey to "action_sync"))
                )
            }
        }
    }

    @Composable
    private fun WidgetButton(text: String, color: Color, onClick: androidx.glance.action.Action) {
        Box(
            modifier = GlanceModifier
                .background(color.copy(alpha = 0.15f))
                .cornerRadius(8.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clickable(onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = TextStyle(
                    color = ColorProvider(color),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
