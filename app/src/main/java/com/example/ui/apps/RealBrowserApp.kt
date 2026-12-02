package com.example.ui.apps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure

private data class BrowserTab(
    val id: Long,
    val title: String,
    val url: String
)

private fun normalizeSafeWebUrl(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return "https://www.google.com"
    val lower = trimmed.lowercase()
    if (lower.startsWith("javascript:") || lower.startsWith("file:") || lower.startsWith("content:") || lower.startsWith("data:")) {
        return "https://www.google.com"
    }
    if (lower.startsWith("https://") || lower.startsWith("http://")) {
        return trimmed
    }
    if (trimmed.contains('.') && !trimmed.contains(' ')) {
        return "https://$trimmed"
    }
    return "https://www.google.com/search?q=${Uri.encode(trimmed)}"
}

private fun shortDomainTitle(url: String): String {
    val host = runCatching { Uri.parse(url).host }.getOrNull().orEmpty().removePrefix("www.").removePrefix("m.")
    return host.ifEmpty { "New Tab" }.substringBefore('.').replaceFirstChar { it.uppercase() }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RealBrowserApp(
    initialUrl: String,
    onUrlChanged: (String) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val context = LocalContext.current

    val tabs = remember {
        mutableStateListOf(
            BrowserTab(1L, shortDomainTitle(initialUrl), normalizeSafeWebUrl(initialUrl)),
            BrowserTab(2L, "ApexMods YT", "https://www.youtube.com/@ApexMods")
        )
    }
    var activeTabIndex by remember { mutableIntStateOf(0) }
    var addressInput by remember { mutableStateOf(normalizeSafeWebUrl(initialUrl)) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    val bookmarks = remember {
        listOf(
            "Google" to "https://www.google.com",
            "ApexMods" to "https://www.youtube.com/@ApexMods",
            "YouTube" to "https://m.youtube.com",
            "Wiki" to "https://en.m.wikipedia.org",
            "GitHub" to "https://github.com"
        )
    }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            // Strict file/content isolation
            settings.allowFileAccess = false
            settings.allowContentAccess = false

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val scheme = request?.url?.scheme?.lowercase() ?: return true
                    return scheme != "http" && scheme != "https"
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    isLoading = true
                    if (url != null) {
                        addressInput = url
                        onUrlChanged(url)
                        if (activeTabIndex in tabs.indices) {
                            tabs[activeTabIndex] = tabs[activeTabIndex].copy(url = url, title = shortDomainTitle(url))
                        }
                    }
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    isLoading = false
                    if (url != null) {
                        addressInput = url
                        onUrlChanged(url)
                        val title = view?.title?.takeIf { it.isNotBlank() }?.take(16) ?: shortDomainTitle(url)
                        if (activeTabIndex in tabs.indices) {
                            tabs[activeTabIndex] = tabs[activeTabIndex].copy(url = url, title = title)
                        }
                    }
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress = newProgress
                }
            }

            loadUrl(normalizeSafeWebUrl(initialUrl))
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    fun navigateTo(raw: String) {
        val safeUrl = normalizeSafeWebUrl(raw)
        addressInput = safeUrl
        onUrlChanged(safeUrl)
        if (activeTabIndex in tabs.indices) {
            tabs[activeTabIndex] = tabs[activeTabIndex].copy(url = safeUrl, title = shortDomainTitle(safeUrl))
        }
        webView.loadUrl(safeUrl)
    }

    fun switchTab(idx: Int) {
        if (idx !in tabs.indices) return
        activeTabIndex = idx
        val target = tabs[idx].url
        addressInput = target
        onUrlChanged(target)
        webView.loadUrl(target)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Ultra-Compact Multi-Tab Bar (26dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(palette.windowHeader)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = idx == activeTabIndex
                Row(
                    modifier = Modifier
                        .height(22.dp)
                        .widthIn(min = 78.dp, max = 140.dp)
                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(if (selected) NeonCrimson.copy(alpha = 0.25f) else palette.cardSurface.copy(alpha = 0.6f))
                        .border(
                            0.8.dp,
                            if (selected) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.22f),
                            RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                        )
                        .clickable { switchTab(idx) }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(11.dp))
                    Text(
                        text = tab.title,
                        fontSize = 9.5.sp,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (tabs.size > 1) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Close tab",
                            tint = palette.textSecondary,
                            modifier = Modifier
                                .size(11.dp)
                                .clickable {
                                    tabs.removeAt(idx)
                                    val next = activeTabIndex.coerceAtMost(tabs.lastIndex)
                                    switchTab(next)
                                }
                        )
                    }
                }
            }
            IconButton(
                onClick = {
                    val newTab = BrowserTab(System.currentTimeMillis(), "Google", "https://www.google.com")
                    tabs.add(newTab)
                    switchTab(tabs.lastIndex)
                },
                modifier = Modifier.size(22.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "New tab", tint = NeonCrimsonBright, modifier = Modifier.size(14.dp))
            }
        }

        // Sleek Single-Line Navigation + Address + Quick Bookmarks Bar (30dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(palette.windowHeader)
                .padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            IconButton(onClick = { if (webView.canGoBack()) webView.goBack() }, enabled = canGoBack, modifier = Modifier.size(26.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = if (canGoBack) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f), modifier = Modifier.size(14.dp))
            }
            IconButton(onClick = { if (webView.canGoForward()) webView.goForward() }, enabled = canGoForward, modifier = Modifier.size(26.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward", tint = if (canGoForward) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f), modifier = Modifier.size(14.dp))
            }
            IconButton(onClick = { webView.reload() }, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = NeonCrimsonBright, modifier = Modifier.size(14.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.cardSurface)
                    .border(0.8.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(11.dp))
                BasicTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, color = palette.textPrimary),
                    cursorBrush = SolidColor(NeonCrimsonBright),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { navigateTo(addressInput) }),
                    modifier = Modifier.weight(1f)
                )
            }

            // Inline Bookmarks on the Right (saves an entire row of vertical height!)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                bookmarks.forEach { (title, url) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.cardSurface)
                            .border(0.7.dp, palette.neonWhiteBorder.copy(alpha = 0.3f), RoundedCornerShape(50))
                            .clickable { navigateTo(url) }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(title, fontSize = 9.sp, color = palette.textPrimary)
                    }
                }
            }
        }

        if (isLoading && progress < 100) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = NeonCrimsonBright,
                trackColor = Color.Transparent
            )
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(NeonWhitePure)
        )
    }
}
