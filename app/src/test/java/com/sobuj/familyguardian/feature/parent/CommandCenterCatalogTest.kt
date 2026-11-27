package com.sobuj.familyguardian.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandCenterCatalogTest {

    private val items = CommandCenterCatalog.items

    @Test
    fun catalog_isNotEmpty() {
        assertTrue(items.isNotEmpty())
    }

    @Test
    fun ids_areUnique() {
        assertEquals(items.size, items.map { it.id }.toSet().size)
    }

    @Test
    fun everyItem_isScheduledForAFuturePhase() {
        // Phase 01 builds none of these engines, so each must target Phase 02–10.
        items.forEach { item ->
            assertTrue("${item.id} has invalid phase ${item.phase}", item.phase in 2..10)
        }
    }
}
