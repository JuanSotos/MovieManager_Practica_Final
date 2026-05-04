package com.juan.moviemanager.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.juan.moviemanager.data.firebase.FavoritesRepository
import com.juan.moviemanager.data.model.Movie
import com.juan.moviemanager.databinding.FragmentDetailBinding

class DetailFragment : Fragment() {

    private lateinit var binding: FragmentDetailBinding
    private var isFav = false
    private var movie: Movie? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        @Suppress("DEPRECATION")
        val m = arguments?.getSerializable("movie") as? Movie ?: return
        movie = m

        binding.tvTitle.text = m.title
        binding.tvOverview.text = m.overview
        binding.tvRating.text = "⭐ ${m.voteAverage}"
        binding.tvDate.text = "📅 ${m.releaseDate ?: "N/A"}"
        binding.tvLanguage.text = "🌐 ${m.originalLanguage?.uppercase() ?: "N/A"}"

        Glide.with(this).load(m.getBackdropUrl()).into(binding.ivBackdrop)
        Glide.with(this).load(m.getPosterUrl()).into(binding.ivPoster)

        checkFavoriteState()

        binding.btnFavorite.setOnClickListener {
            toggleFavorite()
        }
    }

    private fun checkFavoriteState() {
        val m = movie ?: return
        FavoritesRepository.isFavorite(m.id) { fav ->
            isFav = fav
            if (isAdded) {
                binding.btnFavorite.text = if (fav) "★ En favoritos" else "☆ Añadir a favoritos"
            }
        }
    }

    private fun toggleFavorite() {
        val m = movie ?: return
        if (isFav) {
            FavoritesRepository.removeFavorite(m.id) { ok ->
                if (!isAdded) return@removeFavorite
                if (ok) {
                    isFav = false
                    binding.btnFavorite.text = "☆ Añadir a favoritos"
                    Toast.makeText(requireContext(), "Eliminada de favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            FavoritesRepository.addFavorite(
                movieId = m.id,
                title = m.title,
                posterPath = m.posterPath,
                backdropPath = m.backdropPath,
                voteAverage = m.voteAverage,
                releaseDate = m.releaseDate,
                overview = m.overview,
                originalLanguage = m.originalLanguage
            ) { ok ->
                if (!isAdded) return@addFavorite
                if (ok) {
                    isFav = true
                    binding.btnFavorite.text = "★ En favoritos"
                    Toast.makeText(requireContext(), "Añadida a favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}