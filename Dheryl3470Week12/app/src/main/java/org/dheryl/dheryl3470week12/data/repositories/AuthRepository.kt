package org.dheryl.dheryl3470week12.data.repositories

interface AuthRepository {
    /**
     * Creates an account with email and password.
     * Returns true when a session was created (email confirmation is off),
     * and false when the user must confirm the email first.
     */
    suspend fun signUp(email: String, password: String): Boolean


    suspend fun signIn(email: String, password: String)


    suspend fun signOut()


    /** Email of the signed-in user, or null when nobody is signed in. */
    fun currentUserEmail(): String?
}
