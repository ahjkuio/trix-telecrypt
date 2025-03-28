@file:JsModule("@matrix-org/olm")

package net.folivo.trixnity.olm

import js.core.Void
import kotlin.js.Promise


external fun init(opts: JsAny? = definedExternally): Promise<Void>
