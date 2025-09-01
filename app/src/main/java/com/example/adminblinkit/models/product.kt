package com.example.adminblinkit.models

import java.util.UUID

data class Product(
    var productRandomId : String? = null,
    var productTitle : String? = null,
    var productQuantity : Int? = null,
    var productUnit : String? = null,
    var productPrice : Int? = null,
    var productStock : Int? = null,
    var productCategory : String? = null,
    var productType : String? = null,
    var productCount : Int? = null,
    val itemCount : Int = 0,
    var adminUid : String? = null,
    var productImageUris : ArrayList<String>? = null,
)
