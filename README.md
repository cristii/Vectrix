# Vectrix

Vectrix is a Kotlin Android vector graphics editor for SVG files.

This MVP uses Jetpack Compose, Compose Canvas, ViewModel/StateFlow, Material 3,
and the Android Storage Access Framework. SVG files are parsed into an internal
editable document model, rendered from that model, and exported back to SVG.

The app does not use WebView rendering and editor tools do not edit raw SVG
strings.

## MVP Scope

- Dark Material 3 editor shell.
- SVG import and export through Android SAF.
- Editable internal vector document model.
- Compose Canvas renderer.
- Select, hand, rectangle, ellipse, and placeholder pen tools.
- Bounding-box hit testing and selection outlines.
- Add, move, and style undo/redo commands.
- Focused unit tests for SVG, geometry, hit testing, and history.
