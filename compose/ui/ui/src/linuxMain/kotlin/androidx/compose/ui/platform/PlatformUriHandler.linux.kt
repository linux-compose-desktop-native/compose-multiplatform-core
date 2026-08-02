/* Copyright 2026. Licensed under the Apache License, Version 2.0. */
package androidx.compose.ui.platform

import kotlinx.cinterop.ExperimentalForeignApi
import platform.posix.system

private class LinuxUriHandler : UriHandler {
    @OptIn(ExperimentalForeignApi::class)
    override fun openUri(uri: String) {
        require(uri.isNotBlank() && ':' in uri) { "Invalid URI: $uri" }
        val escaped = uri.replace("'", "'\\''")
        check(system("xdg-open '$escaped' >/dev/null 2>&1 &") == 0) {
            "Unable to open URI: $uri"
        }
    }
}

internal actual fun createPlatformUriHandler(): UriHandler = LinuxUriHandler()
