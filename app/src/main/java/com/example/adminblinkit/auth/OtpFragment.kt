package com.example.adminblinkit.auth

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.adminblinkit.R
import com.example.adminblinkit.activity.AdminMainActivity
import com.example.adminblinkit.databinding.FragmentOtpBinding
import com.example.adminblinkit.models.Admins
import com.example.adminblinkit.viewModel.AuthViewModel
import com.example.adminblinkit.Utils
import kotlinx.coroutines.launch


class OtpFragment : Fragment() {

    private lateinit var binding: FragmentOtpBinding
    private lateinit var userNumber : String
    private val viewModel : AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as AppCompatActivity).supportActionBar?.hide()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentOtpBinding.inflate(layoutInflater)

        getUserNumber()
        customizingEnteringOTP()
        onBackButtonClicked()
        setStatusBarColour()
        onLoginButtonClick()
        sendOtp()

        return binding.root
    }

    private fun onLoginButtonClick() {
        binding.btnLogin.setOnClickListener{
            Utils.showDialog(requireContext(), "Signing you...")
            val editTexts = arrayOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4, binding.etOtp5, binding.etOtp6,)
            val otp = editTexts.joinToString("") {it.text.toString()}

            if (otp.length < editTexts.size) {
                Utils.showDialog(requireContext(), "Please enter valid otp")
            }
            else {
                // before verifying otp clear the editText
                editTexts.forEach { it.text?.clear() ; it.clearFocus() }

                verifyOtp(otp)
            }
        }
    }

    private fun verifyOtp(otp : String){
        // now create the object of the DataClass
        val user = Admins(uid = Utils.getCurrentUSerId() , adminPhoneNumber = userNumber , userAddresh = null)

        viewModel.signInWithPhoneAuthCredential(otp, userNumber, user, requireContext())
        lifecycleScope.launch {
            viewModel.isSignedInSuccessfully.collect{
                if(it) {
                    Utils.hideDialog()
                    Utils.showDialog(requireContext(), "Logged In..")

                    startActivity(Intent(requireActivity() , AdminMainActivity::class.java))
                    requireActivity().finish()
                }
            }
        }
    }

    private fun sendOtp() {
        Utils.showDialog(requireContext(), "Sending OTP")
        viewModel.sendOTP(userNumber, requireActivity())
        viewModel.apply {
            sendOTP(userNumber, requireActivity())
            lifecycleScope.launch {
                otpSent.collect {
                    if (it) {
                        Utils.hideDialog()
                        Utils.showToast(requireContext(), "Otp Sent")
                    }
                }
            }
        }
    }

    private fun onBackButtonClicked() {
        binding.tbOtpFragment.setNavigationOnClickListener{
            findNavController().navigate(R.id.action_otpFragment_to_signinFragment)
        }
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

    private fun getUserNumber() {
        val bundle = arguments
        userNumber = bundle?.getString("number").toString()          // pased user number from SingIn to otp Fragment.

        binding.tvUserNumber.text = userNumber
    }

    private fun customizingEnteringOTP() {
        // using loop to pass to next view automatically to enter otp

        val editText = arrayOf(
            binding.etOtp1,
            binding.etOtp2,
            binding.etOtp3,
            binding.etOtp4,
            binding.etOtp5,
            binding.etOtp6,
        )


        for (i in editText.indices) {
            editText[i].addTextChangedListener( object  : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                }

                override fun afterTextChanged(s: Editable?) {

                    if (s?.length == 1 && i < editText.size - 1) {
                        editText[i + 1].requestFocus()
                    } else if (s?.isEmpty() == true && i > 0) {
                        editText[i - 1].requestFocus()
                    }
                }
            })
        }
    }
}