package com.example.lyonguessr.model

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private lateinit var auth: FirebaseAuth
 data class User(
    val id:Number,
    val pseudo:String,
    val addresseMail:String,
    val motdepasse:String
)
    fun onCreate(pseudo:String,addresseMail: String,motdepasse: String){
        com.example.lyonguessr.auth = Firebase.auth
        auth.createUserWithEmailAndPassword(addresseMail,motdepasse)
    }


