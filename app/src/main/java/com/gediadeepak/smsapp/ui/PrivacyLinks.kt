package com.gediadeepak.smsapp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalUriHandler

/** Public information and a manual deletion-request path; no account details in URLs. */
@Composable
internal fun PrivacyLinks(showDeletion: Boolean = false) {
    val handler = LocalUriHandler.current
    var error by remember { mutableStateOf(false) }
    fun open(page: String) {
        error = runCatching { handler.openUri("https://gediadeepak.github.io/sms-app/site/$page.html") }.isFailure
    }
    Column {
        TextButton(onClick = { open("privacy") }) { Text("Privacy policy") }
        TextButton(onClick = { open("support") }) { Text("Support") }
        if (showDeletion) {
            TextButton(onClick = { open("delete-account") }) { Text("Request account and data deletion") }
            Text("Requests are verified and handled by support. Opening the page does not delete data.", style = MaterialTheme.typography.bodySmall)
        }
        if (error) Text("Could not open a browser. Contact support@shrijiitservices.com.", color = MaterialTheme.colorScheme.error)
    }
}
