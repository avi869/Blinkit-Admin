package com.example.adminblinkit.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.example.adminblinkit.R
import com.example.adminblinkit.databinding.ActivityAdminMainBinding

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navController = binding.fragmentContainerView2.getFragment<androidx.navigation.fragment.NavHostFragment>().navController
        NavigationUI.setupWithNavController(binding.bottomMenu, navController)

    }
}