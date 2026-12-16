package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class NamedTextModelTest {
    @Test fun renamePreservesOrderAndRejectsCollisions() {
        val model = NamedTextModel()
        model.put("one", "first")
        model.put("two", "second")
        assertFalse(model.update("one", "two", "overwrite"))
        assertEquals("first", model.items["one"])
        assertTrue(model.update("one", "renamed", "changed"))
        assertEquals(listOf("renamed", "two"), model.items.keys.toList())
        assertEquals("changed", model.items["renamed"])
    }

    @Test fun editingAtCapacityDoesNotLoseTheOriginal() {
        val model = NamedTextModel()
        repeat(500) { assertTrue(model.put("name$it", "body")) }
        assertTrue(model.update("name0", "renamed", "new body"))
        assertEquals(500, model.items.size)
        assertFalse(model.update("renamed", "invalid=key", "bad"))
        assertEquals("new body", model.items["renamed"])
        assertFalse(model.update("missing", "new", "body"))
    }
    @Test fun equalsInsideBodyRoundTrips() {
        val model = NamedTextModel()
        assertTrue(model.put("command", "export A=B=C{ENTER}"))
        val restored = NamedTextModel().apply { decode(model.encode()) }
        assertEquals(model.items, restored.items)
    }

    @Test fun invalidRowsAreRejectedOnEveryEntryPath() {
        val model = NamedTextModel(true)
        assertFalse(model.put("two words", "text"))
        assertFalse(model.put("a=b", "text"))
        assertFalse(model.put("name", "a\u0001b"))
        model.replace(mapOf("bad name" to "text", "valid" to "body"))
        assertEquals(mapOf("valid" to "body"), model.items)
        model.decode("=missing\u0001no-separator\u0001name=\u0001valid=body")
        assertEquals(mapOf("valid" to "body"), model.items)
    }

    @Test fun exactTriggerWinsOverCaseInsensitiveMatch() {
        val model = NamedTextModel(true)
        model.put("gm", "first")
        model.put("GM", "second")
        assertEquals("second", model.expand("GM"))
        assertEquals("first", model.expand("Gm"))
    }

    @Test fun macroNamesCanContainSpaces() {
        val model = NamedTextModel()
        assertTrue(model.put("git status", "git status{ENTER}"))
        assertEquals("git status{ENTER}", model.items["git status"])
    }

    @Test fun externalSnapshotsCannotMutateModel() {
        val model = NamedTextModel()
        model.put("one", "body")
        val snapshot = model.items
        model.remove("one")
        assertEquals(mapOf("one" to "body"), snapshot)
        assertTrue(model.items.isEmpty())
    }

    @Test fun emptySavedCollectionStaysEmpty() {
        val model = NamedTextModel()
        model.decode("")
        assertEquals("", model.encode())
        assertTrue(model.items.isEmpty())
    }
}
