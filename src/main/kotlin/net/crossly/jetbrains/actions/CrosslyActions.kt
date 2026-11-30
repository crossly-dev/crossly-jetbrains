package net.crossly.jetbrains.actions

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction

object CrosslyLinks {
    const val DOCS = "https://crossly.net/docs"
    const val NEW_TOKEN = "https://crossly.net/settings/api/tokens/new"
    const val REGISTER = "https://crossly.net/register"
}

/** Tools | Crossly | Open Crossly Docs */
class OpenDocsAction : DumbAwareAction() {
    override fun actionPerformed(e: AnActionEvent) = BrowserUtil.browse(CrosslyLinks.DOCS)
}

/** Tools | Crossly | Create API Token */
class CreateApiTokenAction : DumbAwareAction() {
    override fun actionPerformed(e: AnActionEvent) = BrowserUtil.browse(CrosslyLinks.NEW_TOKEN)
}

/** Tools | Crossly | Add Crossly MCP Server... */
class AddMcpServerAction : DumbAwareAction() {
    override fun actionPerformed(e: AnActionEvent) {
        McpServerDialog(e.project).show()
    }
}
