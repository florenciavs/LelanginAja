package com.example.project.ui.transaction

import android.content.Intent
import android.graphics.Color
import android.util.Log // Pastikan ini diimpor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.project.database.dataclass.Ratings
import com.example.project.database.dataclass.TransactionwithProduct
import com.example.project.databinding.TranslayoutBinding
import com.example.project.ui.auction.TransaksiDetailActivity
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private val transactions: List<TransactionwithProduct>,
    private val ratings: Map<String, Ratings?>
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private var onItemClick: ((TransactionwithProduct) -> Unit)? = null
    private var onRatingClick: ((TransactionwithProduct) -> Unit)? = null

    class TransactionViewHolder(private val binding: TranslayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            transaction: TransactionwithProduct,
            rating: Ratings?,
            onClick: ((TransactionwithProduct) -> Unit)?,
            onRatingClick: ((TransactionwithProduct) -> Unit)?
        ) {
            val context = binding.root.context
            val imageUrl = transaction.produk?.image_url
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(context).load(imageUrl).into(binding.imageView7)
            }

            binding.barangTxt.text = transaction.produk?.name ?: "Produk"
            binding.lastBidTxt.text = "You Bid: Rp ${formatCurrency(transaction.transaksi.bidAmount.toInt())}"
            binding.tgltext.text = transaction.transaksi.time_bid.toString()

            val status = transaction.transaksi.status
            val statusText = when (status) {
                "Menang" -> "Menang"
                "complete" -> "Complete"
                else -> "Pending"
            }

            binding.Statustxt.text = statusText
            binding.Statustxt.setTextColor(
                when (status) {
                    "Menang" -> Color.parseColor("#33BA21")
                    "complete" -> Color.parseColor("#1E88E5")
                    else -> Color.parseColor("#FF0000")
                }
            )

            // Atur listener untuk ratelayout
            if (status == "complete") {
                Log.e("rating", "complete")
                binding.ratelayout.visibility = View.VISIBLE
                binding.ratingBar.visibility = View.VISIBLE

                rating?.let {
                    // Jika rating sudah ada
                    binding.ratingBar.rating = it.rating.toFloat()
                    binding.ratingBar.isEnabled = false // Tidak bisa diubah
                    binding.ratelayout.setOnClickListener(null) // Tidak perlu listener klik pada ratelayout
                    binding.ratingBar.setOnClickListener(null) // Tidak perlu listener klik pada ratingBar
                    binding.ratingBar.setOnRatingBarChangeListener(null) // Tidak perlu listener perubahan
                } ?: run {
                    // Jika rating belum ada
                    Log.e("ratingbar", "ratingbar")
                    binding.ratingBar.rating = 0f // Tampilkan 0 bintang
                    binding.ratingBar.isEnabled = true // Aktifkan interaksi visual

                    // Hapus OnRatingBarChangeListener jika ingin dialog muncul hanya dari klik
                    binding.ratingBar.setOnRatingBarChangeListener(null)

                    // Set OnClickListener pada ratelayout (container RatingBar)
                    // Ini akan membuat seluruh area rating dapat diklik untuk memicu dialog
                    binding.ratelayout.setOnClickListener {
                        Log.d("TransactionAdapter", "ratelayout clicked for rating")
                        onRatingClick?.invoke(transaction)
                    }
                    // Pastikan ratingBar itu sendiri tidak memiliki listener konflik
                    binding.ratingBar.setOnClickListener(null)
                }
            } else {
                binding.ratelayout.visibility = View.GONE
                // Nonaktifkan semua listener jika tidak relevan
                binding.ratelayout.setOnClickListener(null)
                binding.ratingBar.setOnClickListener(null)
                binding.ratingBar.setOnRatingBarChangeListener(null)
            }

            // Listener untuk seluruh item (root) yang membuka TransaksiDetailActivity
            // Penting: Jika ratelayout mengkonsumsi kliknya, listener ini tidak akan terpicu
            // ketika pengguna mengklik area ratelayout.
            binding.root.setOnClickListener {
                Log.d("TransactionAdapter", "root clicked for TransaksiDetailActivity")
                val intent = Intent(context, TransaksiDetailActivity::class.java).apply {
                    putExtra("transaksi_id", transaction.transaksi.transaksiId)
                    putExtra("produk_id", transaction.transaksi.produk_id)
                    putExtra("itemName", transaction.produk?.name)
                    putExtra("lastBid", transaction.transaksi.bidAmount.toString())
                    putExtra("status", statusText)
                    putExtra("sellerName", "John Doe")
                    putExtra("sellerAddress", "Jl. Mawar No.10, Surabaya")
                }
                context.startActivity(intent)
            }
        }

        private fun formatCurrency(amount: Int): String {
            val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            return format.format(amount).replace("Rp", "Rp ").replace(",00", "")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = TranslayoutBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        val productId = transaction.produk?.items_id ?: ""
        val rating = ratings[productId]
        holder.bind(transaction, rating, onItemClick, onRatingClick)
    }

    override fun getItemCount(): Int = transactions.size

    fun setOnItemClickListener(listener: (TransactionwithProduct) -> Unit) {
        onItemClick = listener
    }

    fun setOnRatingClickListener(listener: (TransactionwithProduct) -> Unit) {
        onRatingClick = listener
    }
}