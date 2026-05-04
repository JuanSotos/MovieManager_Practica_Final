package com.juan.moviemanager.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FavoritesRepository {

    private val db get() = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid

    private fun favoritesRef() = uid?.let {
        db.collection("users").document(it).collection("favorites")
    }

    fun addFavorite(
        movieId: Int,
        title: String,
        posterPath: String?,
        backdropPath: String?,
        voteAverage: Double,
        releaseDate: String?,
        overview: String,
        originalLanguage: String?,
        onDone: (Boolean) -> Unit
    ) {
        val ref = favoritesRef() ?: return onDone(false)
        val data = hashMapOf(
            "id" to movieId,
            "title" to title,
            "posterPath" to posterPath,
            "backdropPath" to backdropPath,
            "voteAverage" to voteAverage,
            "releaseDate" to releaseDate,
            "overview" to overview,
            "originalLanguage" to originalLanguage,
            "createdAt" to System.currentTimeMillis()
        )
        ref.document(movieId.toString())
            .set(data)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun removeFavorite(movieId: Int, onDone: (Boolean) -> Unit) {
        val ref = favoritesRef() ?: return onDone(false)
        ref.document(movieId.toString())
            .delete()
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun isFavorite(movieId: Int, onResult: (Boolean) -> Unit) {
        val ref = favoritesRef() ?: return onResult(false)
        ref.document(movieId.toString())
            .get()
            .addOnSuccessListener { onResult(it.exists()) }
            .addOnFailureListener { onResult(false) }
    }

    fun getAllFavorites(onResult: (List<FavoriteMovieFirebase>) -> Unit) {
        val ref = favoritesRef() ?: return onResult(emptyList())
        ref.orderBy("title").get()
            .addOnSuccessListener { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    val id = (doc.getLong("id") ?: return@mapNotNull null).toInt()
                    FavoriteMovieFirebase(
                        id = id,
                        title = doc.getString("title") ?: "",
                        overview = doc.getString("overview") ?: "",
                        posterPath = doc.getString("posterPath"),
                        backdropPath = doc.getString("backdropPath"),
                        voteAverage = doc.getDouble("voteAverage") ?: 0.0,
                        releaseDate = doc.getString("releaseDate"),
                        originalLanguage = doc.getString("originalLanguage")
                    )
                }
                onResult(list)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }
}

data class FavoriteMovieFirebase(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val releaseDate: String?,
    val originalLanguage: String?
)