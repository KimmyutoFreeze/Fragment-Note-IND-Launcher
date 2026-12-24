package com.fragmentnote.viewer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.util.concurrent.Executors

class ImageGridAdapter(
    private val items: List<File>,
    private val onClick: (File) -> Unit
) : RecyclerView.Adapter<ImageGridAdapter.VH>() {

    private val executor = Executors.newFixedThreadPool(3)

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgThumb)
        val txt: TextView = view.findViewById(R.id.txtName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val file = items[position]
        holder.txt.text = file.name
        holder.img.setImageDrawable(null)
        holder.img.tag = file.absolutePath

        executor.execute {
            val bmp = decodeSampledBitmap(file, 320, 320)
            holder.itemView.post {
                if (holder.img.tag == file.absolutePath && bmp != null) {
                    holder.img.setImageBitmap(bmp)
                }
            }
        }

        holder.itemView.setOnClickListener { onClick(file) }
    }

    private fun decodeSampledBitmap(file: File, reqW: Int, reqH: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, opts)
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null

        var inSampleSize = 1
        while (opts.outHeight / inSampleSize > reqH || opts.outWidth / inSampleSize > reqW) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
    }
}
