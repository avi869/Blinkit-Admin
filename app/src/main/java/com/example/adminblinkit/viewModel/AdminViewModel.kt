package com.example.adminblinkit.viewModel

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.example.adminblinkit.ImgBBApi
import com.example.adminblinkit.Utils
import com.example.adminblinkit.models.Orders
import com.example.adminblinkit.models.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.google.gson.JsonObject
import com.shurish.adminblinkit.models.CartProducts
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.publish
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.UUID

class AdminViewModel : ViewModel() {

    private val _isImagesUpload = MutableStateFlow(false)
    val isImagesUploaded: StateFlow<Boolean> = _isImagesUpload

    private val _isProductSaved = MutableStateFlow(false)
    val isProductSaved: StateFlow<Boolean> = _isProductSaved

    val imageUrls = ArrayList<String?>()

    private val _downloadsUrls = MutableStateFlow<ArrayList<String?>>(arrayListOf())
    val downloadUrls: StateFlow<ArrayList<String?>> = _downloadsUrls

    fun saveImagesInDB(imageFiles: ArrayList<File>) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.imgbb.com/1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ImgBBApi::class.java)

        val totalFiles = imageFiles.size
        var uploadedCount = 0

        for (imageFile in imageFiles) {
            val requestBody = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("image", imageFile.name, requestBody)

            val call = api.uploadImage("efd97a2134f08673e9fbaec1ddda0fbd", multipartBody)
            call.enqueue(object : Callback<JsonObject> {

                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {

                    if (response.isSuccessful) {
                        val imageUrl = response.body()?.get("data")?.asJsonObject?.get("url")?.asString

                        Log.d("ImgBB", "Image uploaded: $imageUrl")

                        imageUrl?.let {
                            imageUrls.add(it)
                            _downloadsUrls.value = ArrayList(imageUrls)
                        }
                    } else {
                        Log.e("ImgBB", "Upload failed: ${response.errorBody()?.string()}")
                    }

                    uploadedCount++

                    if (uploadedCount == totalFiles) {
                        Log.d("ImgBB", "All images processed.")
                        _downloadsUrls.value = ArrayList(imageUrls)
                        _isImagesUpload.value = true
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Log.e("ImgBB", "Upload error: ${t.localizedMessage}")
                    uploadedCount++
                    if (uploadedCount == totalFiles) {
                        Log.d("ImgBB", "All images processed with some failures.")
                        _downloadsUrls.value = ArrayList(imageUrls)
                        _isImagesUpload.value = true
                    }
                }
            })
        }
    }

    fun saveProduct(product: Product) {
        Log.d("saveProduct", "Attempting to save product: $product")

        FirebaseDatabase.getInstance().getReference("Admins").child("AllProducts/${product.productRandomId}").setValue(product)
            .addOnSuccessListener {

                Log.d("saveProduct", "Saved to AllProducts")

                FirebaseDatabase.getInstance().getReference("Admins").child("ProductCategory/${product.productCategory}/${product.productRandomId}").setValue(product)
                    .addOnSuccessListener {

                        Log.d("saveProduct", "Saved to ProductCategory")

                        FirebaseDatabase.getInstance().getReference("Admins").child("ProductType/${product.productType}/${product.productRandomId}").setValue(product)
                            .addOnSuccessListener {

                                Log.d("saveProduct", "Saved to ProductType")

                                _isProductSaved.value = true
                            }
                    }
            }
    }

    fun fetchAllTheProduct(category : String): Flow<List<Product>> = callbackFlow {
        val db = FirebaseDatabase.getInstance().getReference("Admins").child("AllProducts")

        val eventListener = object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                val products = ArrayList<Product>()
                for (product in snapshot.children) {
                    val prod = product.getValue(Product::class.java)
                    if(category == "All" || prod?.productCategory == category){
                    products.add(prod!!)
                }
            }
                trySend(products)
            }

            override fun onCancelled(error: DatabaseError) {

            }

        }
        db.addValueEventListener(eventListener)

        awaitClose{db.removeEventListener(eventListener)}
    }


    fun savingUpdateProducts(product: Product) {
        FirebaseDatabase.getInstance().getReference("Admins").child("AllProducts/${product.productRandomId}").setValue(product)
        FirebaseDatabase.getInstance().getReference("Admins").child("ProductCategory/${product.productCategory}/${product.productRandomId}").setValue(product)
        FirebaseDatabase.getInstance().getReference("Admins").child("ProductType/${product.productType}/${product.productRandomId}").setValue(product)
    }

    fun getAllOrders() : Flow<List<Orders>> = callbackFlow {
        val db = FirebaseDatabase.getInstance().getReference("Admins").child("Orders").orderByChild("orderStatus")

        val eventListener = object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                val orderList = ArrayList<Orders>()
                for (orders in snapshot.children) {
                    val order = orders.getValue(Orders::class.java)

                    if (order != null) {
                        orderList.add(order)
                    }
                }
                trySend(orderList)
            }
            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }
        }
        db.addValueEventListener(eventListener)
        awaitClose{db.removeEventListener((eventListener))}
    }

    fun getOrderedProducts(orderId : String) : Flow<List<CartProducts>> = callbackFlow {
        val db = FirebaseDatabase.getInstance().getReference("Admins").child("Orders").child(orderId)

        val eventListener = object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                val order = snapshot.getValue(Orders::class.java)
                trySend(order?.orderList!!)
            }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }

        }
        db.addValueEventListener(eventListener)
        awaitClose{db.removeEventListener(eventListener)}

    }

    fun updateOrderStatus(orderId: String , status : Int){
        FirebaseDatabase.getInstance().getReference("Admins").child("Orders").child(orderId).child("orderStatus").setValue(status)
    }

    fun logOutUser(){
        FirebaseAuth.getInstance().signOut()
    }

}
