package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccountType
import com.example.data.Post
import com.example.data.UserProfile
import com.example.util.LocalHavenHaptics
import com.example.util.MentionUtils
import com.example.util.formatRelativeTime

object ProfileQrMatrixHelper {
    fun generateMatrix(seed: String, size: Int = 21): List<List<Boolean>> {
        val clean = seed.trim().lowercase().ifEmpty { "haven" }
        var state = 0x9E3779B97F4A7C15UL
        for (ch in clean) {
            state = state xor ch.code.toULong()
            state *= 0xBF58476D1CE4E5B9UL
            state = state xor (state shr 27)
        }
        val grid = MutableList(size) { MutableList(size) { false } }

        fun stampFinder(topRow: Int, leftCol: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val onBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val inCenter = r in 2..4 && c in 2..4
                    grid[topRow + r][leftCol + c] = onBorder || inCenter
                }
            }
        }

        if (size >= 17) {
            stampFinder(0, 0)
            stampFinder(0, size - 7)
            stampFinder(size - 7, 0)
        }

        for (r in 0 until size) {
            for (c in 0 until size) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= size - 8
                val inBottomLeft = r >= size - 8 && c < 8
                if (inTopLeft || inTopRight || inBottomLeft) continue

                if (r == 6 || c == 6) {
                    grid[r][c] = (r + c) % 2 == 0
                } else {
                    state = state xor ((r.toULong() * 31UL) + c.toULong())
                    state *= 0x94D049BB133111EBUL
                    state = state xor (state shr 31)
                    grid[r][c] = (state and 1UL) == 1UL
                }
            }
        }
        return grid
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostInsightsDialog(
    post: Post,
    onDismiss: () -> Unit
) {
    val images = remember(post.id, post.imageBase64, post.imagesBase64) { post.allImages() }
    val hashtags = remember(post.caption) { MentionUtils.extractHashtags(post.caption) }
    val mentions = remember(post.caption) { MentionUtils.extractMentionedAliases(post.caption) }
    val totalEngagement = post.reactionCount + post.commentCount + post.totalPollVotes()
    val formatLabel = buildString {
        when {
            post.isClip() -> append("Reel Clip")
            images.size > 1 -> append("Carousel · ${images.size} photos")
            images.size == 1 -> append("Photo moment")
            else -> append("Text moment")
        }
        if (!post.musicLabel.isNullOrBlank()) append(" · ${post.musicLabel}")
        if (post.audioDurationSec != null) append(" · Audio ${post.audioDurationSec}s")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoGraph,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Moment insights") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "${post.parsedCircle().label} · Shared ${formatRelativeTime(post.createdAt)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InsightMetricTile(
                        label = "Reactions",
                        value = "${post.reactionCount}",
                        icon = Icons.Rounded.Favorite,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricTile(
                        label = "Replies",
                        value = "${post.commentCount}",
                        icon = Icons.Rounded.Forum,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricTile(
                        label = "Interactions",
                        value = "$totalEngagement",
                        icon = Icons.Rounded.AutoGraph,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Format & reach signals",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formatLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (post.pinned) {
                                InsightChipLabel("Pinned on profile")
                            }
                            if (post.archived) {
                                InsightChipLabel("Archived")
                            }
                            if (!post.collaboratorAlias.isNullOrBlank()) {
                                InsightChipLabel("Collab @${post.collaboratorAlias}")
                            }
                            if (!post.productTagTitle.isNullOrBlank()) {
                                InsightChipLabel("Product: ${post.productTagTitle}")
                            }
                            if (hashtags.isNotEmpty()) {
                                InsightChipLabel("${hashtags.size} #tags")
                            }
                            if (mentions.isNotEmpty()) {
                                InsightChipLabel("${mentions.size} @mentions")
                            }
                        }
                    }
                }

                if (post.hasPoll()) {
                    val totalVotes = post.totalPollVotes()
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Poll breakdown · $totalVotes total votes",
                                style = MaterialTheme.typography.labelLarge
                            )
                            post.pollOptions.forEachIndexed { idx, option ->
                                val votes = post.pollVotes[idx.toString()] ?: 0L
                                val ratio = if (totalVotes > 0L) votes.toFloat() / totalVotes.toFloat() else 0f
                                val pct = if (totalVotes > 0L) ((votes * 100L) / totalVotes).toInt() else 0
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$votes ($pct%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(MaterialTheme.shapes.extraSmall)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_post_insights_button")
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun InsightMetricTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InsightChipLabel(text: String) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ProfileIdentityCardDialog(
    profile: UserProfile,
    followersCount: Int,
    onCopyAlias: () -> Unit,
    onShareProfile: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHavenHaptics.current
    val matrix = remember(profile.uid, profile.alias) {
        ProfileQrMatrixHelper.generateMatrix("haven:@${profile.alias}:${profile.uid}")
    }
    val cellColor = MaterialTheme.colorScheme.onSurface
    val cardBg = MaterialTheme.colorScheme.surface

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.QrCode2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("haven Identity Card") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        AvatarBadge(
                            alias = profile.alias,
                            avatarBase64 = profile.avatarBase64,
                            size = 56.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "@${profile.alias}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val subtitle = listOfNotNull(
                                profile.displayName.takeIf { it.isNotBlank() && !it.equals(profile.alias, ignoreCase = true) },
                                profile.parsedAccountType().takeIf { it != AccountType.PERSONAL }?.label,
                                "$followersCount followers"
                            ).joinToString(" · ")
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = cardBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .size(136.dp)
                                    .testTag("profile_qr_canvas")
                            ) {
                                val count = matrix.size
                                val step = size.width / count.toFloat()
                                val radius = step * 0.22f
                                for (r in 0 until count) {
                                    for (c in 0 until count) {
                                        if (matrix[r][c]) {
                                            drawRoundRect(
                                                color = cellColor,
                                                topLeft = Offset(c * step + 0.4f, r * step + 0.4f),
                                                size = Size((step - 0.8f).coerceAtLeast(1f), (step - 0.8f).coerceAtLeast(1f)),
                                                cornerRadius = CornerRadius(radius, radius)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (profile.bio.isNotBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.confirm()
                            onCopyAlias()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_profile_handle_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy @")
                    }
                    Button(
                        onClick = {
                            haptics.tap()
                            onShareProfile()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_profile_card_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun WellbeingBreakDialog(
    usedDurationText: String,
    limitMinutes: Int,
    onSnooze15Min: () -> Unit,
    onDismissForToday: () -> Unit,
    onOpenTimeSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onSnooze15Min,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Spa,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Time for a mindful pause") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "You've spent $usedDurationText on haven today, reaching your ${limitMinutes}m daily reminder.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HourglassBottom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Take a stretch, step outside, or continue quietly when ready.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = onOpenTimeSettings,
                    modifier = Modifier.testTag("break_manage_limit_button")
                ) {
                    Text("Adjust reminder settings")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSnooze15Min,
                modifier = Modifier.testTag("break_snooze_button")
            ) {
                Text("Snooze 15m")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissForToday,
                modifier = Modifier.testTag("break_dismiss_today_button")
            ) {
                Text("Dismiss today")
            }
        }
    )
}
