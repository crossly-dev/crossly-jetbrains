package net.crossly.jetbrains.actions

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.text.StringUtil
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Font
import java.awt.datatransfer.StringSelection
import java.awt.event.ActionEvent
import javax.swing.Action
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Shows the MCP server config for Crossly (`npx -y @crossly/mcp` with CROSSLY_PAT) in the format
 * JetBrains AI Assistant takes under Settings | Tools | AI Assistant | Model Context Protocol (MCP).
 * AI Assistant has no public API for registering a server, so the user pastes it.
 */
class McpServerDialog(private val project: Project?) : DialogWrapper(project, true) {
    init {
        title = "Add Crossly MCP Server"
        setOKButtonText("Copy JSON")
        setCancelButtonText("Close")
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout(0, JBUI.scale(8)))
        panel.add(
            JBLabel(
                "<html>1. Create an API token at crossly.net (Create API Token below).<br>" +
                    "2. Open <b>Settings | Tools | AI Assistant | Model Context Protocol (MCP)</b>, click <b>Add</b> " +
                    "and paste this JSON, with your token in place of the placeholder.<br>" +
                    "3. Click <b>OK</b>, then <b>Apply</b>. Node.js 20+ must be on the PATH (npx).</html>",
            ),
            BorderLayout.NORTH,
        )
        val json = JBTextArea(MCP_JSON).apply {
            isEditable = false
            font = Font(Font.MONOSPACED, Font.PLAIN, font.size)
            border = JBUI.Borders.empty(6)
        }
        panel.add(JBScrollPane(json), BorderLayout.CENTER)
        panel.add(
            JBLabel(
                "<html>Command-line form: <code>${StringUtil.escapeXmlEntities(MCP_CLI)}</code><br>" +
                    "On Windows, if the server does not start, use <code>npx.cmd</code> as the command.</html>",
            ),
            BorderLayout.SOUTH,
        )
        panel.preferredSize = JBUI.size(620, 380)
        return panel
    }

    override fun createLeftSideActions(): Array<Action> = arrayOf(
        object : DialogWrapperAction("Create API Token") {
            override fun doAction(e: ActionEvent?) = BrowserUtil.browse(CrosslyLinks.NEW_TOKEN)
        },
        object : DialogWrapperAction("Open MCP Settings") {
            override fun doAction(e: ActionEvent?) {
                copy(MCP_JSON)
                close(OK_EXIT_CODE)
                ShowSettingsUtil.getInstance().showSettingsDialog(project, "Model Context Protocol (MCP)")
            }
        },
    )

    override fun createActions(): Array<Action> = arrayOf(
        okAction,
        object : DialogWrapperAction("Copy Command") {
            override fun doAction(e: ActionEvent?) {
                copy(MCP_CLI)
                close(OK_EXIT_CODE)
            }
        },
        cancelAction,
    )

    override fun doOKAction() {
        copy(MCP_JSON)
        super.doOKAction()
    }

    private fun copy(text: String) = CopyPasteManager.getInstance().setContents(StringSelection(text))

    companion object {
        const val MCP_JSON = """{
  "mcpServers": {
    "crossly": {
      "command": "npx",
      "args": ["-y", "@crossly/mcp"],
      "env": {
        "CROSSLY_PAT": "<your Crossly API token>"
      }
    }
  }
}"""

        const val MCP_CLI = "CROSSLY_PAT=<your Crossly API token> npx -y @crossly/mcp"
    }
}
