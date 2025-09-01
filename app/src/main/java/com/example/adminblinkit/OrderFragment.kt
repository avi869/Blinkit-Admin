package com.example.adminblinkit

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.adminblinkit.databinding.FragmentOrderBinding
import com.example.adminblinkit.models.OrderedItem
import com.example.adminblinkit.viewModel.AdminViewModel
import com.shurish.adminblinkit.adapter.AdapterOrders
import kotlinx.coroutines.launch
import java.lang.StringBuilder


class OrderFragment : Fragment() {
    private lateinit var binding : FragmentOrderBinding
    private val viewModel : AdminViewModel by viewModels()
    private lateinit var adapterOrders: AdapterOrders


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentOrderBinding.inflate(layoutInflater)

        getAllOrders()
        return binding.root
    }


    private fun getAllOrders(){
        binding.shimmerViewContainer.visibility= View.VISIBLE
        lifecycleScope.launch {
            viewModel.getAllOrders().collect{orderList ->

                Log.d("OrdersCheck", "Fetched orders from Firebase: ${orderList.size} items")

                if (orderList.isNotEmpty()){
                    val orderedList = ArrayList<OrderedItem>()
                    for (orders in orderList){
                        val title = StringBuilder()

                        var totalPrice = 0
                        for (products in orders.orderList!!){
                            val price = products.productPrice?.substring(1)?.toInt()
                            val itemCount = products.productCount!!

                            Log.d("OrdersCheck", "Product: ${products.productCategory}, Price: $price, Count: $itemCount")

                            totalPrice +=(price?.times(itemCount)!!)

                            title.append("${products.productCategory}, ")
                        }

                        val orderedItems = OrderedItem(orders.orderId, orders.orderDate, orders.orderStatus , title.toString(), totalPrice , orders.userAddress)
                        orderedList.add(orderedItems)
                    }
                    adapterOrders = AdapterOrders(requireContext() , ::onOrderItemViewClicked)
                    binding.rvOrders.adapter = adapterOrders
                    adapterOrders.differ.submitList(orderedList)
                    binding.shimmerViewContainer.visibility= View.GONE
                }
            }
        }
    }

    fun onOrderItemViewClicked(orderedItems : OrderedItem){
        val bundle = Bundle()
        bundle.putInt("status" , orderedItems.itemStatus!!)
        bundle.putString("orderId" , orderedItems.orderId)
        bundle.putString("userAddress", orderedItems.userAddress)

        findNavController().navigate(R.id.action_orderFragment_to_orderDetailFragment , bundle)

    }
}