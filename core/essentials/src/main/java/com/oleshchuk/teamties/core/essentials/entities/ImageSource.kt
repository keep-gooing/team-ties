package com.oleshchuk.teamties.core.essentials.entities

/**
 * Universal source of all images. The source is used by `ImageView` component
 * that can display any sub-type if needed.
 */
sealed interface ImageSource {

    /**
     * Empty image (e.g. image is not set or does not exist).
     */
    data object Empty : ImageSource

    /**
     * Remote image source that can be downloaded via the specified [url].
     */
    data class Remote(
        val url: String,
    ) : ImageSource

    /**
     * Local image source from android resources.
     */
    data class Resource(
        val resId: Int,
    ) : ImageSource

}
