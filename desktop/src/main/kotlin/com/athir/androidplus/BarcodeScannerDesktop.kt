package com.athir.androidplus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * نسخة ويندوز من قارئ الباركود: قارئ الباركود USB يكتب الرمز كلوحة مفاتيح ثم Enter،
 * أو يُكتب الرمز يدويًا. نفس التوقيع والنتيجة كنسخة الكاميرا في أندرويد.
 */
@Composable
internal fun BarcodeScannerDialog(text: (String, String) -> String, onResult: (String) -> Unit, onDismiss: () -> Unit) {
    var code by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    fun submit() { val c = code.trim(); if (c.isNotEmpty()) onResult(c) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.QrCodeScanner, null) },
        title = { Text(text("قراءة الباركود", "Scan barcode"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text("وجّه قارئ الباركود إلى الرمز، أو اكتبه ثم اضغط Enter.", "Point the barcode reader at the code, or type it and press Enter."), fontSize = 13.sp)
                OutlinedTextField(code, { code = it.replace("\n", "") }, Modifier.fillMaxWidth().focusRequester(focus), singleLine = true,
                    label = { Text(text("الرمز", "Code")) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { submit() }))
            }
        },
        confirmButton = { TextButton(onClick = { submit() }, enabled = code.isNotBlank()) { Text(text("تم", "Done"), fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text("إلغاء", "Cancel")) } }
    )
}

