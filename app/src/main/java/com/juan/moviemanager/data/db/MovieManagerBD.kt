package com.juan.moviemanager.data.db

import android.content.Context
import androidx.room.*

// Entity: representa la tabla de favoritos
@Entity
data class FavoriteMovie(
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "overview") val overview: String,
    @ColumnInfo(name = "posterPath") val posterPath: String?,
    @ColumnInfo(name = "backdropPath") val backdropPath: String?,
    @ColumnInfo(name = "voteAverage") val voteAverage: Double,
    @ColumnInfo(name = "releaseDate") val releaseDate: String?,
    @ColumnInfo(name = "originalLanguage") val originalLanguage: String?
) {
    @PrimaryKey var id: Int = 0
}

// DAO: acciones sobre la tabla
@Dao
interface FavoriteDAO {

    @Query("Select * from FavoriteMovie")
    fun selectAll(): List<FavoriteMovie>

    @Query("Select * from FavoriteMovie Where id = :movieId")
    fun getById(movieId: Int): List<FavoriteMovie>

    @Query("Delete from FavoriteMovie Where id = :movieId")
    fun deleteById(movieId: Int)

    @Insert
    fun insert(movie: FavoriteMovie): Long

    @Delete
    fun delete(movie: FavoriteMovie)
}

// RoomDatabase: base de datos que engloba Entity y DAO
@Database(entities = [FavoriteMovie::class], version = 1, exportSchema = false)
abstract class MovieManagerBD : RoomDatabase() {
    abstract fun favoriteDAO(): FavoriteDAO

    companion object DatabaseBuilder {
        private var INSTANCE: MovieManagerBD? = null

        fun getInstance(context: Context): MovieManagerBD {
            if (INSTANCE == null) synchronized(MovieManagerBD::class) {
                INSTANCE = buildRoomDB(context)
            }
            return INSTANCE!!
        }

        private fun buildRoomDB(contexto: Context) =
            Room.databaseBuilder(
                contexto.applicationContext, MovieManagerBD::class.java, "moviemanager.db"
            ).build()
    }
}
