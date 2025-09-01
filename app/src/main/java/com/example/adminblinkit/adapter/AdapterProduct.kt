package com.example.adminblinkit.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.example.adminblinkit.databinding.ItemViewProductBinding
import com.example.adminblinkit.models.Product
import com.denzcoskun.imageslider.models.SlideModel
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.example.adminblinkit.FilteringProducts


class AdapterProduct(
    val onEditButtonClicked: (Product) -> Unit) : RecyclerView.Adapter<AdapterProduct.ProductViewHolder>() , Filterable{
    inner class ProductViewHolder( val binding: ItemViewProductBinding) : ViewHolder(binding.root)

    val diffUtil = object  : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.productRandomId == newItem.productRandomId
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        return ProductViewHolder(ItemViewProductBinding.inflate(LayoutInflater.from(parent.context) ,parent,false))
    }

    override fun getItemCount(): Int {
       return differ.currentList.size
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = differ.currentList[position]

        holder.binding.apply {
            val imageList = ArrayList<SlideModel>()

            val productImages = product.productImageUris
            for (url in productImages.orEmpty()) {
                imageList.add(SlideModel(url, ScaleTypes.CENTER_CROP))
            }

            ivImageSlider.setImageList(imageList)
            tvProductTitle.text = product.productTitle

            val quantity = "${product.productQuantity}${product.productUnit}"
            tvProductQuantity.text = quantity
            tvProductPrice.text = "₹${product.productPrice}"
        }
        holder.itemView.setOnClickListener{
            onEditButtonClicked(product)
        }
    }

    private var filteringProducts: FilteringProducts? = null
    var originalList = ArrayList<Product>()

    override fun getFilter(): Filter {
        if (filteringProducts == null) {
            filteringProducts = FilteringProducts(this, originalList)
        }
        return filteringProducts!!
    }

}