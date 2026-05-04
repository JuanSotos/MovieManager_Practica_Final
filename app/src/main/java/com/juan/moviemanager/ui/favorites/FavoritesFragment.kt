package com.juan.moviemanager.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.juan.moviemanager.adapter.AdapterMovie
import com.juan.moviemanager.data.firebase.FavoriteMovieFirebase
import com.juan.moviemanager.data.firebase.FavoritesRepository
import com.juan.moviemanager.data.model.Movie
import com.juan.moviemanager.databinding.FragmentFavoritesBinding

class FavoritesFragment : Fragment() {

    private lateinit var binding: FragmentFavoritesBinding
    private lateinit var adapterMovie: AdapterMovie

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapterMovie = AdapterMovie(requireActivity(), ArrayList())
        binding.recyclerFavorites.adapter = adapterMovie
        binding.recyclerFavorites.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        FavoritesRepository.getAllFavorites { list ->
            val movies = list.map { it.toMovie() }
            adapterMovie.changeList(movies)
        }
    }

    private fun FavoriteMovieFirebase.toMovie() = Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate,
        originalLanguage = originalLanguage
    )
}