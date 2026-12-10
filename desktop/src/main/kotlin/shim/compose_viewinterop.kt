@file:Suppress("unused")
package androidx.compose.ui.viewinterop

import android.content.Context
import android.view.View
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * عرض أندرويد داخل Compose. في ويندوز: صفحات الويب تُفتح في المتصفح الافتراضي تلقائيًا،
 * ويبقى هنا زر لإعادة فتحها.
 */
@Composable
fun <T : View> AndroidView(factory: (Context) -> T, modifier: Modifier = Modifier, update: (T) -> Unit = {}) {
    val ctx = LocalContext.current
    val view = remember { factory(ctx) }
    LaunchedEffect(view) {
        update(view)
        kotlinx.coroutines.delay(200)
        (view as? WebView)?.openInBrowser()
    }
    Box(modifier.background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.OpenInBrowser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            Text(if (view is WebView) "فُتحت الصفحة في المتصفح" else "هذا الجزء غير متاح في نسخة ويندوز",
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (view is WebView) Button(onClick = { view.openInBrowser() }) { Text("فتح في المتصفح مرة أخرى", fontWeight = FontWeight.Bold) }
        }
    }
}
