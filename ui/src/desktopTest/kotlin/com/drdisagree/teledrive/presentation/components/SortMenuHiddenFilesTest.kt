package com.drdisagree.teledrive.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.domain.model.FileSortField
import com.drdisagree.teledrive.domain.model.SortDirection
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.files_open_hidden
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SortMenuHiddenFilesTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun filesMenuOpensHiddenCollectionWithoutChangingSort() {
        val calls = mutableListOf<String>()
        rule.setContent {
            Box(Modifier.size(320.dp, 600.dp)) {
                SortMenu(
                    expanded = true,
                    current = FileSortField.NAME,
                    direction = SortDirection.ASCENDING,
                    onDismiss = { calls.add("dismiss") },
                    onSelect = { _, _ -> calls.add("sort") },
                    onOpenHiddenFiles = { calls.add("hidden") }
                )
            }
        }
        val label = runBlocking { getString(Res.string.files_open_hidden) }
        rule.onNodeWithText(label).performClick()
        rule.runOnIdle { assertEquals(listOf("dismiss", "hidden"), calls) }
    }

    @Test
    fun otherSortMenusRemainUnchanged() {
        rule.setContent {
            Box(Modifier.size(320.dp, 600.dp)) {
                SortMenu(
                    expanded = true,
                    current = FileSortField.NAME,
                    direction = SortDirection.ASCENDING,
                    onDismiss = {},
                    onSelect = { _, _ -> }
                )
            }
        }
        val label = runBlocking { getString(Res.string.files_open_hidden) }
        rule.onNodeWithText(label).assertDoesNotExist()
    }
}
