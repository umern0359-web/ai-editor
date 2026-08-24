package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.PreservationLocks
import com.example.ui.theme.*

@Composable
fun PreservationLockBar(
    locks: PreservationLocks,
    onToggleLock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = StudioPrimaryAmber,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PRESERVATION LOCK SYSTEM",
                    color = StudioTextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Surface(
                color = StudioSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
            ) {
                Text(
                    text = "${locks.getActiveCount()} ACTIVE LOCKS",
                    color = StudioAccentCyanGlow,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LockChip(
                label = "FACE_LOCK",
                isLocked = locks.faceLock,
                onClick = { onToggleLock("FACE") },
                testTag = "lock_face"
            )
            LockChip(
                label = "BODY_LOCK",
                isLocked = locks.bodyLock,
                onClick = { onToggleLock("BODY") },
                testTag = "lock_body"
            )
            LockChip(
                label = "CUTS_LOCK",
                isLocked = locks.cutsLock,
                onClick = { onToggleLock("CUTS") },
                testTag = "lock_cuts"
            )
            LockChip(
                label = "SKIN_LOCK",
                isLocked = locks.skinLock,
                onClick = { onToggleLock("SKIN") },
                testTag = "lock_skin"
            )
            LockChip(
                label = "PRODUCT_LOCK",
                isLocked = locks.productLock,
                onClick = { onToggleLock("PRODUCT") },
                testTag = "lock_product"
            )
            LockChip(
                label = "CLOTHING_LOCK",
                isLocked = locks.clothingLock,
                onClick = { onToggleLock("CLOTHING") },
                testTag = "lock_clothing"
            )
            LockChip(
                label = "BG_LOCK",
                isLocked = locks.backgroundLock,
                onClick = { onToggleLock("BACKGROUND") },
                testTag = "lock_background"
            )
        }
    }
}

@Composable
private fun LockChip(
    label: String,
    isLocked: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = if (isLocked) StudioPrimaryAmber.copy(alpha = 0.18f) else StudioSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isLocked) StudioPrimaryAmber else StudioBorder
        ),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = null,
                tint = if (isLocked) StudioPrimaryAmber else StudioTextMuted,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = if (isLocked) StudioPrimaryAmberLight else StudioTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
