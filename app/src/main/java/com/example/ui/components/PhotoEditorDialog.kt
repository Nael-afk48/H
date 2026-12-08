package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.PhotoAspectRatio
import com.example.util.PhotoEdits
import com.example.util.PhotoFilter
import com.example.util.StickerPosition
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoEditorDialog(
    bitmap: Bitmap,
    initialEdits: PhotoEdits,
    onDismiss: () -> Unit,
    onApply: (PhotoEdits) -> Unit
) {
    var edits by remember(initialEdits) { mutableStateOf(initialEdits) }

    val combinedPreviewColorFilter = remember(
        edits.filter,
        edits.brightness,
        edits.contrast,
        edits.saturation
    ) {
        val cm = ColorMatrix()
        cm.setToSaturation(edits.saturation.coerceIn(0f, 2f))
        val c = edits.contrast.coerceIn(0.5f, 1.8f)
        val b = edits.brightness.coerceIn(-0.4f, 0.4f) * 255f
        val t = (1f - c) * 128f + b
        cm.timesAssign(
            ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, t,
                    0f, c, 0f, 0f, t,
                    0f, 0f, c, 0f, t,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        edits.filter.colorMatrixValues()?.let { vals ->
            cm.timesAssign(ColorMatrix(vals))
        }
        ColorFilter.colorMatrix(cm)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Studio", style = MaterialTheme.typography.titleLarge)
                TextButton(
                    onClick = { edits = PhotoEdits() },
                    modifier = Modifier.testTag("editor_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                val previewRatio = edits.aspectRatio.ratio ?: (4f / 3f)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(previewRatio.coerceIn(0.56f, 1.85f))
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Edited photo preview",
                        contentScale = ContentScale.Crop,
                        colorFilter = combinedPreviewColorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = edits.rotationDegrees.toFloat()
                            }
                    )
                    if (edits.overlayText.isNotBlank()) {
                        val stickerAlignment = when (edits.stickerPosition) {
                            StickerPosition.TOP -> Alignment.TopCenter
                            StickerPosition.CENTER -> Alignment.Center
                            StickerPosition.BOTTOM -> Alignment.BottomCenter
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(stickerAlignment)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = edits.overlayText.trim(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.inverseOnSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Crop & Rotate
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crop & Orientation", style = MaterialTheme.typography.titleSmall)
                    OutlinedButton(
                        onClick = {
                            edits = edits.copy(rotationDegrees = (edits.rotationDegrees + 90) % 360)
                        },
                        modifier = Modifier.testTag("editor_rotate_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rotate 90°")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PhotoAspectRatio.entries.forEach { ratio ->
                        FilterChip(
                            selected = edits.aspectRatio == ratio,
                            onClick = { edits = edits.copy(aspectRatio = ratio) },
                            label = { Text(ratio.label) },
                            modifier = Modifier.testTag("editor_ratio_${ratio.name}")
                        )
                    }
                }

                // Filters
                Text("Filter · ${edits.filter.label}", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PhotoFilter.entries, key = { it.name }) { filter ->
                        val selected = edits.filter == filter
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable { edits = edits.copy(filter = filter) }
                                .testTag("editor_filter_${filter.name}")
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Adjustments
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Brightness ${(edits.brightness * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = edits.brightness,
                        onValueChange = { edits = edits.copy(brightness = it) },
                        valueRange = -0.35f..0.35f,
                        modifier = Modifier.testTag("editor_brightness_slider")
                    )

                    Text(
                        text = "Contrast ${(edits.contrast * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = edits.contrast,
                        onValueChange = { edits = edits.copy(contrast = it) },
                        valueRange = 0.6f..1.6f,
                        modifier = Modifier.testTag("editor_contrast_slider")
                    )

                    Text(
                        text = "Saturation ${(edits.saturation * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = edits.saturation,
                        onValueChange = { edits = edits.copy(saturation = it) },
                        valueRange = 0f..1.8f,
                        modifier = Modifier.testTag("editor_saturation_slider")
                    )
                }

                // Text sticker overlay
                OutlinedTextField(
                    value = edits.overlayText,
                    onValueChange = { if (it.length <= 60) edits = edits.copy(overlayText = it.replace("\n", " ")) },
                    label = { Text("Text sticker overlay (optional)") },
                    placeholder = { Text("e.g. Golden hour in Kyoto") },
                    singleLine = true,
                    supportingText = { Text("${edits.overlayText.length}/60") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_sticker_input")
                )

                if (edits.overlayText.isNotBlank()) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        StickerPosition.entries.forEachIndexed { idx, pos ->
                            SegmentedButton(
                                selected = edits.stickerPosition == pos,
                                onClick = { edits = edits.copy(stickerPosition = pos) },
                                shape = SegmentedButtonDefaults.itemShape(idx, StickerPosition.entries.size),
                                modifier = Modifier.testTag("editor_sticker_pos_${pos.name}")
                            ) {
                                Text(pos.label)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(edits) },
                modifier = Modifier.testTag("editor_apply_button")
            ) {
                Text("Apply edits")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
