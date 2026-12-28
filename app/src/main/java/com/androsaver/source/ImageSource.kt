package com.androsaver.source

data class ImageItem(
    val url: String,
    /** Provider-specific item ID, when the provider tracks viewed state. */
    val id: String? = null,
    val name: String = "",
    val headers: Map<String, String> = emptyMap(),
    /** ExifInterface.ORIENTATION_* constant; 0 = unknown (let Glide handle it). */
    val orientation: Int = 0,
    /** Graph createLink URL for a link the provider's app opens; null if unsupported. */
    val openUrl: String? = null
)

interface ImageSource {
    val name: String
    suspend fun getImageUrls(): List<ImageItem>
    fun isConfigured(): Boolean
}
