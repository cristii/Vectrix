package com.vectrix.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vectrix.canvas.EditorCanvas
import com.vectrix.document.DocumentOps
import com.vectrix.document.PaintValue
import com.vectrix.document.VectorStyle

@Composable
fun EditorScreen(
    state: EditorState,
    viewModel: EditorViewModel,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onExport: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopBar(
                onNew = viewModel::newDocument,
                onOpen = onOpen,
                onSave = onSave,
                onExport = onExport,
                onUndo = viewModel::undo,
                onRedo = viewModel::redo,
                canUndo = state.canUndo,
                canRedo = state.canRedo,
            )
        },
        bottomBar = { StatusBar(state) },
    ) { padding ->
        Row(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            ToolBar(state.activeTool, viewModel::setTool)
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                EditorCanvas(state, viewModel)
            }
            PropertiesPanel(state, viewModel)
        }
    }

    state.errorMessage?.let {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            confirmButton = { TextButton(onClick = viewModel::clearError) { Text("OK") } },
            title = { Text("Vectrix") },
            text = { Text(it) },
        )
    }
}

@Composable
private fun TopBar(
    onNew: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onExport: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).background(MaterialTheme.colorScheme.surface).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(onClick = onNew) { Text("New") }
        Button(onClick = onOpen) { Text("Open") }
        Button(onClick = onSave) { Text("Save") }
        Button(onClick = onExport) { Text("Export") }
        Spacer(Modifier.weight(1f))
        Button(onClick = onUndo, enabled = canUndo) { Text("Undo") }
        Button(onClick = onRedo, enabled = canRedo) { Text("Redo") }
    }
}

@Composable
private fun ToolBar(activeTool: EditorToolType, onSelect: (EditorToolType) -> Unit) {
    Column(
        modifier = Modifier.width(96.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EditorToolType.entries.forEach { tool ->
            Button(
                onClick = { onSelect(tool) },
                enabled = activeTool != tool,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(tool.label)
            }
        }
    }
}

@Composable
private fun PropertiesPanel(state: EditorState, viewModel: EditorViewModel) {
    val node = state.document
        ?.let { document -> state.selectedNodeIds.firstOrNull()?.let { DocumentOps.findNode(document, it) } }

    Column(
        modifier = Modifier.width(248.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surface).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Properties", style = MaterialTheme.typography.titleMedium)
        if (node == null) {
            Text("No selection", color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@Column
        }
        Text(node.id, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ColorPalette("Fill", node.style.fill) { color ->
            viewModel.updateSelectedStyle(node.style.copy(fill = PaintValue.Color(color)))
        }
        ColorPalette("Stroke", node.style.stroke) { color ->
            viewModel.updateSelectedStyle(node.style.copy(stroke = PaintValue.Color(color)))
        }
        NumberField("Stroke width", node.style.strokeWidth) {
            viewModel.updateSelectedStyle(node.style.copy(strokeWidth = it.coerceAtLeast(0f)))
        }
        NumberField("Opacity", node.style.opacity) {
            viewModel.updateSelectedStyle(node.style.copy(opacity = it.coerceIn(0f, 1f)))
        }
    }
}

@Composable
private fun ColorPalette(label: String, current: PaintValue, onColor: (Long) -> Unit) {
    val colors = listOf(0xFF2DD4BF, 0xFFF59E0B, 0xFF93C5FD, 0xFFF8FAFC, 0xFF111827, 0xFFEF4444)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { color ->
                val selected = current is PaintValue.Color && current.argb == color
                IconButton(
                    onClick = { onColor(color) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(color))
                        .then(if (selected) Modifier.border(2.dp, Color.White) else Modifier),
                ) {}
            }
        }
    }
}

@Composable
private fun NumberField(label: String, value: Float, onValue: (Float) -> Unit) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            it.toFloatOrNull()?.let(onValue)
        },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun StatusBar(state: EditorState) {
    Row(
        modifier = Modifier.fillMaxWidth().height(32.dp).background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Zoom ${(state.zoom * 100).toInt()}%")
        Text("Tool ${state.activeTool.label}")
        if (state.dirty) Text("Unsaved")
    }
}
