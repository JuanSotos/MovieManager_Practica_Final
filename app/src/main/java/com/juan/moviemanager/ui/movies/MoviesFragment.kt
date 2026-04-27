package com.juan.moviemanager.ui.movies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.juan.moviemanager.adapter.AdapterMovie
import com.juan.moviemanager.data.api.TmdbService
import com.juan.moviemanager.data.model.Movie
import com.juan.moviemanager.databinding.FragmentMoviesBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MoviesFragment : Fragment() {

    private lateinit var binding: FragmentMoviesBinding
    private lateinit var adapterMovie: AdapterMovie
    private val api = TmdbService.create()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentMoviesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configurar recycler con adaptador vacio (como en clase)
        adapterMovie = AdapterMovie(requireActivity(), ArrayList())
        binding.recyclerMovies.adapter = adapterMovie
        binding.recyclerMovies.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

        // Boton de busqueda
        binding.btnSearch.setOnClickListener {
            val query = binding.etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                searchMovies(query)
            } else {
                loadPopularMovies()
            }
        }

        // Cargar peliculas populares al inicio
        loadPopularMovies()
    }

    private fun loadPopularMovies() {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = api.getPopularMovies()
                if (response.isSuccessful) {
                    val lista = response.body()?.results ?: emptyList()
                    withContext(Dispatchers.Main) {
                        adapterMovie.changeList(lista)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error al cargar peliculas", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun searchMovies(query: String) {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = api.searchMovies(query = query)
                if (response.isSuccessful) {
                    val lista = response.body()?.results ?: emptyList()
                    withContext(Dispatchers.Main) {
                        adapterMovie.changeList(lista)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error en la busqueda", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
