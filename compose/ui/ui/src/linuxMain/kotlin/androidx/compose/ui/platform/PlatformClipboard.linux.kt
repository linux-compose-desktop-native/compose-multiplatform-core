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

/**
 * Text clipboard backed by the windowing system.
 *
 * Compose has no way to reach the system clipboard on Linux by itself, so the
 * host installs an implementation through [installPlatformClipboardText]. Until
 * it does, clipboard access falls back to a process-local buffer so that copy
 * and paste still behave consistently within the application.
 */
@ExperimentalComposeUiApi
interface PlatformClipboardText {
    fun getText(): String?

    fun setText(text: String?)
}

@ExperimentalComposeUiApi
fun installPlatformClipboardText(clipboard: PlatformClipboardText?) {
    LinuxClipboardState.installed = clipboard
}

private object LinuxClipboardState {
    @OptIn(ExperimentalComposeUiApi::class) var installed: PlatformClipboardText? = null

    private var fallback: String? = null

    @OptIn(ExperimentalComposeUiApi::class)
    var text: String?
        get() = installed?.getText() ?: fallback
        set(value) {
            val target = installed
            if (target != null) target.setText(value) else fallback = value
        }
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
