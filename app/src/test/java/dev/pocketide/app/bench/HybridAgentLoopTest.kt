package dev.pocketide.app.bench

import dev.pocketide.app.HybridAgent
import dev.pocketide.app.HybridAi
import dev.pocketide.app.HybridCloud
import dev.pocketide.app.ModelGateway
import dev.pocketide.app.core.MiniJson
import dev.pocketide.app.core.ToolCall
import dev.pocketide.app.core.ToolTurn
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Hybrid AI in the real agent loop (#BuildHybridAI), headless: NativeAgent and ModelClient's hybrid path run as on the phone,
 * with scripted stand-ins for Gemini Nano (small local model mode replies) and the cloud model (tool calls). They check that
 * Nano's actions become real tool calls, and that what Nano cannot do is passed on with a visible handoff line.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HybridAgentLoopTest {
    private val app = mapOf(
        "app.js" to "function add(a, b) {\n  return a - b;\n}\nmodule.exports = { add };\n",
        "test.js" to "const { add } = require('./app.js');\nif (add(2, 3) !== 5) { console.error('add(2, 3) gave ' + add(2, 3)); process.exit(1); }\nconsole.log('ok');\n",
    )
    private var nanoPrompts = 0
    private var cloudCalls = 0

    @Before fun setUp() {
        val ctx = RuntimeEnvironment.getApplication()
        HybridAi.appContext = ctx
        HybridCloud.off = true
        ctx.getSharedPreferences("hybrid_ai", 0).edit().clear().putString("mode", HybridAi.Mode.PREFER_ON_DEVICE.name).commit()
    }

    @After fun tearDown() { HybridAi.cloudOutUntil = 0L; HybridAgent.testPhone = null; HybridAgent.testCloud = null; HybridAgent.testOnline = null; HybridAgent.recorder = null }

    private fun nano(vararg replies: String) {
        val q = ArrayDeque(replies.toList())
        HybridAgent.testPhone = { nanoPrompts++; q.removeFirstOrNull() ?: """{"reason":"finished","tool":"answer","tool_args":{"text":"Fixed add; node test.js prints ok."}}""" }
    }

    private fun cloud(vararg turns: ToolTurn) {
        val q = ArrayDeque(turns.toList())
        HybridAgent.testCloud = { _, _, _ -> cloudCalls++; q.removeFirstOrNull() ?: ToolTurn("Fixed add: it subtracted. node test.js prints ok.", emptyList(), "stop") }
    }

    private fun action(tool: String, vararg args: Pair<String, Any?>) =
        """{"reason":"next step","tool":"$tool","tool_args":${MiniJson.write(mapOf(*args))}}"""

    private fun tools(name: String, vararg args: Pair<String, Any?>) =
        ToolTurn("", listOf(ToolCall("c${System.nanoTime()}", name, MiniJson.write(mapOf(*args)))), "tool_calls")

    private fun run(request: String) = AgentHarness(app, request, ModelGateway.NETWORK, provider = "hybrid", modelName = "", timeoutSeconds = 60).run()

    /** Everything the person sees from the model: its words between calls and the final reply. */
    private fun shown(o: AgentHarness.Outcome): String =
        o.messages.filter { it["role"] == "assistant" }.joinToString("\n") { it["content"]?.toString().orEmpty() } + "\n" + o.result?.text.orEmpty()

    /** 1.5.193 (reliability run 1126-0816, rich_3067): after a missed edit, Nano's reread shows the lines it aimed at, not a refusal. */
    @Test fun nanosRereadAfterAMissedEditShowsTheLines() {
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.ONLY_ON_DEVICE.name).commit()
        nano(action("read_file", "path" to "app.js"),
            action("edit_file", "path" to "app.js", "search" to "return a  -  b ;", "replace" to "return a + b;"),
            action("read_file", "path" to "app.js"),
            action("read_file", "path" to "app.js"),
            action("read_file", "path" to "app.js"),
            action("read_file", "path" to "app.js"))
        cloud()
        val o = AgentHarness(app, "Fix add in app.js so the test passes", ModelGateway.NETWORK, provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        val reads = o.resultsOf("read_file")
        assertTrue(reads.toString(), reads[1].startsWith("These are the lines of app.js your last edit was aimed at"))
        assertTrue(reads[1], reads[1].contains(": function add(a, b) { return a - b; }") || reads[1].contains("return a - b"))
        assertTrue(reads.toString(), reads[2].startsWith("Here is app.js again."))
        assertTrue(reads.toString(), reads[3].startsWith("Here is app.js again."))
        assertTrue(reads.toString(), !reads[4].startsWith("Here is app.js again."))   // at most twice; then refused as before
    }

    @Test fun nanoDoesTheWholeFixOnThePhone() {
        nano(action("read_file", "path" to "app.js"),
            action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertEquals(listOf("read_file", "edit_file", "run_command"), o.names.take(3))
        assertTrue(o.resultsOf("run_command").first().contains("ok"))
        assertEquals("the cloud was never used", 0, cloudCalls)
        assertTrue(shown(o), shown(o).contains("Ran on this phone (Gemini Nano)"))
    }

    @Test fun nanoProseCodeIsPassedToTheCloudWhichFinishes() {
        nano("Sure! Here is the fixed code:\n```js\nfunction add(a, b) { return a + b; }\n```")
        cloud(tools("read_file", "path" to "app.js"),
            tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            tools("run_command", "command" to "node test.js"))
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertEquals("after the handoff the rest of the request stays in the cloud", 1, nanoPrompts)
        val s = shown(o)
        assertTrue(s, s.contains("I'm passing this to the cloud model") && s.contains("did not reply with one JSON action"))
        assertTrue(s, s.contains("Ran in the cloud"))
    }

    @Test fun aWebRequestSkipsNanoAndSaysWhy() {
        nano()
        cloud(tools("write_file", "path" to "RECIPES.md", "content" to "# Meal-planning projects\n"))
        val o = run("Research meal planning with grocery lists from recipes on github and write RECIPES.md")
        assertFalse("timed out", o.timedOut)
        assertEquals("Nano was not asked", 0, nanoPrompts)
        assertTrue(o.file("RECIPES.md").orEmpty().contains("Meal-planning"))
        assertTrue(shown(o), shown(o).contains("this needs the web"))
    }

    @Test fun aNanoRefusalIsPassedOn() {
        nano("""{"reason":"x","tool":"answer","tool_args":{"text":"I cannot edit files in this project."}}""")
        cloud(tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            tools("run_command", "command" to "node test.js"))
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertTrue(shown(o), shown(o).contains("said it could not do it"))
    }

    @Test fun aClaimWithNoEditIsPassedOn() {
        nano("""{"reason":"x","tool":"answer","tool_args":{"text":"I have fixed add in app.js."}}""")
        cloud(tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            tools("run_command", "command" to "node test.js"))
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertTrue("the edit Nano only claimed was really made by the cloud", o.file("app.js")!!.contains("a + b"))
        assertTrue(shown(o), shown(o).contains("no file was written"))
    }

    @Test fun cloudFirstModeNeverAsksNanoAndSaysNothingAboutAHandoff() {
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.PREFER_IN_CLOUD.name).commit()
        nano()
        cloud(tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"))
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertEquals(0, nanoPrompts)
        assertFalse(shown(o), shown(o).contains("I'm passing this to"))
    }

    @Test fun twoFailedEditsInARowHandTheRestToTheCloud() {
        nano(action("edit_file", "path" to "app.js", "search" to "return a + c;", "replace" to "return a + b;"),
            action("edit_file", "path" to "app.js", "search" to "return a * b;", "replace" to "return a + b;"),
            action("edit_file", "path" to "app.js", "search" to "nope", "replace" to "still wrong"))
        cloud(tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            tools("run_command", "command" to "node test.js"))
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertEquals("Nano got two tries, then the cloud took over", 2, nanoPrompts)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertTrue(shown(o), shown(o).contains("my last 2 tool calls failed"))
    }

    @Test fun anEditThatDeletesADefinitionStillInUseIsPutBack() {
        org.junit.Assume.assumeTrue("needs Node", NodeNames.available)
        val start = mapOf("app.js" to "let selected = [];\nfunction pick(id) { selected.push(id); return selected.length; }\nmodule.exports = { pick };\n",
            "test.js" to "const { pick } = require('./app.js');\nif (pick(1) !== 1) process.exit(1);\nconsole.log('ok');\n")
        nano(action("edit_file", "path" to "app.js", "search" to "let selected = [];", "replace" to "let days = Array(30).fill(null);"),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = AgentHarness(start, "Add a days array to app.js", ModelGateway.NETWORK, provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        assertFalse("timed out", o.timedOut)
        val edit = o.resultsOf("edit_file").first()
        assertTrue(edit, edit.startsWith("NOT SAVED: this change deleted the definition of `selected`"))
        assertTrue("the file was put back", o.file("app.js")!!.startsWith("let selected = [];"))
    }

    private val renameProject = mapOf(
        "total.js" to "function calcTotal(items) {\n  return items.reduce((s, it) => s + it.price * it.qty, 0);\n}\nmodule.exports = { calcTotal };\n",
        "test.js" to "const t = require('./total.js');\nif (!t.orderTotal || t.orderTotal([{ price: 2, qty: 3 }]) !== 6) { console.error('orderTotal is missing'); process.exit(1); }\nconsole.log('ok');\n")

    @Test fun nanoRenamesWithAllOnThePhone() {
        nano(action("edit_file", "path" to "total.js", "search" to "calcTotal", "replace" to "orderTotal", "all" to true),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = AgentHarness(renameProject, "Rename calcTotal to orderTotal everywhere and keep node test.js passing", ModelGateway.NETWORK,
            provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("total.js")!!, !o.file("total.js")!!.contains("calcTotal"))
        assertTrue(o.resultsOf("run_command").first().contains("ok"))
        assertEquals(0, cloudCalls)
    }

    /** 1.5.187 (reliability run 1, r20): in a rename request, Nano's bare name → name without all: true renames every use. */
    @Test fun nanoRenamesABareNameWithoutAllInARenameRequest() {
        nano(action("edit_file", "path" to "total.js", "search" to "calcTotal", "replace" to "orderTotal"),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = AgentHarness(renameProject, "Rename calcTotal to orderTotal everywhere and keep node test.js passing", ModelGateway.NETWORK,
            provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("total.js")!!, !o.file("total.js")!!.contains("calcTotal"))
        assertTrue(o.resultsOf("run_command").first().contains("ok"))
        assertEquals(0, cloudCalls)
    }

    @Test fun repeatingAFailedStepHandsTheRestToTheCloud() {
        // 1.5.187: a bare name → name in a rename request now renames every use, so the failing step here is a search that is not a bare name
        val same = action("edit_file", "path" to "total.js", "search" to "calcTotal(", "replace" to "orderTotal(")
        nano(same, action("read_file", "path" to "total.js"), same)
        cloud(tools("edit_file", "path" to "total.js", "search" to "calcTotal", "replace" to "orderTotal", "all" to true),
            tools("run_command", "command" to "node test.js"))
        val o = AgentHarness(renameProject, "Rename calcTotal to orderTotal everywhere and keep node test.js passing", ModelGateway.NETWORK,
            provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        assertFalse("timed out", o.timedOut)
        assertEquals("the repeated edit was not run; the cloud took over", 3, nanoPrompts)
        assertTrue(shown(o), shown(o).contains("repeated a step that already failed"))
        assertTrue(o.resultsOf("run_command").first().contains("ok"))
    }

    private fun plan(vararg steps: Pair<String, String>) =
        tools("update_plan", "steps" to steps.map { mapOf("text" to it.first, "status" to it.second) })

    /** Benchmark run 2, task 06: the cloud wrote DATES.md and marked its plan done, but the steps were held open for a check
     *  that a Markdown file cannot have, and the run ended "not finished" with the work done. */
    @Test fun aNotesOnlyPlanIsDoneWhenTheModelSaysSo() {
        val a = "Research the three most popular JavaScript date libraries"
        val b = "Create DATES.md comparing size and licence"
        nano()
        cloud(plan(a to "todo", b to "todo"),
            tools("write_file", "path" to "DATES.md", "content" to "# Date libraries\n\n| Library | Size | Licence |\n| --- | --- | --- |\n| date-fns | 18 kB | MIT |\n| Day.js | 2 kB | MIT |\n| Luxon | 23 kB | MIT |\n"),
            plan(a to "done", b to "done"),
            ToolTurn("DATES.md compares date-fns, Day.js and Luxon by size and licence.", emptyList(), "stop"))
        val o = AgentHarness(app, "Research the three most popular JavaScript date libraries and write DATES.md comparing their size and licence",
            ModelGateway.NETWORK, provider = "hybrid", modelName = "", timeoutSeconds = 60, verify = true).run()
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("DATES.md").orEmpty().contains("Luxon"))
        val r = o.result!!
        assertTrue(r.text, r.ok)
        assertFalse(r.text, r.text.contains("unfinished step"))
        assertTrue("no rounds spent asking for the plan again: $cloudCalls", cloudCalls <= 5)
    }

    private val longProject = mapOf(
        "inventory.js" to (1..300).joinToString("") { "function helper$it(items) {\n  // helper $it\n  return items.filter(it => String(it.sku).endsWith('${it % 10}')).length;\n}\n\n" } +
            "function total(items) {\n  return items.reduce((s, it) => s + it.price * it.qty, 0);\n}\nmodule.exports = { total };\n",
        "test.js" to "const { total } = require('./inventory.js');\nconst t = total([{ price: 2, quantity: 3 }]);\nif (t !== 6) { console.error('total gave ' + t); process.exit(1); }\nconsole.log('ok');\n")

    /** Benchmark run 3, task 07: Nano saw only the first 2,000 characters of a long file and read it again and again. */
    @Test fun aFileTooLongForThePhoneIsPassedOnWithTheReason() {
        nano(action("read_file", "path" to "inventory.js"))
        cloud(tools("edit_file", "path" to "inventory.js", "search" to "it.price * it.qty", "replace" to "it.price * it.quantity"),
            tools("run_command", "command" to "node test.js"))
        val o = AgentHarness(longProject, "total() in inventory.js returns NaN. Find why and fix it so node test.js prints ok", ModelGateway.NETWORK,
            provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        assertFalse("timed out", o.timedOut)
        assertEquals("Nano read the file, then the cloud took over", 1, nanoPrompts)
        assertTrue(shown(o), shown(o).contains("longer than my on-phone limit"))
        assertTrue(o.file("inventory.js")!!.contains("it.price * it.quantity"))
    }

    @Test fun readingTheSameFileOverAndOverHandsTheRestToTheCloud() {
        val read = action("read_file", "path" to "app.js")
        nano(read, read, read, read)
        cloud(tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            tools("run_command", "command" to "node test.js"))
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertEquals("one real read and two repeats, then the cloud", 3, nanoPrompts)
        assertTrue(o.file("app.js")!!.contains("a + b"))
    }

    @Test fun aMidSizedResultIsShownToNanoWhole() {
        val big = (1..150).joinToString("") { "// note line $it about the add function and its callers\n" }
        val msgs = listOf(mapOf<String, Any?>("role" to "user", "content" to "Fix add"), mapOf<String, Any?>("role" to "tool", "tool_call_id" to "x", "content" to big))
        val p = HybridAgent.phonePrompt(false, msgs, 14000)!!
        assertTrue("the whole ${big.length}-character result is in the prompt", p.contains("note line 150 "))
    }

    @Test fun theAppLooksItselfUpBeforeNanoAnswers() {
        // 1.5.185 (in-app run 1): Nano answered "I do not have access to PocketIDE's documentation" without calling app_help
        val prompts = ArrayList<String>()
        HybridAgent.testPhone = { p -> prompts.add(p); """{"reason":"from app_help","tool":"answer","tool_args":{"text":"Paste it in ⚙ Settings › AI provider › API key."}}""" }
        cloud()
        val o = run("Where do I paste my Groq API key in PocketIDE?")
        assertFalse("timed out", o.timedOut)
        assertEquals("app_help", o.names.first())
        assertTrue("Nano answers from the lookup", prompts.isNotEmpty() && prompts.first().contains("Found in PocketIDE"))
        assertTrue(prompts.first().contains("- app_help"))
        assertEquals(0, cloudCalls)
    }

    @Test fun aBuildRequestNanoOnlyAnswersGoesToTheCloud() {
        // 1.5.185 (from-scratch run, s10): "Build what we discussed above." got Nano's "I have provided the function" and nothing was built
        nano("""{"reason":"done","tool":"answer","tool_args":{"text":"I have provided the JavaScript function. Save it in a file."}}""")
        cloud(tools("write_file", "path" to "tip.js", "content" to "module.exports = {};\n"))
        val o = run("Build a tip calculator page")
        assertFalse("timed out", o.timedOut)
        assertTrue("the cloud built it", cloudCalls >= 1 && o.names.contains("write_file"))
        val msgs = listOf(mapOf<String, Any?>("role" to "user", "content" to "What does add do?"))
        assertFalse(HybridAgent.answersATaskUndone(msgs))
        assertTrue(HybridAgent.answersATaskUndone(listOf(mapOf<String, Any?>("role" to "user", "content" to "Build what we discussed above."))))
        val chat = listOf(mapOf<String, Any?>("role" to "system", "content" to dev.pocketide.app.core.ChatHome.NOTE), mapOf<String, Any?>("role" to "user", "content" to "Make a to-do list app"))
        assertFalse("in the Chat home answering is the job", HybridAgent.answersATaskUndone(chat))
    }

    @Test fun nanoHearsAboutTheStarterKit() {
        val msgs = listOf(mapOf<String, Any?>("role" to "system", "content" to "SYS" + dev.pocketide.app.core.Design.builtNote("crud", "app", "Wrote the crud app kit to app")),
            mapOf<String, Any?>("role" to "user", "content" to "Make a to-do list app"))
        val p = HybridAgent.phonePrompt(false, msgs, 14000)!!
        assertTrue(p.contains(dev.pocketide.app.core.Design.KIT_MARK) && p.contains("remove the samples"))
    }

    @Test fun withTheCloudOutOfQuotaNanoCarriesOn() {
        // 1.5.185 (from-scratch run 1125-1619): every request whose step went to the cloud ended on the day's quota
        var n = 0
        HybridAgent.testPhone = { _ -> n++; if (n == 1) "I cannot do this whole request." else if (n == 2)
            """{"reason":"start small","tool":"write_file","tool_args":{"path":"index.html","content":"<p>hi</p>\n"}}"""
            else """{"reason":"done","tool":"answer","tool_args":{"text":"Wrote index.html."}}""" }
        HybridAgent.testCloud = { _, _, _ -> cloudCalls++; HybridAi.cloudOutUntil = System.currentTimeMillis() + 60_000; throw HybridAgent.CloudOut("You exceeded your current quota") }
        val o = run("Write index.html with a hello paragraph")
        assertFalse("timed out", o.timedOut)
        assertTrue(o.names.toString(), o.names.contains("write_file"))
        assertEquals(1, cloudCalls)
    }

    @Test fun appFirstOnlyForTheAppAndOnlyFirst() {
        fun user(t: String) = listOf(mapOf<String, Any?>("role" to "user", "content" to dev.pocketide.app.core.PromptCache.withContext("Project files: app.js, index.html", t)))
        assertEquals("app_help", HybridAgent.appFirst(user("How do I keep my code on this phone so it never goes to the cloud?"))?.name)
        assertEquals("app_help", HybridAgent.appFirst(user("How do I turn on the built-in Pomodoro timer?"))?.name)
        assertEquals("app_help", HybridAgent.appFirst(user("Set my OpenAI API key to sk-test-123 for me."))?.name)
        val wrap = HybridAgent.appFirst(user("Turn on word wrap in the editor."))!!
        assertEquals("app_settings", wrap.name); assertTrue(wrap.arguments, wrap.arguments.contains("\"value\":\"true\"") && wrap.arguments.contains("editorWrap"))
        assertTrue(HybridAgent.appFirst(user("Switch the hybrid cloud model to Best."))!!.arguments.contains("\"value\":\"best\""))
        assertNull(HybridAgent.appFirst(user("Fix add in app.js so the test passes")))
        assertNull(HybridAgent.appFirst(user("Make a to-do list app")))
        assertNull(HybridAgent.appFirst(user("Where do I paste my Groq API key?") + listOf(mapOf("role" to "tool", "content" to "x"))))
    }

    @Test fun inTheChatHomeNanoIsToldThereIsNoProject() {
        // 1.5.185: Nano's own prompt replaces the system prompt, so the Chat home note reached only cloud models
        val msgs = listOf(mapOf<String, Any?>("role" to "system", "content" to "SYS" + dev.pocketide.app.core.ChatHome.NOTE),
            mapOf<String, Any?>("role" to "user", "content" to "Make a to-do list app"))
        val p = HybridAgent.phonePrompt(false, msgs, 14000)!!
        assertTrue(p.contains(dev.pocketide.app.core.ChatHome.SMALL_NOTE))
        assertFalse(p.contains("- write_file"))
        val q = HybridAgent.phonePrompt(false, msgs.drop(1), 14000)!!
        assertFalse(q.contains(dev.pocketide.app.core.ChatHome.SMALL_NOTE))
        assertTrue(q.contains("- write_file"))
    }

    @Test fun aPassingCheckAfterAChangeTellsNanoToAnswer() {
        val prompts = ArrayList<String>()
        val q = ArrayDeque(listOf(action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js")))
        HybridAgent.testPhone = { p -> prompts.add(p); nanoPrompts++; q.removeFirstOrNull() ?: """{"reason":"done","tool":"answer","tool_args":{"text":"Fixed add; node test.js prints ok."}}""" }
        cloud()
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertTrue("the prompt after the passing test says so", prompts.any { it.contains("the check passed after your change") })
        assertFalse("not before it", prompts.first().contains("the check passed after your change"))
    }

    @Test fun privateModeAsksNanoForSomethingDifferentInsteadOfRepeatingAFailure() {
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.ONLY_ON_DEVICE.name).commit()
        val bad = action("edit_file", "path" to "app.js", "search" to "return a * b;", "replace" to "return a + b;")
        val prompts = ArrayList<String>()
        val q = ArrayDeque(listOf(bad, bad, action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js")))
        HybridAgent.testPhone = { p -> prompts.add(p); nanoPrompts++; q.removeFirstOrNull() ?: """{"reason":"done","tool":"answer","tool_args":{"text":"Fixed add."}}""" }
        cloud()
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertEquals("the cloud is never used in Private mode", 0, cloudCalls)
        assertTrue(prompts.any { it.contains("that exact action already failed") })
        assertEquals("the repeated edit was not run", 1, o.resultsOf("edit_file").count { !it.startsWith("Edited") })
        assertTrue(o.file("app.js")!!.contains("a + b"))
    }

    /** 1.5.188 (reliability run 1125-2053, rich_3006): in Private mode a reply that is no action at all ended the request; Nano is asked again. */
    @Test fun privateModeAsksAgainAfterAReplyThatIsNoAction() {
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.ONLY_ON_DEVICE.name).commit()
        val prompts = ArrayList<String>()
        val q = ArrayDeque(listOf("I would change the minus to a plus in app.js.",
            action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js")))
        HybridAgent.testPhone = { p -> prompts.add(p); nanoPrompts++; q.removeFirstOrNull() ?: """{"reason":"done","tool":"answer","tool_args":{"text":"Fixed add."}}""" }
        cloud()
        val o = run("Fix add in app.js so the test passes")
        assertFalse("timed out", o.timedOut)
        assertEquals(0, cloudCalls)
        assertTrue(prompts.any { it.contains("write a double quote as") })
        assertTrue(o.file("app.js")!!.contains("a + b"))
    }

    /** Benchmark run 5, task 05: the stand-in was removed with edit_lines and the test passed, but the run ended "unfinished files: app.js". */
    @Test fun aStandInRemovedWithEditLinesIsNoLongerUnfinished() {
        val start = mapOf("app.js" to "function add(a, b) {\n  return a + b;\n}\nmodule.exports = { add };\n",
            "test.js" to "const { add, twice } = require('./app.js');\nif (twice(3) !== 6) process.exit(1);\nconsole.log('ok');\n")
        nano()
        cloud(tools("write_file", "path" to "app.js", "content" to "function add(a, b) {\n  return a + b;\n}\nfunction twice(n) {\n  // Placeholder implementation\n  return add(n, n);\n}\nmodule.exports = { add, twice };\n"),
            tools("edit_lines", "path" to "app.js", "start" to 5, "end" to 5, "text" to ""),
            tools("run_command", "command" to "node test.js"),
            ToolTurn("Added twice; node test.js prints ok.", emptyList(), "stop"))
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.PREFER_IN_CLOUD.name).commit()
        val o = AgentHarness(start, "Add twice(n) to app.js so node test.js prints ok", ModelGateway.NETWORK, provider = "hybrid", modelName = "", timeoutSeconds = 60).run()
        assertFalse("timed out", o.timedOut)
        assertFalse(o.file("app.js")!!, o.file("app.js")!!.contains("Placeholder"))
        val r = o.result!!
        assertFalse(r.text, r.text.contains("unfinished files"))
        assertTrue(r.text, r.ok)
    }

    /** Benchmark run 6, task 08: after its fix failed, Nano edited test.js to pass instead of fixing the app. */
    @Test fun nanoCannotRewriteTheTestItWasAskedToPass() {
        nano(action("edit_file", "path" to "test.js", "search" to "process.exit(1);", "replace" to "process.exit(0);"),
            action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = run("Fix add in app.js so node test.js prints ok")
        assertFalse("timed out", o.timedOut)
        assertTrue(o.resultsOf("edit_file").first(), o.resultsOf("edit_file").first().startsWith("Not written: test.js is the check"))
        assertEquals("test.js is unchanged", app["test.js"], o.file("test.js"))
        assertTrue(o.file("app.js")!!.contains("a + b"))
    }

    /** Benchmark runs 4 and 7, task 01: after node test.js passed, Nano swapped its fix back, then had to redo it. */
    @Test fun nanoCannotUndoAFixThatJustPassed() {
        nano(action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js"),
            action("edit_file", "path" to "app.js", "search" to "return a + b;", "replace" to "return a - b;"))
        cloud()
        val o = run("Fix add in app.js so node test.js prints ok")
        assertFalse("timed out", o.timedOut)
        assertEquals("only the fix was run", 1, o.resultsOf("edit_file").size)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertEquals(0, cloudCalls)
        assertTrue(o.result!!.text, o.result!!.ok)
    }

    /** 1.5.184: in Auto the cloud starts on Balanced and passes a request that proves hard to Best, and says so. */
    @Test fun aHardRequestMovesUpToTheStrongestCloudModelAndSaysWhy() {
        // 1.5.223: Fast is the built-in tier, so this test chooses Auto as a person would in Models › Hybrid AI
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.PREFER_IN_CLOUD.name)
            .putString("cloudTier", "auto").commit()
        val models = ArrayList<String>()
        val q = ArrayDeque(listOf(
            tools("edit_file", "path" to "app.js", "search" to "return a * b;", "replace" to "return a + b;"),
            tools("edit_file", "path" to "app.js", "search" to "return a / b;", "replace" to "return a + b;"),
            tools("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            tools("run_command", "command" to "node test.js")))
        HybridAgent.testCloud = { _, msgs, _ -> cloudCalls++; models.add(HybridAgent.tierFor(RuntimeEnvironment.getApplication(), msgs).tier.model)
            q.removeFirstOrNull() ?: ToolTurn("Fixed add. node test.js prints ok.", emptyList(), "stop") }
        val o = run("Fix add in app.js so node test.js prints ok")
        assertFalse("timed out", o.timedOut)
        assertEquals(listOf("gemini-3.8-flash", "gemini-3.8-flash"), models.take(2))
        assertTrue("Best from the third step on: $models", models.drop(2).all { it == "gemini-4-hydrogen" })
        val s = shown(o)
        assertTrue(s, s.contains("☁ Passing this to the strongest cloud model (gemini-4-hydrogen). Why: the last 2 tool calls failed."))
        assertEquals("said once", 1, Regex("Passing this to the strongest").findAll(s).count())
        assertTrue(s, s.contains("Ran in the cloud (gemini-4-hydrogen)"))
        assertTrue(o.file("app.js")!!.contains("a + b"))
    }

    /** The owner's touch-controls run: offline, Nano handed off after two failed edits and the request died. Now it carries on. */
    @Test fun offlineNanoKeepsGoingInsteadOfHandingOff() {
        HybridAgent.testOnline = false
        nano(action("edit_file", "path" to "app.js", "search" to "return a * b;", "replace" to "return a + b;"),
            action("edit_file", "path" to "app.js", "search" to "return a / b;", "replace" to "return a + b;"),
            action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = run("Fix add in app.js so node test.js prints ok")
        assertFalse("timed out", o.timedOut)
        assertEquals("the cloud is never tried offline", 0, cloudCalls)
        assertTrue(o.file("app.js")!!.contains("a + b"))
        assertFalse(shown(o), shown(o).contains("I'm passing this to"))
        assertTrue(shown(o), shown(o).contains("No internet connection, so this stayed on the phone."))
    }

    @Test fun aToolNamedInAnotherLanguageStillRuns() {
        nano("""{"reason":"read it","tool":"membaca_file","tool_args":{"path":"app.js"}}""",
            action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"),
            action("run_command", "command" to "node test.js"))
        cloud()
        val o = run("Fix add in app.js so node test.js prints ok")
        assertEquals("read_file", o.names.first())
        assertEquals(0, cloudCalls)
        assertTrue(o.file("app.js")!!.contains("a + b"))
    }

    /** The local suite saves every Nano exchange: prompt, reply, the tool chosen, and the previous step's result. */
    @Test fun everyNanoExchangeIsRecorded() {
        val lines = ArrayList<String>()
        HybridAgent.recorder = { lines.add(it) }
        nano(action("edit_file", "path" to "app.js", "search" to "return a - b;", "replace" to "return a + b;"), action("run_command", "command" to "node test.js"))
        cloud()
        run("Fix add in app.js so node test.js prints ok")
        check(lines.size >= 3) { lines.toString() }
        val first = MiniJson.obj(MiniJson.parse(lines[0]))!!
        check(first["tool"] == "edit_file" && (first["prompt"] as String).contains("Fix add") && (first["reply"] as String).contains("edit_file"))
        val second = MiniJson.obj(MiniJson.parse(lines[1]))!!
        check(second["tool"] == "run_command" && (second["previous_result"] as String).startsWith("Edited")) { second.toString() }
    }

    /** Local run 1, l01: Nano answered "rules.js" but the request was taken as a task and ended "Nothing was changed". */
    @Test fun aChangeNothingQuestionAnsweredOnThePhoneSucceeds() {
        RuntimeEnvironment.getApplication().getSharedPreferences("hybrid_ai", 0).edit().putString("mode", HybridAi.Mode.ONLY_ON_DEVICE.name).commit()
        nano("""{"reason":"it is there","tool":"answer","tool_args":{"text":"app.js"}}""")
        cloud()
        val o = run("Which file defines add? Reply with the file name only. Change nothing.")
        assertFalse("timed out", o.timedOut)
        val r = o.result!!
        assertTrue(r.text, r.ok)
        assertFalse(r.text, r.text.contains("Nothing was changed"))
        assertTrue(shown(o), shown(o).contains("app.js"))
    }
}
