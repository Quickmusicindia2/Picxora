package com.picxora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.theme.InstaOrange
import com.picxora.app.ui.theme.InstaPink
import com.picxora.app.ui.theme.InstaPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMenuBottomSheet(
    onDismiss: () -> Unit,
    onSelectPost: () -> Unit,
    onSelectReels: () -> Unit,
    onSelectStory: () -> Unit,
    onSelectLive: () -> Unit
) {
    val strings = LocalStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.createMenuTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            CreateOptionRow(
                icon = Icons.Outlined.GridOn,
                accentColor = InstaPink,
                title = strings.createTab,
                subtitle = strings.createPostOptionDesc,
                onClick = {
                    onDismiss()
                    onSelectPost()
                }
            )
            CreateOptionRow(
                icon = Icons.Outlined.SmartDisplay,
                accentColor = InstaOrange,
                title = strings.reelsTab,
                subtitle = strings.createReelOptionDesc,
                onClick = {
                    onDismiss()
                    onSelectReels()
                }
            )
            CreateOptionRow(
                icon = Icons.Outlined.AutoStories,
                accentColor = InstaPurple,
                title = strings.createStoryOption,
                subtitle = strings.createStoryOptionDesc,
                onClick = {
                    onDismiss()
                    onSelectStory()
                }
            )
            CreateOptionRow(
                icon = Icons.Outlined.Sensors,
                accentColor = Color(0xFFEF4444),
                title = strings.createLiveOption,
                subtitle = strings.createLiveOptionDesc,
                onClick = {
                    onDismiss()
                    onSelectLive()
                }
            )
        }
    }
}

@Composable
private fun CreateOptionRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
