package com.gediadeepak.smsapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun BulkBusyDialog() {
    Dialog(onDismissRequest={},properties=DialogProperties(dismissOnBackPress=false,dismissOnClickOutside=false)) {
        Surface(shape=MaterialTheme.shapes.large) {
            Row(Modifier.padding(24.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(18.dp)) {
                CircularProgressIndicator(Modifier.size(28.dp));Text("Working on SMS…")
            }
        }
    }
}

@Composable
internal fun BulkSelectionBar(count:Int,busy:Boolean,onClose:()->Unit,onSelectAll:()->Unit,onDelete:()->Unit,onRead:(()->Unit)?=null) {
    Surface(color=MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth().padding(horizontal=8.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                IconButton(onClick=onClose,enabled=!busy) {Icon(Icons.Outlined.Close,"Exit selection")}
                Text("$count selected",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
                if(busy)CircularProgressIndicator(Modifier.padding(12.dp).size(22.dp))
                TextButton(onClick=onSelectAll,enabled=!busy) {Text("Select all")}
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
                if(onRead!=null) TextButton(onClick=onRead,enabled=count>0&&!busy) {Text("Mark as read")}
                TextButton(onClick=onDelete,enabled=count>0&&!busy,colors=ButtonDefaults.textButtonColors(contentColor=MaterialTheme.colorScheme.error)) {Text("Delete")}
            }
        }
    }
}
