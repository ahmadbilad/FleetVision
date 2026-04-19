package com.ahmadbilad.fleetvision.data.repository

import com.ahmadbilad.fleetvision.domain.repository.AuthRepository
import com.ahmadbilad.fleetvision.domain.util.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthResult<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Auth failed")

            // Fetch the role from Firestore
            val doc = firestore.collection("users").document(uid).get().await()
            val role = doc.getString("role") ?: "Driver" // Fallback to Driver

            AuthResult.Success(role) // Return the role!
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "An unknown error occurred during login.")
        }
    }

    override suspend fun register(fullName: String, email: String, password: String, role: String): AuthResult<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { firebaseUser ->
                val profileUpdates = userProfileChangeRequest { displayName = fullName }
                firebaseUser.updateProfile(profileUpdates).await()

                val userMap = hashMapOf(
                    "uid" to firebaseUser.uid,
                    "fullName" to fullName,
                    "email" to email,
                    "role" to role,
                    "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("users").document(firebaseUser.uid).set(userMap).await()
            }
            // Requirement 4: Sign out immediately so they must log in manually
            auth.signOut()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "An unknown error occurred during registration.")
        }
    }

    // Requirement 3: Only allow login if user exists in Firestore
    override suspend fun googleLogin(idToken: String): AuthResult<String> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: throw Exception("Auth failed")

            val doc = firestore.collection("users").document(user.uid).get().await()
            if (!doc.exists()) {
                user.delete().await()
                auth.signOut()
                return AuthResult.Error("Account not found. Please sign up with this email account first.")
            }

            // Fetch the role from Firestore
            val role = doc.getString("role") ?: "Driver"
            AuthResult.Success(role) // Return the role!
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Google Login failed.")
        }
    }

    override suspend fun googleSignUp(idToken: String, role: String): AuthResult<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: throw Exception("Auth failed")

            val docRef = firestore.collection("users").document(user.uid)
            val snapshot = docRef.get().await()

            if (!snapshot.exists()) {
                val userMap = hashMapOf(
                    "uid" to user.uid,
                    "fullName" to (user.displayName ?: "Unknown User"),
                    "email" to user.email,
                    "role" to role,
                    "createdAt" to System.currentTimeMillis()
                )
                docRef.set(userMap).await()
            } else {
                // FIX: The profile already exists from an old test!
                // Force-update the role to the newly selected one.
                docRef.update("role", role).await()
            }

            // Requirement 4: Sign out immediately so they must log in manually
            auth.signOut()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Google Sign-Up failed.")
        }
    }

    override fun logout() {
        auth.signOut()
    }


    override suspend fun sendPasswordResetEmail(email: String): AuthResult<Unit> {
        return try {
            // 1. Ask Firebase what sign-in methods this email uses
            val result = auth.fetchSignInMethodsForEmail(email).await()
            val methods = result.signInMethods ?: emptyList()

            // 2. Handle the specific scenarios
            if (methods.isEmpty()) {
                return AuthResult.Error("No account found with this email address.")
            }

            if (methods.contains("google.com") && !methods.contains("password")) {
                return AuthResult.Error("This account uses Google Sign-In. Please tap 'Sign in with Google' below.")
            }

            // 3. If they are a standard user, send the email!
            auth.sendPasswordResetEmail(email).await()
            AuthResult.Success(Unit)

        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Failed to process password reset request.")
        }
    }
}