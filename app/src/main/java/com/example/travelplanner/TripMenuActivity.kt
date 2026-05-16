package com.example.travelplanner

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import com.google.firebase.auth.FirebaseAuth


class TripMenuActivity : AppCompatActivity() {
    private lateinit var menu_BTN_itinerary: MaterialButton

    private lateinit var menu_BTN_tasks: MaterialButton

    private lateinit var menu_BTN_files: MaterialButton

    private lateinit var menu_BTN_back: MaterialButton

    private lateinit var  menu_BTN_share: MaterialButton

    private lateinit var menu_LBL_read: MaterialTextView
    private var tripId: String? = null

    private var ownerId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_trip_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.menu_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        tripId = intent.getStringExtra("tripId")
        ownerId = intent.getStringExtra("ownerId")

        if (tripId.isNullOrBlank() || ownerId.isNullOrBlank()) {
            Toast.makeText(this, "Missing trip data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        findViews()
        setupPermissionsUi()

        initViews()

    }


    private fun isOwner(): Boolean {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        return currentUid == ownerId
    }

    private fun setupPermissionsUi() {
        if (isOwner()) {
            menu_BTN_share.visibility = View.VISIBLE
            menu_LBL_read.visibility = View.GONE
        } else {
            menu_BTN_share.visibility = View.GONE
            menu_LBL_read.visibility = View.VISIBLE
        }
    }

    private fun initViews() {
        menu_BTN_itinerary.setOnClickListener {view: View ->
            itinerary()
        }
        menu_BTN_tasks.setOnClickListener { view: View ->
            tasks()

        }
        menu_BTN_files.setOnClickListener { view: View ->
            files()
        }
        menu_BTN_back.setOnClickListener { view: View ->
            back()
        }
        menu_BTN_share.setOnClickListener { view: View ->
            share()
        }
    }

    private fun findViews() {
        menu_BTN_itinerary = findViewById(R.id.menu_BTN_itinerary)
        menu_BTN_tasks = findViewById(R.id.menu_BTN_tasks)
        menu_BTN_files = findViewById(R.id.menu_BTN_files)
        menu_BTN_back = findViewById(R.id.menu_BTN_back)
        menu_BTN_share = findViewById(R.id.menu_BTN_share)
        menu_LBL_read = findViewById(R.id.menu_LBL_read)

    }
    private fun back(){
        finish()
    }
    private fun itinerary() {
        val intent = Intent(this, DaysListActivity::class.java)
        intent.putExtra("tripId", tripId)
        intent.putExtra("ownerId", ownerId)
        startActivity(intent)
    }

    private fun tasks() {
        val intent = Intent(this, TasksListActivity::class.java)
        intent.putExtra("tripId", tripId)
        intent.putExtra("ownerId", ownerId)
        startActivity(intent)
    }

    private fun files() {
        val intent = Intent(this, FilesListActivity::class.java)
        intent.putExtra("tripId", tripId)
        intent.putExtra("ownerId", ownerId)
        startActivity(intent)
    }

    private fun share() {
        val intent = Intent(this, ShareTripActivity::class.java)
        intent.putExtra("tripId", tripId)
        intent.putExtra("ownerId", ownerId)
        startActivity(intent)
    }

}