package com.example.edunas_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import model.ApiResponse
import model.User
import network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnToRegis = findViewById<Button>(R.id.btnToRegis)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        btnToRegis.setOnClickListener {
            val intent = Intent(this, register::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener {
            doLogin()
        }
    }

    private fun doLogin() {
        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)

        if (email.text.isEmpty() || password.text.isEmpty()) {
            Toast.makeText(this, "Mohon isi semua data", Toast.LENGTH_LONG).show()
            return
        }

        val user = User(
            id = null,
            username = "",
            email = email.text.toString(),
            password = password.text.toString(),
            role = ""
        )

        ApiClient.instance.login(user).enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse?>, response: Response<ApiResponse?>) {
                if (response.isSuccessful) {
                    val res = response.body()
                    if (res?.success == true) {
                        Toast.makeText(this@login, "Login berhasil!", Toast.LENGTH_SHORT).show()

                        res.token?.let { token ->
                            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                            prefs.edit()
                                .putString("token", token)
                                .putString("username", res.data?.username)
                                .putInt("user_id", res.data?.id ?: 0)
                                .apply()
                        }

                        startActivity(Intent(this@login, home::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@login, res?.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<ApiResponse?>, t: Throwable) {
                Toast.makeText(this@login, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}