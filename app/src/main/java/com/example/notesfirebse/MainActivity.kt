package com.example.notesfirebse

import android.app.ComponentCaller
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class MainActivity : AppCompatActivity() {

    lateinit var googleSignIn: Button
    @Suppress("DEPRECATION")
    lateinit var googleSignInClient: GoogleSignInClient

    lateinit var firebaseAuth: FirebaseAuth
    private val RC_SIGN_IN=100
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        googleSignIn = findViewById(R.id.google_signin_btn)
        firebaseAuth=FirebaseAuth.getInstance()
        checkUser()
        @Suppress("DEPRECATION")
        val googleSignInOption = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("552547128824-6hdof8ntki469bdcqcl68qkbqmsu144q.apps.googleusercontent.com")
            .requestEmail()
            .build()

        @Suppress("DEPRECATION")
        googleSignInClient= GoogleSignIn.getClient(this,googleSignInOption)

        googleSignIn.setOnClickListener {
            //use googlesignInClient to access special Intent(signInIntent) that can show select googlr ac window
            val intent = googleSignInClient.signInIntent
            @Suppress("DEPRECATION")
            //startActivityForResult() must know what activity or screen to open —
            //so that information is inside the intent var.
            startActivityForResult(intent,RC_SIGN_IN)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            RC_SIGN_IN -> {
                val accountTask = GoogleSignIn.getSignedInAccountFromIntent(data)
                try {
                    val account = accountTask.getResult(ApiException::class.java)
                    firebaseAuthWithGoogleAccount(account)
                } catch (e: Exception) {
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                }
            }
    }

}
    private fun firebaseAuthWithGoogleAccount(account: GoogleSignInAccount) {

        val credential = GoogleAuthProvider.getCredential(account!!.idToken,null)

        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener {

                startActivity(Intent(this, NoteActivity::class.java))
                overridePendingTransition(0,0)
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this,it.message,Toast.LENGTH_SHORT).show()
            }

    }
    private fun checkUser() {

        val firebaseUser = firebaseAuth.currentUser
        if(firebaseUser!=null){
            startActivity(Intent(this, NoteActivity::class.java))
            overridePendingTransition(0,0)
            finish()

        }
        else{
            firebaseAuth.signOut()
        }
    }


}


