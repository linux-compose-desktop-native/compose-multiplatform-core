/* Copyright 2026. Licensed under the Apache License, Version 2.0. */
package androidx.compose.ui.platform

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.AnnotatedString

actual typealias NativeClipboard = Any

@ExperimentalComposeUiApi
actual class ClipEntry(val text: String?) {
    actual val clipMetadata: ClipMetadata
        get() = error("ClipMetadata does not expose fields on this platform")
}

private object LinuxClipboardState {
    var text: String? = null
}

@Suppress("DEPRECATION")
private class LinuxClipboardManager : ClipboardManager {
    override fun setText(annotatedString: AnnotatedString) {
        LinuxClipboardState.text = annotatedString.text
    }

    override fun getText(): AnnotatedString? = LinuxClipboardState.text?.let(::AnnotatedString)
    override fun getClip(): ClipEntry? = LinuxClipboardState.text?.let(::ClipEntry)
    override fun setClip(clipEntry: ClipEntry?) {
        LinuxClipboardState.text = clipEntry?.text
    }
}

private class LinuxClipboard : Clipboard {
    override suspend fun getClipEntry(): ClipEntry? = LinuxClipboardState.text?.let(::ClipEntry)
    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        LinuxClipboardState.text = clipEntry?.text
    }
}

@Suppress("DEPRECATION")
internal actual fun createPlatformClipboardManager(): ClipboardManager = LinuxClipboardManager()
internal actual fun createPlatformClipboard(): Clipboard = LinuxClipboard()
