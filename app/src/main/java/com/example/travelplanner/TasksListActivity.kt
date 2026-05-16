package com.example.travelplanner

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travelplanner.adapters.TaskAdapter
import com.example.travelplanner.databinding.ActivityTaskListBinding
import com.example.travelplanner.interfaces.TaskCallback
import com.example.travelplanner.model.TaskItem
import com.example.travelplanner.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth


class TasksListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskListBinding
    private val taskRepository = TaskRepository()
    private lateinit var adapter: TaskAdapter
    private var tripId: String = ""
    private var ownerId: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTaskListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tripId = intent.getStringExtra("tripId") ?: ""
        ownerId = intent.getStringExtra("ownerId") ?: ""

        if (tripId.isBlank() || ownerId.isBlank()) {
            Toast.makeText(this, "Missing trip data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        adapter = TaskAdapter()
        adapter.taskCallback = object : TaskCallback {
            override fun checkButtonClicked(task: TaskItem, position: Int, isChecked: Boolean) {
                toggleTaskDone(task, position, isChecked)
            }
        }

        binding.tasksRVList.adapter = adapter
        binding.tasksRVList.layoutManager = LinearLayoutManager(this).apply {
            orientation = RecyclerView.VERTICAL
        }
        setupPermissionsUi()
        loadTasks()
        binding.tasksBTNAdd.setOnClickListener {
            val title = binding.tasksETTitle.text?.toString()?.trim().orEmpty()
            addTask(title)
            binding.tasksETTitle.setText("")
        }
        binding.tasksBTNBack.setOnClickListener {
            finish()
        }

    }

    private fun isOwner(): Boolean {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        return currentUid == ownerId
    }

    private fun setupPermissionsUi() {
        val owner = isOwner()

        adapter.canEditTasks = owner

        if (owner) {
            binding.tasksLBLRead.visibility = View.GONE
            binding.tasksETTitle.isEnabled = true
            binding.tasksBTNAdd.isEnabled = true
            binding.tasksTILTitle.isEnabled = true
        } else {
            binding.tasksLBLRead.visibility = View.VISIBLE

            binding.tasksETTitle.isEnabled = false
            binding.tasksBTNAdd.isEnabled = false
            binding.tasksTILTitle.isEnabled = false
        }

        adapter.notifyDataSetChanged()
    }



    private fun loadTasks() {
        taskRepository.loadTasks(
            ownerId = ownerId,
            tripId = tripId,
            onSuccess = { tasks ->
                adapter.tasks = tasks
                adapter.notifyDataSetChanged()
            },
            onError = { e ->
                Log.e("TASKS", "loadTasks failed", e)
                Toast.makeText(this, "Failed loading tasks", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun addTask(titleInput: String) {
        taskRepository.addTask(
            ownerId = ownerId,
            tripId = tripId,
            titleInput = titleInput,
            currentTasks = adapter.tasks,
            onSuccess = {
                loadTasks()
            },
            onError = { e ->
                Log.e("TASKS", "addTask failed", e)
                Toast.makeText(this, "Failed adding task", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun toggleTaskDone(
        task: TaskItem,
        position: Int,
        isChecked: Boolean
    ) {
        if (task.id.isBlank()) {
            Toast.makeText(this, "Missing task id", Toast.LENGTH_SHORT).show()
            adapter.notifyItemChanged(position)
            return
        }

        taskRepository.updateTaskDone(
            ownerId = ownerId,
            tripId = tripId,
            taskId = task.id,
            isDone = isChecked,
            onSuccess = {
                task.isDone = isChecked

                adapter.tasks = adapter.tasks.toMutableList().also { list ->
                    list[position].isDone = isChecked
                }

                adapter.notifyItemChanged(position)

                Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show()
            },
            onError = { e ->
                Log.e("TASKS", "updateTaskDone failed", e)

                Toast.makeText(
                    this,
                    e.message ?: "Failed updating task",
                    Toast.LENGTH_LONG
                ).show()

                adapter.notifyItemChanged(position)
            }
        )
    }
}