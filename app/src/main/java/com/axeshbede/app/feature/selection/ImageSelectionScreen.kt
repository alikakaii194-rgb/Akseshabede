package com.axeshbede.app.feature.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.axeshbede.app.R

@Composable
fun ImageSelectionScreen(
    onOpenPhotoPicker: () -> Unit,
    selectedImageCount: Int,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = stringResource(R.string.selection_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.selected_count, selectedImageCount),
            style = MaterialTheme.typography.titleMedium,
        )
        Button(
            onClick = onOpenPhotoPicker,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.open_photo_picker))
        }
    }
}
