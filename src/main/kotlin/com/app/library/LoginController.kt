package com.app.library

import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Node
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.PasswordField
import javafx.scene.control.TextField
import javafx.scene.control.Alert
import javafx.stage.Stage

class LoginController {

    @FXML
    private lateinit var txtUsername: TextField

    @FXML
    private lateinit var txtPassword: PasswordField
    
    @FXML
    private lateinit var txtVisiblePassword: TextField

    @FXML
    private lateinit var btnTogglePassword: javafx.scene.control.Button

    @FXML
    private lateinit var btnLogin: javafx.scene.control.Button

    private val CORRECT_USERNAME = "admin"
    private val CORRECT_PASSWORD = "admin"

    @FXML
    fun initialize() {
        // Sync password fields
        txtVisiblePassword.textProperty().bindBidirectional(txtPassword.textProperty())
    }

    @FXML
    private fun handleTogglePassword() {
        if (txtVisiblePassword.isManaged) {
            // Hide password
            txtVisiblePassword.isVisible = false
            txtVisiblePassword.isManaged = false
            txtPassword.isVisible = true
            txtPassword.isManaged = true
            btnTogglePassword.text = "👁"
        } else {
            // Show password
            txtVisiblePassword.isVisible = true
            txtVisiblePassword.isManaged = true
            txtPassword.isVisible = false
            txtPassword.isManaged = false
            btnTogglePassword.text = "👁‍🗨"
        }
    }

    @FXML
    private fun handleLogin() {
        val user = txtUsername.text.trim()
        val pass = txtPassword.text

        if (user.isEmpty() || pass.isEmpty()) {
            showAlert("Validation", "Username dan password harus diisi!", Alert.AlertType.WARNING)
            return
        }

        if (user == CORRECT_USERNAME && pass == CORRECT_PASSWORD) {
            // Login berhasil, pindah ke Main window
            try {
                val fxmlLoader = FXMLLoader(javaClass.classLoader.getResource("com/app/library/main-view.fxml"))
                val root: Parent = fxmlLoader.load()

                val stage = (btnLogin.scene.window as Stage)
                val scene = Scene(root, 1200.0, 700.0)

                // Load CSS
                val cssUrl = javaClass.classLoader.getResource("com/app/library/styles.css")
                if (cssUrl != null) {
                    scene.stylesheets.add(cssUrl.toExternalForm())
                }

                stage.scene = scene
                stage.title = "Sistem Manajemen Inventaris Perpustakaan"
                stage.show()
            } catch (e: Exception) {
                e.printStackTrace()
                showAlert("Error", "Gagal membuka aplikasi: ${e.message}", Alert.AlertType.ERROR)
            }
        } else {
            showAlert("Login Gagal", "Username atau password salah!", Alert.AlertType.ERROR)
            txtUsername.clear()
            txtPassword.clear()
            txtUsername.requestFocus()
        }
    }

    private fun showAlert(title: String, message: String, type: Alert.AlertType) {
        Alert(type).apply {
            this.title = title
            this.contentText = message
            showAndWait()
        }
    }
}
