package model

import android.R
import org.json.JSONArray
import org.json.JSONObject

data class ApiResponse (
    val success: Boolean,
    val message: String,
    val data: User?,
    val token: String? = null
)