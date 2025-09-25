package com.example.project.ui.transaction

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.project.BaseClass
import com.example.project.HomeUser
import com.example.project.R
import com.example.project.UserViewModel
import com.example.project.database.dataclass.Ratings
import com.example.project.database.dataclass.TransactionwithProduct
import com.example.project.databinding.ActivityTransactionBinding
import com.example.project.databinding.DialogRatingBinding
import com.example.project.ui.profile.Profile
import com.google.firebase.firestore.FirebaseFirestore

class Transaction : BaseClass() {
    private lateinit var binding: ActivityTransactionBinding
    private lateinit var recyclerView: RecyclerView
    private val viewModel by viewModels<UserViewModel>()
    private val db = FirebaseFirestore.getInstance()
    private val ratingsMap = mutableMapOf<String, Ratings?>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recyclerView = binding.transRecycler

        viewModel.currUserTransaction.observe(this) { userTransactions ->
            fetchRatingsForTransactions(userTransactions) { ratings ->
                ratingsMap.clear()
                ratingsMap.putAll(ratings)

                val adapter = TransactionAdapter(userTransactions, ratingsMap)
                recyclerView.layoutManager = LinearLayoutManager(this)
                recyclerView.adapter = adapter

                adapter.setOnRatingClickListener { transactionWithProduct ->
                    showRatingDialog(transactionWithProduct)
                }
            }
        }

        viewModel.currUser.observe(this) { user ->
            binding.profilebtn.setOnClickListener {
                navigateToProfile(user?.email)
            }

            binding.homebtn.setOnClickListener {
                navigateToHome(user?.email)
            }
        }

        viewModel.resresponse.observe(this) { response ->
            response?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                refreshUserData()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val email = intent.getStringExtra("email")
        val userId = intent.getStringExtra("user_id")
        if (!email.isNullOrEmpty() && !userId.isNullOrEmpty()) {
            viewModel.getCurrUser(email)
            viewModel.getUserTrans(userId)
        }
    }

    private fun fetchRatingsForTransactions(
        transactions: List<TransactionwithProduct>,
        callback: (Map<String, Ratings?>) -> Unit
    ) {
        val ratingsMap = mutableMapOf<String, Ratings?>()
        val productIds = transactions.mapNotNull { it.transaksi.produk_id }.distinct()

        if (productIds.isEmpty()) {
            callback(emptyMap())
            return
        }

        db.collection("Ratings")
            .whereIn("item_id", productIds)
            .get()
            .addOnSuccessListener { querySnapshot ->
                for (document in querySnapshot.documents) {
                    val rating = document.toObject(Ratings::class.java)
                    rating?.item_id?.let { itemId ->
                        ratingsMap[itemId] = rating
                    }
                }
                callback(ratingsMap)
            }
            .addOnFailureListener { e ->
                Log.e("Transaction", "Error fetching ratings: ${e.message}")
                callback(emptyMap())
            }
    }

    private fun showRatingDialog(transaction: TransactionwithProduct) {
        val dialogBinding = DialogRatingBinding.inflate(layoutInflater)
        val dialogView = dialogBinding.root

        val alertDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Beri Rating untuk ${transaction.produk?.name}")
            .setPositiveButton("Kirim") { dialog, _ ->
                val ratingText = dialogBinding.etRating.text.toString()
                val reviewText = dialogBinding.etReview.text.toString()

                if (ratingText.isNotBlank()) {
                    val ratingValue = ratingText.toDoubleOrNull()
                    if (ratingValue != null && ratingValue in 1.0..5.0) {
                        viewModel.submitProductRating(
                            itemId = transaction.produk?.items_id ?: "",
                            transactionId = transaction.transaksi.transaksiId,
                            sellerId = transaction.produk?.seller_id?.toString() ?: "0",
                            ratingValue = ratingValue,
                            reviewText = reviewText
                        )
                        dialog.dismiss()
                    } else {
                        Toast.makeText(this, "Rating harus antara 1.0 dan 5.0", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Rating tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.cancel()
            }
            .create()

        alertDialog.show()
    }

    private fun refreshUserData() {
        val email = intent.getStringExtra("email")
        val userId = intent.getStringExtra("user_id")
        if (!email.isNullOrEmpty() && !userId.isNullOrEmpty()) {
            viewModel.getUserTrans(userId)
        }
    }

    private fun navigateToProfile(email: String?) {
        val intent = Intent(this, Profile::class.java).apply {
            putExtra("email", email)
        }
        startActivity(intent)
        finish()
    }

    private fun navigateToHome(email: String?) {
        val intent = Intent(this, HomeUser::class.java).apply {
            putExtra("email", email)
        }
        startActivity(intent)
        finish()
    }
}