package com.axeshbede.app.core.storage

import java.io.IOException

enum class ImageUriFailure {
    ACCESS_DENIED,
    UNAVAILABLE,
}

internal fun classifyImageUriFailure(exception: Exception): ImageUriFailure =
    when (exception) {
        is SecurityException -> ImageUriFailure.ACCESS_DENIED
        is IOException -> ImageUriFailure.UNAVAILABLE
        else -> throw exception
    }
