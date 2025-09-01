package com.example.adminblinkit.auth

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.adminblinkit.R
import com.example.adminblinkit.databinding.FragmentSigninBinding
import com.example.adminblinkit.Utils


class SigninFragment : Fragment() {

    private lateinit var binding: FragmentSigninBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentSigninBinding.inflate(layoutInflater)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as AppCompatActivity).supportActionBar?.hide()

        setStatusBarColour()
        onCntinueButtonClick()
        backPressed()
        getUserNumber()

    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun setStatusBarColour() {
        activity?.window?.apply {
            val statusBarColors = ContextCompat.getColor(requireContext(), R.color.yellow)
            statusBarColor = statusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }

    private fun onCntinueButtonClick() {
        binding.btnContinue.setOnClickListener {

            val number = binding.etUserNumber.text.toString()

            if (number.isEmpty() || number.length != 10) {
                Utils.showToast(requireContext(), "Please enetr valid number")
            } else {
                // used bundle to pass the user number to otp fragment..
                val bundle = Bundle()
                bundle.putString("number" ,number)
                findNavController().navigate(R.id.action_signinFragment_to_otpFragment , bundle)
            }
        }
    }


    private fun getUserNumber(){
        binding.etUserNumber.addTextChangedListener( object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(number: CharSequence?, start: Int, before: Int, count: Int) {
                val len = number?.length

                if (len == 10) {
                    binding.btnContinue.setBackgroundColor(ContextCompat.getColor(requireContext(),R.color.green))
                } else {
                    binding.btnContinue.setBackgroundColor(ContextCompat.getColor(requireContext(),R.color.grayishblue))
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
    }

    private fun backPressed() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().finishAffinity()
                }
            })
    }
}
