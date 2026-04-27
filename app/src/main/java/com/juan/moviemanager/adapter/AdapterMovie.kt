package com.juan.moviemanager.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.juan.moviemanager.R
import com.juan.moviemanager.data.model.Movie

class AdapterMovie(var context: Context, var lista: ArrayList<Movie>) :
    RecyclerView.Adapter<AdapterMovie.MyHolder>() {

    // 1. Interfaz para comunicar la pulsación a la Activity/Fragment
    interface OnRecyclerMovieListener {
        fun onMovieSelected(movie: Movie)
    }

    // 2. Objeto de la interfaz, instanciado desde el context
    private lateinit var listener: OnRecyclerMovieListener

    init {
        listener = context as OnRecyclerMovieListener
    }

    // ViewHolder con findViewById (como en clase)
    inner class MyHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var imagen: ImageView
        var titulo: TextView
        var nota: TextView

        init {
            imagen = itemView.findViewById(R.id.imagen_item)
            titulo = itemView.findViewById(R.id.titulo_item)
            nota = itemView.findViewById(R.id.nota_item)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyHolder {
        val view: View = LayoutInflater.from(context).inflate(R.layout.item_recycler, parent, false)
        return MyHolder(view)
    }

    override fun onBindViewHolder(holder: MyHolder, position: Int) {
        val movie = lista.get(position)
        holder.titulo.text = movie.title
        holder.nota.text = "⭐ ${movie.voteAverage}"

        // Carga de imagen externa con Glide
        Glide.with(context)
            .load(movie.getPosterUrl())
            .centerCrop()
            .into(holder.imagen)

        // Pulsación del item -> comunicar a la Activity
        holder.itemView.setOnClickListener {
            listener.onMovieSelected(movie)
        }
    }

    override fun getItemCount(): Int {
        return lista.size
    }

    // Método para cambiar la lista (como enseña el profesor con Room)
    fun changeList(lista: List<Movie>) {
        this.lista = ArrayList(lista)
        notifyDataSetChanged()
    }
}
