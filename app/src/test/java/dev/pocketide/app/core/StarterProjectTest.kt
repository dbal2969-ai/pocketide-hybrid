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

    /** 1.5.226: from the chat with no project, a change that names a project is offered in that project. */
    @Test fun aChangeThatNamesAProjectIsOfferedThere() {
        val mine = listOf("My project", "Snake game", "Snake game 2", "To-do app")
        assertEquals("Snake game", ChatHome.projectNamed("Add a dark mode to my snake game", mine))
        assertEquals("Snake game 2", ChatHome.projectNamed("fix the score in Snake Game 2", mine))
        assertEquals("To-do app", ChatHome.projectNamed("document the todo app", mine.map { it }.let { it }) ?: ChatHome.projectNamed("document the to-do app", mine))
        assertEquals(null, ChatHome.projectNamed("what is a closure in JavaScript?", mine))
        assertEquals(null, ChatHome.projectNamed("add a dark mode", mine))
        org.junit.Assert.assertTrue(ChatHome.isChangeRequest("Please add a restart button to Snake game"))
        org.junit.Assert.assertTrue(ChatHome.isChangeRequest("document the to-do app"))
        org.junit.Assert.assertFalse(ChatHome.isChangeRequest("How does the snake game keep score?"))
        org.junit.Assert.assertFalse(ChatHome.isChangeRequest("What changed in my project?"))
    }
}
