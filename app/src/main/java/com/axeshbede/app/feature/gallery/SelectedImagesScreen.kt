package com.axeshbede.app.feature.gallery

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Log
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import com.axeshbede.app.R
import com.axeshbede.app.core.storage.ImageUriFailure
import com.axeshbede.app.core.storage.classifyImageUriFailure
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "SelectedImages"

@Composable
fun SelectedImagesScreen(
    imageUris: List<String>,
    onAddImages: () -> Unit,
    onRemoveImage: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = onAddImages,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.add_images))
        }
        if (imageUris.isEmpty()) {
            Text(
                text = stringResource(R.string.gallery_empty_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.gallery_empty_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(imageUris, key = { it }) { uri ->
                    SelectedImageCard(uri = uri, onRemove = { onRemoveImage(uri) })
                }
            }
        }
    }
}

@Composable
private fun SelectedImageCard(
    uri: String,
    onRemove: () -> Unit,
) {
    val context = LocalContext.current
    val thumbnail by produceState<ThumbnailState>(ThumbnailState.Loading, uri) {
        value = try {
            val bitmap = withContext(Dispatchers.IO) {
                loadThumbnail(context, Uri.parse(uri))
            }
            ThumbnailState.Loaded(bitmap)
        } catch (exception: IOException) {
            Log.w(TAG, "Unable to load a selected image preview.", exception)
            ThumbnailState.Failed(classifyImageUriFailure(exception))
        } catch (exception: SecurityException) {
            Log.w(TAG, "Access to a selected image is no longer available.", exception)
            ThumbnailState.Failed(classifyImageUriFailure(exception))
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (val state = thumbnail) {
                is ThumbnailState.Loaded -> Image(
                    bitmap = state.bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.size(88.dp),
                    contentScale = ContentScale.Crop,
                )
                ThumbnailState.Loading -> ThumbnailPlaceholder(
                    text = stringResource(R.string.loading_image),
                )
                is ThumbnailState.Failed -> ThumbnailPlaceholder(
                    text = stringResource(
                        when (state.failure) {
                            ImageUriFailure.ACCESS_DENIED -> R.string.image_access_denied
                            ImageUriFailure.UNAVAILABLE -> R.string.unavailable_image
                        },
                    ),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = Uri.parse(uri).lastPathSegment ?: uri,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Button(
                    onClick = onRemove,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Text(stringResource(R.string.remove_image))
                }
            }
        }
    }
}

@Composable
private fun ThumbnailPlaceholder(text: String) {
    Column(
        modifier = Modifier
            .size(88.dp)
            .padding(4.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private sealed interface ThumbnailState {
    data object Loading : ThumbnailState
    data class Loaded(val bitmap: Bitmap) : ThumbnailState
    data class Failed(val failure: ImageUriFailure) : ThumbnailState
}

private fun loadThumbnail(
    context: android.content.Context,
    uri: Uri,
): Bitmap {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        return context.contentResolver.loadThumbnail(
            uri,
            Size(THUMBNAIL_SIZE, THUMBNAIL_SIZE),
            null,
        )
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val boundsStream = context.contentResolver.openInputStream(uri)
        ?: throw IOException("Unable to open image URI")
    boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        throw IOException("Unable to read image dimensions")
    }

    val largestDimension = maxOf(bounds.outWidth, bounds.outHeight)
    var sampleSize = 1
    while (largestDimension / sampleSize > THUMBNAIL_SIZE) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: throw IOException("Unable to decode image URI")
}

private const val THUMBNAIL_SIZE = 512
