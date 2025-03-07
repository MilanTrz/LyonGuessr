package com.example.lyonguessr.model

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth


private lateinit var auth: FirebaseAuth
 data class User(
    val id:Number,
    val pseudo:String,
    val addresseMail:String,
    val motdepasse:String
)


