package com.example.travelplanner

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.travelplanner.utilities.Constants
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore

class LoginActivity : AppCompatActivity() {

    private fun signIn() {// Choose authentication providers
        val providers = arrayListOf(
            AuthUI.IdpConfig.EmailBuilder().build()

        )

        // Create and launch sign-in intent
        val signInIntent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setLogo(R.drawable.ic_launcher_background)
            .setAvailableProviders(providers)
            .setTheme(R.style.Theme_Travelplanner)
            .build()
        signInLauncher.launch(signInIntent)
    }


    // See: https://developer.android.com/training/basics/intents/result
    private val signInLauncher = registerForActivityResult(
        FirebaseAuthUIActivityResultContract(),
    ) { res ->
        this.onSignInResult(res)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (FirebaseAuth.getInstance().currentUser == null)
            signIn()
        else {
            Toast
                .makeText(
                    this,
                    "Hello ${FirebaseAuth.getInstance().currentUser?.displayName}",
                    Toast.LENGTH_LONG
                )
                .show()
            ensureUserDoc()
            transactToNextScreen()
        }
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        val response = result.idpResponse
        if (result.resultCode == RESULT_OK) {
            // Successfully signed in
            val user = FirebaseAuth.getInstance().currentUser
            ensureUserDoc()
            transactToNextScreen()
        } else {
            // Sign in failed. If response is null the user canceled the
            // sign-in flow using the back button. Otherwise check
            // response.getError().getErrorCode() and handle the error.

            Toast
                .makeText(
                    this,
                    "Error: Failed logging in!",
                    Toast.LENGTH_LONG
                )
                .show()
            signIn()
        }
    }

    private fun transactToNextScreen() {
        startActivity(
            Intent(this, FirestoreActivity::class.java)

        )
        finish()
    }

    private fun ensureUserDoc() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val uid = user.uid
        val email = user.email ?: return

        val data = hashMapOf(
            "email" to email,
            "displayName" to (user.displayName ?: "")
        )

        Firebase.firestore
            .collection(Constants.FIRESTORE.USERS_REF) // "users"
            .document(uid)
            .set(data, SetOptions.merge())
    }
}