package com.example.locationshayaringapps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.locationshayaringapps.databinding.ActivityMyProfileBinding
import com.example.locationshayaringapps.repo.UserRepository
import com.example.locationshayaringapps.viewModels.MyProfileViewModel
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore

class MyProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyProfileBinding
    private val viewModel by viewModels<MyProfileViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyProfileViewModel(UserRepository()) as T
            }
        }
    }

    private var selectedUserId = ""
    private var selectedEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Intent data
        selectedUserId = intent.getStringExtra("uid") ?: ""
        selectedEmail = intent.getStringExtra("email") ?: ""

        // Set Email TextView
        binding.tvEmail.text = selectedEmail

        // Hide Share Button if viewing other user's profile
        if (UserRepository().getCurrentUserId() != selectedUserId) binding.btnShare.visibility = View.GONE

        // Fetch username from Firestore
        FirebaseFirestore.getInstance().collection("users").document(selectedUserId)
            .get().addOnSuccessListener { doc ->
                binding.edtUsername.setText(doc.getString("username") ?: "")
            }

        // Update Username
        binding.btnUpdateUsername.setOnClickListener {
            val username = binding.edtUsername.text.toString()
            if (username.isNotEmpty()) viewModel.updateUsername(selectedUserId, username)
        }

        viewModel.usernameUpdateResult.observe(this) { success ->
            if (success) Toast.makeText(this, "Username updated!", Toast.LENGTH_SHORT).show()
            else Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
        }

        // Open Map
        binding.btnMap.setOnClickListener {
            startActivity(Intent(this, MapsActivity::class.java).apply {
                putExtra("uid", selectedUserId)
            })
        }

        // Share Location
        binding.btnShare.setOnClickListener { shareMyLocation() }
    }

    private fun shareMyLocation() {
        val fusedLocation = LocationServices.getFusedLocationProviderClient(this)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                101
            )
            return
        }

        fusedLocation.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) viewModel.shareLocation(selectedUserId, loc.latitude, loc.longitude)
            Toast.makeText(this, "Location Updated!", Toast.LENGTH_SHORT).show()
        }
    }
}