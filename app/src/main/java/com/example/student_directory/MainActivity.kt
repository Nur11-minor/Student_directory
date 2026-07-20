package com.example.student_directory

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: StudentViewModel by viewModels {
        val database = StudentDatabase.getDatabase(this)
        val repository = StudentRepository(database.studentDao())
        StudentViewModelFactory(repository)
    }

    private lateinit var adapter: StudentAdapter
    private var allStudentsList: List<Student> = emptyList()
    
    private var currentSortOrder: String = "Latest"
    private var currentSearchQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)
        val txtStudentCount = findViewById<TextView>(R.id.txtStudentCount)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val btnFilter = findViewById<ImageButton>(R.id.btnFilter)

        adapter = StudentAdapter(
            onItemClick = { student -> showDetailsDialog(student) },
            onEditClick = { student -> navigateToAddEdit(student) },
            onDeleteClick = { student -> viewModel.delete(student) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.allStudents.collect { students ->
                allStudentsList = students
                applyFiltersAndSort()
                txtStudentCount.text = getString(R.string.total_students, students.size)
            }
        }

        fabAdd.setOnClickListener {
            navigateToAddEdit(null)
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                currentSearchQuery = newText ?: ""
                applyFiltersAndSort()
                return true
            }
        })

        btnFilter.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            
            popup.menu.add("A-Z")
            popup.menu.add("Z-A")
            popup.menu.add("Latest")
            popup.menu.add("Oldest")
            
            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "A-Z", "Z-A", "Latest", "Oldest" -> {
                        currentSortOrder = item.title.toString()
                        applyFiltersAndSort()
                    }
                }
                true
            }
            popup.show()
        }
    }

    private fun applyFiltersAndSort() {
        var filteredList = if (currentSearchQuery.isEmpty()) {
            allStudentsList
        } else {
            allStudentsList.filter { 
                it.name.contains(currentSearchQuery, ignoreCase = true) || 
                it.email.contains(currentSearchQuery, ignoreCase = true) 
            }
        }

        filteredList = when (currentSortOrder) {
            "A-Z" -> filteredList.sortedBy { it.name }
            "Z-A" -> filteredList.sortedByDescending { it.name }
            "Oldest" -> filteredList.sortedBy { it.id }
            else -> filteredList.sortedByDescending { it.id } // "Latest"
        }

        adapter.submitList(filteredList)
    }

    private fun showDetailsDialog(student: Student) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_student_details, null)
        val detailName = dialogView.findViewById<TextView>(R.id.detailName)
        val detailEmail = dialogView.findViewById<TextView>(R.id.detailEmail)
        val detailContact = dialogView.findViewById<TextView>(R.id.detailContact)
        val detailGender = dialogView.findViewById<TextView>(R.id.detailGender)
        val detailBirthplace = dialogView.findViewById<TextView>(R.id.detailBirthplace)
        val btnClose = dialogView.findViewById<Button>(R.id.btnClose)

        detailName.text = student.name
        detailEmail.text = "Email: ${student.email}"
        detailContact.text = "Contact: ${student.contact}"
        detailGender.text = "Gender: ${student.gender}"
        detailBirthplace.text = "Birthplace: ${student.birthplace}"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun navigateToAddEdit(student: Student?) {
        val intent = Intent(this, AddStudentActivity::class.java)
        if (student != null) {
            intent.putExtra("STUDENT_ID", student.id)
            intent.putExtra("STUDENT_NAME", student.name)
            intent.putExtra("STUDENT_EMAIL", student.email)
            intent.putExtra("STUDENT_CONTACT", student.contact)
            intent.putExtra("STUDENT_GENDER", student.gender)
            intent.putExtra("STUDENT_BIRTHPLACE", student.birthplace)
        }
        startActivity(intent)
    }
}
