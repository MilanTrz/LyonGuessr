package com.example.lyonguessr

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.firestore

class AuthViewModel: ViewModel() {
    private val auth : FirebaseAuth = FirebaseAuth.getInstance()
    private val authstate = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = authstate


    init {
        checkStatus()
    }
    fun checkStatus(){
        if (auth.currentUser == null){
            authstate.value = AuthState.Unauthentificated
        }else{
            authstate.value = AuthState.Authentificated
        }

    }
    fun login(email:String,mdp:String){
        authstate.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email,mdp)
            .addOnCompleteListener{ task ->
                if (task.isSuccessful){
                    authstate.value = AuthState.Authentificated
                }else{
                    authstate.value = AuthState.Error(task.exception?.message?:"Error lors de la connexion")
                }

            }
    }
    fun signup(email:String,mdp:String,pseudo:String){
        authstate.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email,mdp)
            .addOnCompleteListener{ task ->
                if (task.isSuccessful){
                    val user = auth.currentUser
                    val profilUpdate = userProfileChangeRequest {
                        displayName = pseudo
                    }
                    user?.updateProfile(profilUpdate)
                        ?.addOnCompleteListener({updateTask ->
                            if (updateTask.isSuccessful){
                                Log.d("FirebaseAuth","Inscription Reussi" + pseudo + user.displayName)
                                authstate.value = AuthState.Authentificated
                            }else{
                                Log.e("FirebaseAuth","Erreur",updateTask.exception)
                            }
                        })
                }else{
                    authstate.value = AuthState.Error(task.exception?.message?:"Error lors de l'inscription")
                }


            }
    }
    fun logout() {
        authstate.value = AuthState.Unauthentificated
        auth.signOut()
    }
    fun getPseudo(): String? {
        return auth.currentUser?.displayName
    }
    fun getID(): String?{
        return auth.currentUser?.uid
    }
}
sealed class AuthState{
    object Authentificated: AuthState()
    object Unauthentificated: AuthState()
    object Loading: AuthState()
    data class Error(val message:String) : AuthState()
}