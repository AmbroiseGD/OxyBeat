package com.example.breathing.wear

import android.content.ComponentName
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.ModifiersBuilders.*
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.protolayout.material.CircularProgressIndicator
import com.example.breathing.wear.data.WatchPreferenceManager
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.Futures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class OxyTileService : TileService() {

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<TileBuilders.Tile> {
        val watchPrefs = WatchPreferenceManager(this)
        val metrics = runBlocking {
            val score = watchPrefs.oxyScore.first()
            score
        }
        val oxyScore = metrics
        
        val content = PrimaryLayout.Builder(requestParams.deviceConfiguration)
            .setResponsiveContentInsetEnabled(true)
            .setPrimaryLabelTextContent(
                Text.Builder(this, "Resilience")
                    .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                    .setColor(argb(0xFF38BDF8.toInt()))
                    .build()
            )
            .setContent(
                Box.Builder()
                    .addContent(
                        CircularProgressIndicator.Builder()
                            .setProgress(oxyScore / 100f)
                            .setCircularProgressIndicatorColors(androidx.wear.protolayout.material.ProgressIndicatorColors(argb(0xFF34D399.toInt()), argb(0xFF1E293B.toInt())))
                            .build()
                    )
                    .addContent(
                        Text.Builder(this, oxyScore.toInt().toString())
                            .setTypography(Typography.TYPOGRAPHY_DISPLAY1)
                            .build()
                    )
                    .build()
            )
            .setSecondaryLabelTextContent(
                Text.Builder(this, "TAP TO OPEN")
                    .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                    .build()
            )
            .build()

        val root = Box.Builder()
            .addContent(content)
            .setModifiers(
                Modifiers.Builder()
                    .setClickable(
                        Clickable.Builder()
                            .setId("launch_app")
                            .setOnClick(ActionBuilders.launchAction(ComponentName(this, MainActivity::class.java.name)))
                            .build()
                    )
                    .build()
            )
            .build()

        return Futures.immediateFuture(
            TileBuilders.Tile.Builder()
                .setResourcesVersion("1")
                .setTileTimeline(
                    TimelineBuilders.Timeline.Builder()
                        .addTimelineEntry(
                            TimelineBuilders.TimelineEntry.Builder()
                                .setLayout(
                                    LayoutElementBuilders.Layout.Builder()
                                        .setRoot(root)
                                        .build()
                                )
                                .build()
                        )
                        .build()
                )
                .build()
        )
    }

    override fun onTileResourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ListenableFuture<ResourceBuilders.Resources> {
        return Futures.immediateFuture(
            ResourceBuilders.Resources.Builder()
                .setVersion("1")
                .build()
        )
    }
}
