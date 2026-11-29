package com.example.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ProductEntry
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ProductGridItemCard(
    product: ProductEntry,
    nowMillis: Long,
    countStartAsDayOne: Boolean,
    cardColor: Color,
    onStopClick: () -> Unit,
    onRestartClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysUsed = product.elapsedDaysCount(nowMillis, countStartAsDayOne)
    val unitLabel = if (daysUsed == 1L) "day" else "days"
    val productBitmap = remember(product.imageUri) {
        product.imageUri?.takeIf { it.isNotBlank() }?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }.getOrNull()
        }
    }
    val formattedTag = remember(product.tag) {
        product.tag?.trim()?.takeIf { it.isNotEmpty() }?.split(Regex("\\s+"))
            ?.joinToString(" ") { word ->
                word.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
            }
    }
    val compactDateText = remember(product.startTimeMillis, product.endTimeMillis, product.isActive) {
        formatCompactGridDate(
            startMillis = product.startTimeMillis,
            endMillis = product.endTimeMillis,
            isActive = product.isActive
        )
    }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .testTag("product_grid_card_${product.id}"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (productBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .testTag("product_image_container_${product.id}")
                ) {
                    Image(
                        bitmap = productBitmap,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            )
                    )

                    if (!product.tag.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(1.8.dp, cardColor),
                            modifier = Modifier
                                .size(26.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .testTag("product_tag_icon_${product.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    painter = painterResource(id = resolveTagIconRes(product.tag)),
                                    contentDescription = product.tag,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("product_name_${product.id}")
                        )
                        if (formattedTag != null) {
                            Text(
                                text = formattedTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("product_tag_${product.id}")
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = daysUsed.toString(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 26.sp,
                                lineHeight = 28.sp
                            ),
                            color = if (product.isActive) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.testTag("days_counter_${product.id}")
                        )
                        Text(
                            text = unitLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Non-photo grid card: Tag icon + signature bold days counter on top row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!product.tag.isNullOrBlank()) {
                        Icon(
                            painter = painterResource(id = resolveTagIconRes(product.tag)),
                            contentDescription = product.tag,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("product_tag_icon_${product.id}")
                        )
                    } else {
                        Icon(
                            painter = painterResource(
                                id = if (product.isActive) {
                                    R.drawable.ic_ms_rounded_hourglass_top
                                } else {
                                    R.drawable.ic_ms_rounded_check_circle
                                }
                            ),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = daysUsed.toString(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 32.sp,
                                lineHeight = 34.sp
                            ),
                            color = if (product.isActive) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.testTag("days_counter_${product.id}")
                        )
                        Text(
                            text = unitLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("product_name_${product.id}")
                    )
                    if (formattedTag != null) {
                        Text(
                            text = formattedTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("product_tag_${product.id}")
                        )
                    }
                }
            }

            Text(
                text = compactDateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f))

            // Compact 2-row Pop-Out action footer aligned cleanly at bottom of every grid card
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PopOutButton(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(50),
                        containerColor = popOutLightContainerColor(),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        border = popOutLightBorderStroke(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                        minWidth = 0.dp,
                        minHeight = 36.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_product_button_${product.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ms_rounded_edit),
                            contentDescription = "Edit product",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    PopOutButton(
                        onClick = onDeleteClick,
                        shape = RoundedCornerShape(50),
                        containerColor = popOutLightContainerColor(),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        border = popOutLightBorderStroke(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                        minWidth = 0.dp,
                        minHeight = 36.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("delete_product_button_${product.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ms_rounded_delete),
                            contentDescription = stringResource(R.string.btn_delete_product),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (product.isActive) {
                    PopOutButton(
                        onClick = onStopClick,
                        shape = RoundedCornerShape(50),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        minWidth = 0.dp,
                        minHeight = 38.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stop_timer_button_${product.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ms_rounded_stop),
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_stop_timer),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    PopOutButton(
                        onClick = onRestartClick,
                        shape = RoundedCornerShape(50),
                        containerColor = popOutLightContainerColor(),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = popOutLightBorderStroke(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                        minWidth = 0.dp,
                        minHeight = 38.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("restart_product_button_${product.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_ms_rounded_refresh),
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_restart_product_short),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun formatCompactGridDate(
    startMillis: Long,
    endMillis: Long?,
    isActive: Boolean
): String {
    val formatter = SimpleDateFormat("MMM d", Locale.getDefault())
    val startStr = formatter.format(Date(startMillis))
    return if (isActive || endMillis == null) {
        "Started $startStr"
    } else {
        val endStr = formatter.format(Date(endMillis))
        if (startStr == endStr) {
            "Used $startStr"
        } else {
            "$startStr – $endStr"
        }
    }
}
