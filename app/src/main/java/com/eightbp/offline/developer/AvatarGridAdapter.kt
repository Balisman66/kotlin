package  com.eightbp.offline.developer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import  com.eightbp.offline.R

class AvatarGridAdapter(
    private val items: List<Pair<String, String>>,
    private val onClick: (photoUrl: String, avatarId: String) -> Unit
) : RecyclerView.Adapter<AvatarGridAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgAvatar)
        val txt: TextView = view.findViewById(R.id.txtAvatarName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_avatar, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (photoUrl, avatarId) = items[position]

        // Mostramos solo el nombre corto del avatar
        val shortName = avatarId.substringAfterLast(".").take(12)
        holder.txt.text = shortName

        // Como las imágenes están en el dominio del juego, por ahora usamos un placeholder
        // Más adelante se puede mejorar cargando desde caché offline
        holder.img.setImageResource(android.R.drawable.ic_menu_gallery)

        holder.itemView.setOnClickListener {
            onClick(photoUrl, avatarId)
        }
    }

    override fun getItemCount() = items.size
}
