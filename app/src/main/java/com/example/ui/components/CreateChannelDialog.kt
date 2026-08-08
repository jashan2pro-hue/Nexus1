package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CreateChannelDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, topic: String, category: String, channelType: String, groupPicUri: String?) -> Unit
) {
    var nameState by remember { mutableStateOf("") }
    var topicState by remember { mutableStateOf("") }
    var groupPicState by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("PUBLIC") } // "PUBLIC", "GROUP", "BROADCAST"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Create Channel / Chat",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Select Channel Type:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Channel Type Filter Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = selectedType == "PUBLIC",
                        onClick = { selectedType = "PUBLIC" },
                        label = { Text("Public", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Tag, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = selectedType == "GROUP",
                        onClick = { selectedType = "GROUP" },
                        label = { Text("Group", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = selectedType == "BROADCAST",
                        onClick = { selectedType = "BROADCAST" },
                        label = { Text("Broadcast", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Type Description Hint
                Text(
                    text = when (selectedType) {
                        "BROADCAST" -> "📢 Broadcast Channel: One-way channel where only owners post official announcements & followers receive updates."
                        "GROUP" -> "👥 Group Channel: Collaborative chat room for small or private communities."
                        else -> "🌐 Public Room: Open room accessible to all Nexus chat members."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                )

                OutlinedTextField(
                    value = nameState,
                    onValueChange = { nameState = it },
                    label = {
                        Text(
                            when (selectedType) {
                                "BROADCAST" -> "Broadcast Name (e.g. Official News)"
                                "GROUP" -> "Group Name (e.g. Kotlin Core Team)"
                                else -> "Room Name (e.g. mobile-devs)"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_name_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = topicState,
                    onValueChange = { topicState = it },
                    label = { Text("Topic or Description") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_topic_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = groupPicState,
                    onValueChange = { groupPicState = it },
                    label = { Text("Group Picture URL (Optional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_pic_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameState.isNotBlank()) {
                        val category = when (selectedType) {
                            "GROUP" -> "Group Channels"
                            "BROADCAST" -> "Broadcast Channels"
                            else -> "Public Rooms"
                        }
                        onCreate(nameState, topicState, category, selectedType, groupPicState.ifBlank { null })
                    }
                },
                enabled = nameState.isNotBlank(),
                modifier = Modifier.testTag("confirm_create_room_button")
            ) {
                Text(
                    when (selectedType) {
                        "BROADCAST" -> "Create Broadcast"
                        "GROUP" -> "Create Group"
                        else -> "Create Room"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

