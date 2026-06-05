package com.vectrix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vectrix.editor.EditorScreen
import com.vectrix.editor.EditorViewModel
import com.vectrix.storage.SvgFileRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VectrixApp() }
    }
}

@Composable
fun VectrixApp(viewModel: EditorViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val repository = remember(context) { SvgFileRepository(context.contentResolver) }

    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            repository.readText(uri)
                .onSuccess(viewModel::importSvg)
                .onFailure { viewModel.showError(it.message ?: "Unable to open SVG.") }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/svg+xml")) { uri ->
        if (uri != null) {
            val svg = viewModel.exportSvg()
            if (svg == null) {
                viewModel.showError("No document to export.")
            } else {
                repository.writeText(uri, svg)
                    .onSuccess { viewModel.markSaved() }
                    .onFailure { viewModel.showError(it.message ?: "Unable to export SVG.") }
            }
        }
    }

    VectrixTheme {
        EditorScreen(
            state = state,
            viewModel = viewModel,
            onOpen = { openLauncher.launch(arrayOf("image/svg+xml", "text/xml", "application/xml")) },
            onExport = { exportLauncher.launch("vectrix.svg") },
            onSave = { exportLauncher.launch("vectrix.svg") },
        )
    }
}
