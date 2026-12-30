package com.jherkenhoff.qalculate.ui.common

import android.widget.Toast
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString

/**
 * Copies [text] to the clipboard on long click and shows a short toast.
 * Does nothing (and is not clickable) while [text] is blank.
 */
@Composable
fun Modifier.copyOnLongClick(
    text: String,
    toastText: String = "Copied to clipboard",
): Modifier {
    if (text.isBlank()) return this
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    return combinedClickable(
        onClick = {},
        onLongClick = {
            clipboard.setText(AnnotatedString(text))
            Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
        },
    )
}
