package dev.pocketide.app.core

/**
 * A chat with no project (1.5.125, phase 5 of ROADMAP-HANDOFF.md): talk to the assistant the way you would in the Claude or Copilot
 * app, about anything, without opening or making a project. It is a hidden project folder (Projects.CHAT, its name starts with a dot
 * so no project list shows it), so chats, history, models, attachments and "Continue" work exactly as in a project. The assistant
 * only reads there (Ask mode, fixed); "Build this" turns the conversation into a new project.
 *
 * Also: search across the chats of every project, as the Claude app searches all conversations. Pure logic.
 */
object ChatHome {
    const val LABEL = "Chat (no project)"

    /** The start of [NOTE], by which HybridAgent knows a request comes from the Chat home. */
    const val LABEL_NOTE = "This is a general chat with no project open."

    /** Added to the assistant's instructions in the Chat home. */
    const val NOTE = "\n\nThis is a general chat with no project open. Answer the person directly and fully, about anything, as a helpful " +
        "assistant would: explain, compare, write code or text in your reply, and use web search when it is available and the answer depends on " +
        "current facts. You can also work on the person's projects with the projects tool: list them, read and search any of them, copy files " +
        "and folders from one project to another, make a branch and commit in a project. When they name a project (\"my empty-project-10\"), " +
        "find it with action list and do what they asked there; never say it is not possible. For building something new from this chat, " +
        "they can tap \"Build this\" to turn the conversation into a project."

    /** The files of the Chat home's folder that [conversation] names (by path or file name), 1.5.185: the rest are not sent as context. */
    fun named(files: List<ProjectFile>, conversation: String): List<ProjectFile> {
        val c = conversation.lowercase()
        return files.filter { f -> val p = f.path.lowercase(); c.contains(p) || (p.substringAfterLast('/').length >= 5 && c.contains(p.substringAfterLast('/'))) }
    }

    /**
     * For Gemini Nano in the Chat home (1.5.185): small local model mode replaces the system prompt, so Nano never saw [NOTE], took
     * the chat for a project and tried to write files, which the Chat home refuses. It gets this instead, and no tools that change files.
     */
    const val SMALL_NOTE = "This is a chat with NO project: nothing can be written or run here. Answer in your reply with tool \"answer\": " +
        "explain, plan, or give short code in the text. If the person wants something built, say what it will have and tell them to tap " +
        "the Chat chip, then Build this as a project."

    /** The small-model tools that change files or run commands, left out in the Chat home. */
    val SMALL_WRITES = setOf("write_file", "edit_lines", "edit_file", "run_command", "app_settings")

    /** True when [text] names one of [projects] (loosely: "empty project 10" names Empty-project-10), 1.5.168. */
    fun namesProject(text: String, projects: List<String>): Boolean {
        val t = text.lowercase().replace(Regex("[^a-z0-9]"), "")
        if (projects.any { p -> val k = p.lowercase().replace(Regex("[^a-z0-9]"), ""); k.length >= 4 && t.contains(k) }) return true
        // 1.5.170: part of a name ("my scape project" for 2009scape-project): a distinctive word of the message inside a project's name
        val words = Regex("[a-z0-9]{4,}").findAll(text.lowercase()).map { it.value }.filter { it !in COMMON }.toSet()
        return projects.any { p ->
            val k = p.lowercase().replace(Regex("[^a-z0-9]"), "")
            val parts = Regex("[a-z]{4,}|[0-9]{2,}").findAll(p.lowercase()).map { it.value }.filter { it !in COMMON }.toList()
            words.any { w -> parts.any { it == w } || (w.length >= 5 && k.contains(w)) }
        }
    }

    private val COMMON = setOf("project", "projects", "file", "files", "folder", "folders", "this", "that", "these", "those", "with", "from",
        "into", "make", "made", "take", "copy", "move", "branch", "chat", "code", "game", "games", "work", "working", "please", "also", "able",
        "test", "tests", "data", "new", "empty", "main", "home", "app", "apps", "page", "site", "web", "then", "them", "they", "what", "want",
        "need", "have", "your", "mine", "just", "like", "some", "more", "over", "only", "when", "where", "which", "about", "there", "here")

    /** The empty Chat home (1.5.127): it showed the project chat's "Changes appear as cards…" and "Add a dark mode toggle". */
    const val EMPTY = "Ask anything: explain, compare, plan, or write code and text in the reply. It can also work on your projects by name: " +
        "read them, copy files between them, make a branch. To build something new, tap the mode chip and Build this as a project."
    val STARTERS = listOf("Explain how HTTP caching works", "Compare SQLite and IndexedDB for a small web app", "Write a regex that matches email addresses")

    /** The new project's name, from the chat's title. */
    fun projectName(title: String): String =
        title.replace(Regex("""[^A-Za-z0-9 _-]"""), " ").trim().replace(Regex("""\s+"""), " ").take(40).ifBlank { "New project" }

    /**
     * 1.5.210: a request to make something (a game, app, page, script…). In the chat with no project it can only be talked about, so
     * the owner's "Make a snake game in one HTML file…" ended "Not done (read-only): write index.html"; it is offered as a project.
     */
    fun isBuildRequest(text: String): Boolean = Regex("""(?is)^\s*(?:please\s+|can you\s+|could you\s+)?(?:make|build|create|write|code|generate)\b.{0,120}?\b(?:game|app|website|web ?page|page|html|site|script|program|tool|calculator|clock|timer|tracker|to-?do|dashboard|bot|extension|project|clone|remake|rpg|mmo|mmorpg|simulator|emulator|engine|world|server|api|library|editor|player|viewer|prototype|demo|quiz|puzzle|platformer|shooter)s?\b""").containsMatchIn(text)

    /**
     * 1.5.226: the project of [projects] that [text] names in full ("add a dark mode to my snake game" names "Snake game"), the
     * longest when several fit, or null. Stricter than [namesProject]: it decides where a change is offered, so a loose match on
     * one shared word is not enough.
     */
    fun projectNamed(text: String, projects: List<String>): String? {
        val t = text.lowercase().replace(Regex("[^a-z0-9]"), "")
        return projects.filter { p -> val k = p.lowercase().replace(Regex("[^a-z0-9]"), ""); k.length >= 4 && t.contains(k) }
            .maxByOrNull { it.length }
    }

    /**
     * 1.5.226: a request to change something (as opposed to a question). In the chat with no project, one that names a project is
     * offered there, with the person's say-so; before, the chat could only answer that it could not change files.
     */
    fun isChangeRequest(text: String): Boolean =
        Regex("""(?is)^\s*(?:please\s+|can you\s+|could you\s+)?(?:add|change|fix|update|edit|improve|modify|put|remove|delete|rename|refactor|document|write|create|make|build|give|turn|replace|restyle|style)\b""").containsMatchIn(text)

    /** Typed for the person after "Build this", in the new project's chat: the conversation above is the request. */
    const val BUILD_REQUEST = "Build what we discussed above."

    class Hit(val project: String, val chatId: String, val title: String, val snippet: String, val updated: Long)

    /**
     * The chats in [chats] (project name, chat) that contain every word of [query], titles first, then newest first, each with a
     * short piece of text around the first match. An empty query lists the newest chats of every project.
     */
    fun search(chats: List<Pair<String, ChatSession>>, query: String, max: Int = 60): List<Hit> {
        val words = query.lowercase().split(Regex("""\s+""")).filter { it.isNotBlank() }
        val hits = chats.mapNotNull { (project, c) ->
            val body = c.entries.joinToString("\n") { typed(it.content) }
            val all = (c.title + "\n" + body).lowercase()
            if (!words.all { all.contains(it) }) return@mapNotNull null
            val inTitle = words.isNotEmpty() && words.all { c.title.lowercase().contains(it) }
            Triple(Hit(project, c.id, c.title, snippet(body, words), c.updated), inTitle, c.updated)
        }
        return hits.sortedWith(compareBy<Triple<Hit, Boolean, Long>>({ !it.second }, { -it.third })).take(max).map { it.first }
    }

    private val APP_ADDED = listOf("\n\nThe person approved this list of requirements", "\n\nWork only inside the folder \"")

    /** A saved message without the text the app added after the person's own words (1.5.172: search showed "The person approved…"). */
    fun typed(content: String): String {
        val at = APP_ADDED.map { content.indexOf(it) }.filter { it > 0 }.minOrNull() ?: return content
        return content.substring(0, at)
    }

    /** About 120 characters around the first word found, on one line. */
    fun snippet(text: String, words: List<String>): String {
        val flat = text.replace(Regex("""\s+"""), " ").trim()
        val at = words.map { flat.lowercase().indexOf(it) }.filter { it >= 0 }.minOrNull() ?: 0
        val from = (at - 40).coerceAtLeast(0)
        val to = (from + 120).coerceAtMost(flat.length)
        return (if (from > 0) "…" else "") + flat.substring(from, to) + (if (to < flat.length) "…" else "")
    }

    fun projectLabel(name: String, chatKey: String): String = if (name == chatKey) LABEL else name
}
