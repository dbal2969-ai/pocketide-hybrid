package dev.pocketide.app.core

import org.junit.Assert.assertEquals
import org.junit.Test

/** 1.5.224: a sample tapped in the Chat home is built in a project named after it, not in the chat's hidden folder. */
class StarterProjectTest {
    @Test fun aSampleGetsAProjectNamedAfterIt() {
        assertEquals("To-do app", Starter.projectFor(Starter.IDEAS.first { it.title == "To-do app" }.prompt))
        assertEquals("Snake game", Starter.projectFor(Starter.IDEAS[0].prompt))
        assertEquals(ProjectNames.DEFAULT, Starter.projectFor("something typed by hand"))
        // the name is one a project can have, and a second one does not replace the first
        assertEquals("To-do app", ProjectNames.sanitize("To-do app"))
        assertEquals("To-do app 2", ProjectNames.unique("To-do app", listOf("To-do app")))
    }
}
