package com.vectrix.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import com.vectrix.editor.EditorState
import com.vectrix.editor.EditorToolType
import com.vectrix.editor.EditorViewModel
import com.vectrix.geometry.MatrixMath
import com.vectrix.geometry.Vec2
import com.vectrix.render.VectorRenderer.render
import com.vectrix.tools.EditorTool
import com.vectrix.tools.EllipseTool
import com.vectrix.tools.HandTool
import com.vectrix.tools.PenTool
import com.vectrix.tools.RectangleTool
import com.vectrix.tools.SelectTool
import com.vectrix.tools.ToolPreview

@Composable
fun EditorCanvas(
    state: EditorState,
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier,
) {
    val selectTool = remember { SelectTool() }
    val rectangleTool = remember { RectangleTool() }
    val ellipseTool = remember { EllipseTool() }
    val handTool = remember { HandTool() }
    val penTool = remember { PenTool() }
    var preview by remember { mutableStateOf<ToolPreview?>(null) }

    fun activeTool(): EditorTool = when (state.activeTool) {
        EditorToolType.Select -> selectTool
        EditorToolType.Rectangle -> rectangleTool
        EditorToolType.Ellipse -> ellipseTool
        EditorToolType.Pen -> penTool
        EditorToolType.Hand -> handTool
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(state.zoom, state.panOffset) {
                detectTransformGestures { _, pan, zoom, _ ->
                    viewModel.setPanZoom(
                        pan = Vec2(state.panOffset.x + pan.x, state.panOffset.y + pan.y),
                        zoom = state.zoom * zoom,
                    )
                }
            }
            .pointerInput(state.activeTool, state.zoom, state.panOffset, state.document) {
                var lastScreen = Offset.Zero
                detectDragGestures(
                    onDragStart = { offset ->
                        lastScreen = offset
                        val p = offset.toDocument(state)
                        if (state.activeTool != EditorToolType.Hand) {
                            activeTool().onDragStart(p, state, viewModel)
                            preview = activeTool().preview(state)
                        }
                    },
                    onDrag = { change, dragAmount ->
                        if (state.activeTool == EditorToolType.Hand) {
                            viewModel.setPanZoom(
                                Vec2(state.panOffset.x + dragAmount.x, state.panOffset.y + dragAmount.y),
                                state.zoom,
                            )
                        } else {
                            lastScreen = change.position
                            activeTool().onDrag(lastScreen.toDocument(state), state, viewModel)
                            preview = activeTool().preview(state)
                        }
                    },
                    onDragEnd = {
                        if (state.activeTool != EditorToolType.Hand) {
                            activeTool().onDragEnd(lastScreen.toDocument(state), state, viewModel)
                            preview = null
                        }
                    },
                    onDragCancel = { preview = null },
                )
            },
    ) {
        state.document?.let { document ->
            render(document, state.zoom, state.panOffset, state.selectedNodeIds, preview)
        }
    }
}

private fun Offset.toDocument(state: EditorState): Vec2 =
    MatrixMath.screenToDocument(Vec2(x, y), state.zoom, state.panOffset)
