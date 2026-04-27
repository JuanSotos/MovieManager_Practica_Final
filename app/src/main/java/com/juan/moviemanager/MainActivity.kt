package com.juan.moviemanager

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.juan.moviemanager.adapter.AdapterMovie
import com.juan.moviemanager.data.model.Movie
import com.juan.moviemanager.databinding.ActivityMainBinding

// 3. Implementar la interfaz del adaptador (patron del profesor)
class MainActivity : AppCompatActivity(), AdapterMovie.OnRecyclerMovieListener {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNav.setupWithNavController(navController)
    }

    // Callback de la interfaz: cuando se pulsa una pelicula en el recycler
    override fun onMovieSelected(movie: Movie) {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bundle = Bundle()
        bundle.putSerializable("movie", movie)
        navController.navigate(R.id.detailFragment, bundle)
    }
}
