package com.axeshbede.app.core.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class SelectedImageUrisTest {
    @Test
    fun mergeKeepsExistingOrderAndDoesNotAddDuplicates() {
        val merged = mergeSelectedImageUris(
            current = listOf("content://photos/1", "content://photos/2"),
            incoming = listOf(
                "content://photos/2",
                "content://photos/3",
                "content://photos/4",
            ),
        )

        assertEquals(
            listOf(
                "content://photos/1",
                "content://photos/2",
                "content://photos/3",
                "content://photos/4",
            ),
            merged,
        )
    }

    @Test
    fun mergeOfEmptySelectionsIsEmpty() {
        assertEquals(emptyList<String>(), mergeSelectedImageUris(emptyList(), emptyList()))
    }

    @Test
    fun removingOneImageKeepsOtherSelections() {
        assertEquals(
            listOf("content://photos/1", "content://photos/3"),
            removeSelectedImageUri(
                listOf("content://photos/1", "content://photos/2", "content://photos/3"),
                "content://photos/2",
            ),
        )
    }

    @Test
    fun removingUriRemovesOnlyThatUriEvenIfItWasDuplicated() {
        assertEquals(
            listOf("content://photos/1", "content://photos/3"),
            removeSelectedImageUri(
                listOf(
                    "content://photos/1",
                    "content://photos/2",
                    "content://photos/2",
                    "content://photos/3",
                ),
                "content://photos/2",
            ),
        )
    }

    @Test
    fun removingMissingImageLeavesSelectionUnchanged() {
        val selected = listOf("content://photos/1")

        assertEquals(selected, removeSelectedImageUri(selected, "content://photos/missing"))
    }

    @Test
    fun inaccessibleUriIsClassifiedAsAccessDenied() {
        assertEquals(
            ImageUriFailure.ACCESS_DENIED,
            classifyImageUriFailure(SecurityException("Permission revoked")),
        )
    }

    @Test
    fun unreadableUriIsClassifiedAsUnavailable() {
        assertEquals(
            ImageUriFailure.UNAVAILABLE,
            classifyImageUriFailure(IOException("Provider failed")),
        )
    }

    @Test
    fun unexpectedFailureIsNotSilentlyClassified() {
        val failure = IllegalStateException("Unexpected")

        assertThrows(IllegalStateException::class.java) {
            classifyImageUriFailure(failure)
        }
    }
}
