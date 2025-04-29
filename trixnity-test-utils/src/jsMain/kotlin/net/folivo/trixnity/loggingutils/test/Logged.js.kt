package net.folivo.trixnity.loggingutils.test

actual val runningUnderKarma: Boolean
    get() = js("typeof window !== 'undefined' && typeof window.__karma__ !== 'undefined'")