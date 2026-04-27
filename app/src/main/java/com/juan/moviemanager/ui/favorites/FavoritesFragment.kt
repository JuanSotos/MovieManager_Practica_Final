package com.juan.moviemanager.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.juan.moviemanager.adapter.AdapterMovie
import com.juan.moviemanager.data.db.FavoriteMovie
import com.juan.moviemanager.data.db.MovieManagerBD
import com.juan.moviemanager.data.model.Movie
import com.juan.moviemanager.databinding.FragmentFavoritesBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesFragment : Fragment() {

    private lateinit var binding: FragmentFavoritesBinding
    private lateinit var adapterMovie: AdapterMovie

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar recycler
        adapterMovie = AdapterMovie(requireActivity(), ArrayList())
        binding.recyclerFavorites.adapter = adapterMovie
        binding.recyclerFavorites.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        GlobalScope.launch(Dispatchers.IO) {
            val database = MovieManagerBD.getInstance(requireContext().applicationContext)
            val favorites = database.favoriteDAO().selectAll()
            val lista = favorites.map { it.toMovie() }

            withContext(Dispatchers.Main) {
                adapterMovie.changeList(lista)
                // Mostrar mensaje si no hay favoritos
                if (lista.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                }
            }
        }
    }

    // Convertir FavoriteMovie (Room) a Movie (modelo)
    private fun FavoriteMovie.toMovie() = Movie(
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate,
        originalLanguage = originalLanguage,
        id = id
    )
}
