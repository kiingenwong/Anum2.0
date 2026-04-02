package com.example.anum2.ar

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader

@Composable
fun ARScreen(
    modifier: Modifier = Modifier,
    modelPath: String?
) {

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val cameraNode = rememberARCameraNode(engine)

    var modelNode by remember { mutableStateOf<ModelNode?>(null) }
    var isPlaced by remember { mutableStateOf(false) }

    ARScene(
        modifier = modifier,
        engine = engine,
        cameraNode = cameraNode,

        onSessionUpdated = { _, frame ->

            if (!isPlaced && modelNode != null) {

                val width = frame.camera.textureIntrinsics.imageDimensions[0]
                val height = frame.camera.textureIntrinsics.imageDimensions[1]

                val centerX = width / 2f
                val centerY = height / 2f

                val hitResult = frame.hitTest(centerX, centerY).firstOrNull()

                hitResult?.let {

                    val anchorNode = AnchorNode(
                        engine = engine,
                        anchor = it.createAnchor()
                    )

                    modelNode?.let {
                        anchorNode.addChildNode(it)
                        isPlaced = true
                    }
                }
            }
        }
    )

    if (modelPath == null) {
        Text("No model selected")
    }

    // Load model
    LaunchedEffect(modelPath) {

        if (modelPath == null) return@LaunchedEffect

        modelPath?.let { path ->

            modelNode = ModelNode(
                modelInstance = modelLoader.createModelInstance(path),
                scaleToUnits = 0.5f
            )
        }
    }
}