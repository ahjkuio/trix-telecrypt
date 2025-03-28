package net.folivo.trixnity.olm

import js.errors.JsError

private fun jsCatch(f: () -> Unit) : JsError?
        = js("""((function() {
       
        let result = null;
        try {
            f();
        } catch (e) {
            result = e;
        }
        
        return result;
    })())""")


fun <T: Any> rethrow(f: () -> T) : T {
    lateinit var result: T
    val error = jsCatch {
        result = f()
    }

    return if (error != null)
        throw OlmLibraryException(error.message?.substringAfter("OLM."), null)
    else
        result
}
