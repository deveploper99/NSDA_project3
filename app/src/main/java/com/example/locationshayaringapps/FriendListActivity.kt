package com.example.locationshayaringapps


import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.locationshayaringapps.Model.AppUsers
import com.example.locationshayaringapps.adapter.UserAdapter
import com.example.locationshayaringapps.databinding.ActivityFriendListBinding
import com.example.locationshayaringapps.repo.UserRepository
import com.example.locationshayaringapps.viewModels.FriendListViewModel


import kotlin.getValue


import kotlin.jvm.java


class FriendListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendListBinding
    private val viewModel by viewModels<FriendListViewModel> {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FriendListViewModel(UserRepository()) as T
            }
        }
    }

    private val userList = ArrayList<AppUsers>()
    private var isMenuOpen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFriendListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.userRecycler.layoutManager = LinearLayoutManager(this)

        viewModel.fetchUsers()
        setupMenu()

        viewModel.usersList.observe(this) { list ->
            userList.clear()
            userList.addAll(list)
            binding.userRecycler.adapter = UserAdapter(userList) { selectedUser ->
                val intent = Intent(this, MapsActivity::class.java)
                intent.putExtra("uid", selectedUser.userId)
                startActivity(intent)
            }
        }
    }

    private fun setupMenu() {
        binding.fabMain.setOnClickListener { if (isMenuOpen) closeMenu() else openMenu() }
        binding.fabProfile.setOnClickListener {
            val uid = UserRepository().getCurrentUserId() ?: return@setOnClickListener
            val email = UserRepository().getCurrentUserEmail() ?: ""
            startActivity(Intent(this, MyProfileActivity::class.java).apply {
                putExtra("uid", uid)
                putExtra("email", email)
            })
            closeMenu()
        }
        binding.fabShowMap.setOnClickListener {
            startActivity(Intent(this, MapsActivity::class.java).apply { putExtra("showAll", true) })
            closeMenu()
        }
        binding.fabLogout.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(this, AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    private fun openMenu() {
        binding.fabProfile.visibility = View.VISIBLE
        binding.fabShowMap.visibility = View.VISIBLE
        binding.fabLogout.visibility = View.VISIBLE
        isMenuOpen = true
    }

    private fun closeMenu() {
        binding.fabProfile.visibility = View.GONE
        binding.fabShowMap.visibility = View.GONE
        binding.fabLogout.visibility = View.GONE
        isMenuOpen = false
    }
}