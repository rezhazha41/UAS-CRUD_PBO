package com.app.library

import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.stage.Stage

class HelloApplication : Application() {
    override fun start(stage: Stage) {
        try {
            // Initialize Database
            DatabaseConnection.initializeTables()

            // Load login screen
            val fxmlUrl = javaClass.classLoader.getResource("com/app/library/login-view.fxml")
                ?: throw Exception("login-view.fxml tidak ditemukan!")

            val fxmlLoader = FXMLLoader(fxmlUrl)
            val root = fxmlLoader.load<javafx.scene.Parent>()

            val scene = Scene(root, 820.0, 480.0)

            // Load CSS
            val cssUrl = javaClass.classLoader.getResource("com/app/library/styles.css")
            if (cssUrl != null) {
                scene.stylesheets.add(cssUrl.toExternalForm())
            }

            stage.title = "Sistem Peminjaman Buku - Masuk"
            stage.scene = scene
            stage.show()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

fun main() {
    Application.launch(HelloApplication::class.java)
}
