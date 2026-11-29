package dev.pocketide.app.core

import org.junit.Assert.*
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

    /** 1.5.227: the owner's RuneScape run. The first message was not offered as a project, and web steps ran on the phone. */
    @Test fun webAndBuildRequestsFromTheRunescapeRun() {
        assertTrue(ChatHome.isBuildRequest("Create an offline runescape clone based on 2009scape"))
        assertFalse(ChatHome.isBuildRequest("Explain how HTTP caching works"))
        assertNotNull(HybridRoute.needsCloud("Find a real osrs cache file online and use it to create the world"))
        val step = "We are carrying out an approved plan for this request: make the game\n\nPlan: x\n" + "- [ ] step\n".repeat(20) +
            "Now do step 1 only: In index.html and script.js, add support for loading assets and styling from 2003scape.github.io."
        assertNotNull(HybridRoute.needsCloud(step))
        assertNull(HybridRoute.needsCloud("Fix the off-by-one error in utils.py"))
        assertNull(HybridRoute.needsCloud("Make a snake game in one HTML file"))
    }
}
