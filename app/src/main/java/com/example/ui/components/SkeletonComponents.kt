package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun rememberShimmerBrush(): Brush {
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlight = MaterialTheme.colorScheme.surfaceContainerLow
    val transition = rememberInfiniteTransition(label = "haven_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "haven_shimmer_offset"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(progress - 360f, progress - 360f),
        end = Offset(progress, progress)
    )
}

@Composable
fun ShimmerBlock(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun PostCardSkeleton(
    brush: Brush,
    includePhoto: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ShimmerBlock(
                    brush = brush,
                    shape = CircleShape,
                    modifier = Modifier.size(42.dp)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ShimmerBlock(
                        brush = brush,
                        modifier = Modifier
                            .fillMaxWidth(0.42f)
                            .height(14.dp)
                    )
                    ShimmerBlock(
                        brush = brush,
                        modifier = Modifier
                            .fillMaxWidth(0.28f)
                            .height(11.dp)
                    )
                }
            }

            if (includePhoto) {
                Spacer(modifier = Modifier.height(12.dp))
                ShimmerBlock(
                    brush = brush,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            ShimmerBlock(
                brush = brush,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(13.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerBlock(
                brush = brush,
                modifier = Modifier
                    .fillMaxWidth(0.64f)
                    .height(13.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShimmerBlock(
                    brush = brush,
                    shape = CircleShape,
                    modifier = Modifier
                        .width(68.dp)
                        .height(34.dp)
                )
                ShimmerBlock(
                    brush = brush,
                    shape = CircleShape,
                    modifier = Modifier
                        .width(68.dp)
                        .height(34.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                ShimmerBlock(
                    brush = brush,
                    shape = CircleShape,
                    modifier = Modifier
                        .width(44.dp)
                        .height(34.dp)
                )
            }
        }
    }
}

@Composable
fun FeedSkeletonList(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        userScrollEnabled = false,
        modifier = modifier
            .fillMaxSize()
            .testTag("feed_skeleton_loader")
    ) {
        item(key = "sk_prompt") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    ShimmerBlock(brush = brush, shape = CircleShape, modifier = Modifier.size(34.dp))
                    ShimmerBlock(
                        brush = brush,
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                    )
                    ShimmerBlock(
                        brush = brush,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
        item(key = "sk_post_1") {
            PostCardSkeleton(brush = brush, includePhoto = true)
        }
        item(key = "sk_post_2") {
            PostCardSkeleton(brush = brush, includePhoto = false)
        }
    }
}

@Composable
fun ThreadSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
        modifier = modifier
            .fillMaxSize()
            .testTag("thread_skeleton_loader")
    ) {
        item(key = "sk_thread_post") {
            PostCardSkeleton(brush = brush, includePhoto = true)
        }
        items(3, key = { "sk_comment_$it" }) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    ShimmerBlock(brush = brush, shape = CircleShape, modifier = Modifier.size(34.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ShimmerBlock(
                            brush = brush,
                            modifier = Modifier
                                .fillMaxWidth(0.38f)
                                .height(13.dp)
                        )
                        ShimmerBlock(
                            brush = brush,
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(12.dp)
                        )
                        ShimmerBlock(
                            brush = brush,
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("profile_skeleton_loader")
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                ShimmerBlock(brush = brush, shape = CircleShape, modifier = Modifier.size(84.dp))
                ShimmerBlock(brush = brush, modifier = Modifier.width(120.dp).height(18.dp))
                ShimmerBlock(brush = brush, modifier = Modifier.fillMaxWidth(0.7f).height(13.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    ShimmerBlock(brush = brush, shape = MaterialTheme.shapes.medium, modifier = Modifier.width(104.dp).height(44.dp))
                    ShimmerBlock(brush = brush, shape = MaterialTheme.shapes.medium, modifier = Modifier.width(104.dp).height(44.dp))
                }
            }
        }
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                repeat(4) {
                    ShimmerBlock(
                        brush = brush,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(3) {
                ShimmerBlock(
                    brush = brush,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                )
            }
        }
    }
}

@Composable
fun AlertsSkeletonList(
    count: Int = 4,
    modifier: Modifier = Modifier
) {
    val brush = rememberShimmerBrush()
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("alerts_skeleton_loader")
    ) {
        repeat(count) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    ShimmerBlock(brush = brush, shape = CircleShape, modifier = Modifier.size(40.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ShimmerBlock(brush = brush, modifier = Modifier.fillMaxWidth(0.68f).height(14.dp))
                        ShimmerBlock(brush = brush, modifier = Modifier.fillMaxWidth(0.46f).height(11.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ListRowsSkeleton(
    count: Int = 5,
    modifier: Modifier = Modifier
) {
    AlertsSkeletonList(count = count, modifier = modifier)
}
