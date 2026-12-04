package com.axeshbede.app.core.storage

import org.junit.Assert.assertEquals
import org.junit.Test

class SelectedImageUrisTest {
    @Test
    fun mergeKeepsExistingOrderAndDoesNotAddDuplicates() {
        val merged = mergeSelectedImageUris(
            current = listOf("content://photos/1", "content://photos/2"),
            incoming = listOf("content://photos/2", "content://photos/3"),
        )

        assertEquals(
            listOf("content://photos/1", "content://photos/2", "content://photos/3"),
            merged,
        )
    }

    @Test
    fun mergeOfEmptySelectionsIsEmpty() {
        assertEquals(emptyList<String>(), mergeSelectedImageUris(emptyList(), emptyList()))
    }
}
