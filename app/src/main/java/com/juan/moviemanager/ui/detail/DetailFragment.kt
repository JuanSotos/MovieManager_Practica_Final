package com.juan.moviemanager.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.juan.moviemanager.data.db.FavoriteMovie
import com.juan.moviemanager.data.db.MovieManagerBD
import com.juan.moviemanager.data.model.Movie
import com.juan.moviemanager.databinding.FragmentDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailFragment : Fragment() {

    private lateinit var binding: FragmentDetailBinding

    @Suppress("DEPRECATION")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        @Suppress("DEPRECATION")
        val movie = arguments?.getSerializable("movie") as? Movie ?: return

        // Rellenar datos
        binding.tvTitle.text = movie.title
        binding.tvOverview.text = movie.overview
        binding.tvRating.text = "Nota: ${movie.voteAverage}"
        binding.tvDate.text = "Fecha: ${movie.releaseDate ?: "N/A"}"
        binding.tvLanguage.text = "Idioma: ${movie.originalLanguage?.uppercase() ?: "N/A"}"

        // Cargar imagenes con Glide (elemento multimedia)
        Glide.with(this).load(movie.getBackdropUrl()).into(binding.ivBackdrop)
        Glide.with(this).load(movie.getPosterUrl()).into(binding.ivPoster)

        // Comprobar si ya es favorito usando Room
        GlobalScope.launch(Dispatchers.IO) {
            val database = MovieManagerBD.getInstance(requireContext().applicationContext)
            val result = database.favoriteDAO().getById(movie.id)
            withContext(Dispatchers.Main) {
                if (result.isNotEmpty()) {
                    binding.btnFavorite.text = "★ En favoritos"
                } else {
                    binding.btnFavorite.text = "☆ Añadir a favoritos"
                }
            }
        }

        // Boton de favoritos
        binding.btnFavorite.setOnClickListener {
            GlobalScope.launch(Dispatchers.IO) {
                val database = MovieManagerBD.getInstance(requireContext().applicationContext)
                val result = database.favoriteDAO().getById(movie.id)

                if (result.isNotEmpty()) {
                    // Ya es favorito -> eliminar
                    database.favoriteDAO().deleteById(movie.id)
                    withContext(Dispatchers.Main) {
                        binding.btnFavorite.text = "☆ Añadir a favoritos"
                        Toast.makeText(requireContext(), "Eliminada de favoritos", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // No es favorito -> insertar
                    val fav = FavoriteMovie(
                        title = movie.title,
                        overview = movie.overview,
                        posterPath = movie.posterPath,
                        backdropPath = movie.backdropPath,
                        voteAverage = movie.voteAverage,
                        releaseDate = movie.releaseDate,
                        originalLanguage = movie.originalLanguage
                    )
                    fav.id = movie.id
                    database.favoriteDAO().insert(fav)
                    withContext(Dispatchers.Main) {
                        binding.btnFavorite.text = "★ En favoritos"
                        Toast.makeText(requireContext(), "Añadida a favoritos", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
