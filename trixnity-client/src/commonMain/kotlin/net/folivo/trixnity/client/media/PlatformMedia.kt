package net.folivo.trixnity.client.media

import kotlinx.coroutines.CoroutineScope
import net.folivo.trixnity.client.MatrixClientConfiguration
import net.folivo.trixnity.utils.ByteArrayFlow

/**
 * Depending on the configured [MediaStore] you may have access to more than the [ByteArrayFlow]. For example:
 *
 * ```kotlin
 * check(platformMedia is OpfsPlatformMedia)
 * platformMedia.getTemporaryFile()
 * ```
 */
interface PlatformMedia : ByteArrayFlow {
    fun transformByteArrayFlow(transformer: (ByteArrayFlow) -> ByteArrayFlow): PlatformMedia

    /**
     * Returns null when media is larger than [MatrixClientConfiguration.maxMediaSizeInMemory].
     *
     * @param coroutineScope The [CoroutineScope] is used to remove the [ByteArray] from cache when not used anymore.
     */
    suspend fun toByteArray(coroutineScope: CoroutineScope): ByteArray?
}