package com.example.adminblinkit

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.adminblinkit.activity.AdminMainActivity
import com.example.adminblinkit.adapter.AdapterSelectedImage
import com.example.adminblinkit.databinding.FragmentAddProductBinding
import com.example.adminblinkit.models.Product
import com.example.adminblinkit.viewModel.AdminViewModel
import com.google.android.play.core.integrity.n
import com.google.common.io.Files
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.log


class AddProductFragment : Fragment() {

    private lateinit var binding: FragmentAddProductBinding
    private var imageUris: ArrayList<Uri> = arrayListOf()
    private var imageFile: ArrayList<File> = arrayListOf()

    private val viewModel: AdminViewModel by viewModels()

    val selectedImage =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { listOfUri ->
            val fiveImages = listOfUri.take(5)
            imageUris.clear()
            imageUris.addAll(fiveImages)
            binding.rvProductImages.adapter = AdapterSelectedImage(imageUris)

            // Convert URIs to Files
            imageFile.clear()
            for (uri in imageUris) {
                val file = uriToFile(requireContext(), uri)
                file?.let {
                    imageFile.add(it)
                }
            }
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentAddProductBinding.inflate(inflater, container, false)

        addButtonClicked()
        setStatusBarColour()
        setAutoCompleteTextView()
        onImageSelectedClicked()

        return binding.root
    }

    private fun onImageSelectedClicked() {
        binding.btnSelectImage.setOnClickListener {
            selectedImage.launch("image/*")
        }
    }

    private fun addButtonClicked() {
        binding.btnAddProduct.setOnClickListener {
            Utils.showDialog(requireContext(), "Uploading Images...")

            val productTitle = binding.etProductTitle.text.toString()
            val productQuantity = binding.etProductQuantity.text.toString()
            val productUnit = binding.etProductUnit.text.toString()
            val productPrice = binding.etProductPrice.text.toString()
            val productStock = binding.etProductStock.text.toString()
            val productCategory = binding.etProductCategory.text.toString()
            val productType = binding.etProductType.text.toString()

            if (productTitle.isEmpty() || productQuantity.isEmpty() || productUnit.isEmpty() ||
                productPrice.isEmpty() || productStock.isEmpty() || productCategory.isEmpty() || productType.isEmpty()
            ) {
                Utils.apply {
                    hideDialog()
                    showToast(requireContext(), "Empty fields are not allowed")
                }
            } else if (imageUris.isEmpty()) {
                Utils.apply {
                    hideDialog()
                    showToast(requireContext(), "Please upload some Images")
                }
            } else {
                val product = Product(
                    productTitle = productTitle,
                    productQuantity = productQuantity.toInt(),
                    productPrice = productPrice.toInt(),
                    productUnit = productUnit,
                    productStock = productStock.toInt(),
                    productCategory = productCategory,
                    productType = productType,
                    itemCount = 0,
                    adminUid = Utils.getCurrentUSerId(),
                    productRandomId = Utils.getRandomId()

                )
                saveImage(product)
            }
        }
    }

    private fun saveImage(product: Product) {
        viewModel.saveImagesInDB(imageFile)

        lifecycleScope.launch {
            viewModel.isImagesUploaded.collect {
                if (it) {
                    Utils.apply {
                        hideDialog()
                        showToast(requireContext(), "Image Saved")
                    }
                    getUrls(product)
                }
            }
        }
    }

    private fun getUrls(product: Product) {
        Utils.showDialog(requireContext(), "Publishing product ....")

        lifecycleScope.launch {
            viewModel.downloadUrls.collect { urls ->

                if (urls.isNotEmpty()) {
                    Log.d("AddProductFragment", "Collected ImgBB URLs: $urls")
                    product.productImageUris = ArrayList(urls.filterNotNull())
                    saveProduct(product)
                } else {
                    Log.e("AddProductFragment", "No image URLs collected from ImgBB.")
                    Utils.hideDialog()
                    Utils.showToast(requireContext(), "Failed to get image URLs.")
                }
            }
        }
    }

    private fun saveProduct(product: Product) {
        Log.d("AddProductFragment", "Generated productRandomId: ${product.productRandomId}")

        viewModel.saveProduct(product)

        lifecycleScope.launch {
            viewModel.isProductSaved.collect {saved ->
                if (saved) {
                    Log.d("AddProduct", "Product saved.")

                    Utils.hideDialog()
                    Utils.showToast(requireContext(), "Your product is live.")
                    startActivity(Intent(requireContext(), AdminMainActivity::class.java))
                }
            }
        }
    }

        private fun uriToFile(context: Context, uri: Uri): File? {
            return try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
                tempFile.outputStream().use { output ->
                    inputStream?.copyTo(output)
                }
                tempFile
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }


        private fun setAutoCompleteTextView() {
            val units =
                ArrayAdapter(requireContext(), R.layout.show_list, Constants.allUnitsOfProduct)
            val category =
                ArrayAdapter(requireContext(), R.layout.show_list, Constants.allProductCategory)
            val productType =
                ArrayAdapter(requireContext(), R.layout.show_list, Constants.allProductType)

            binding.apply {
                etProductUnit.setAdapter(units)
                etProductCategory.setAdapter(category)
                etProductType.setAdapter(productType)
            }
        }

        private fun setStatusBarColour() {
            activity?.window?.apply {
                val statusBarColors = ContextCompat.getColor(requireContext(), R.color.yellow)
                statusBarColor = statusBarColors
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                }
            }
        }
}