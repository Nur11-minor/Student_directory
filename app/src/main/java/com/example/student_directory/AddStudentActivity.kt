package com.example.student_directory

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class AddStudentActivity : AppCompatActivity() {

    private val viewModel: StudentViewModel by viewModels {
        val database = StudentDatabase.getDatabase(this)
        val repository = StudentRepository(database.studentDao())
        StudentViewModelFactory(repository)
    }

    private var studentToEdit: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_student)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etContact = findViewById<TextInputEditText>(R.id.etContact)
        val spinnerGender = findViewById<Spinner>(R.id.spinnerGender)
        val spinnerBirthplace = findViewById<Spinner>(R.id.spinnerBirthplace)
        val btnSave = findViewById<Button>(R.id.btnSave)

        // Setup Spinners
        val genderAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.gender_array,
            android.R.layout.simple_spinner_item
        )
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = genderAdapter

        val countryAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.countries_array,
            android.R.layout.simple_spinner_item
        )
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerBirthplace.adapter = countryAdapter

        // Check if editing
        val studentId = intent.getIntExtra("STUDENT_ID", -1)
        val studentName = intent.getStringExtra("STUDENT_NAME")
        val studentEmail = intent.getStringExtra("STUDENT_EMAIL")
        val studentContact = intent.getStringExtra("STUDENT_CONTACT")
        val studentGender = intent.getStringExtra("STUDENT_GENDER")
        val studentBirthplace = intent.getStringExtra("STUDENT_BIRTHPLACE")

        if (studentId != -1) {
            studentToEdit = Student(
                id = studentId,
                name = studentName ?: "",
                email = studentEmail ?: "",
                contact = studentContact ?: "",
                gender = studentGender ?: "",
                birthplace = studentBirthplace ?: ""
            )
            
            supportActionBar?.title = getString(R.string.edit_student_title)
            etName.setText(studentToEdit?.name)
            etEmail.setText(studentToEdit?.email)
            etContact.setText(studentToEdit?.contact)
            
            val genderPos = genderAdapter.getPosition(studentToEdit?.gender)
            if (genderPos >= 0) spinnerGender.setSelection(genderPos)
            
            val countryPos = countryAdapter.getPosition(studentToEdit?.birthplace)
            if (countryPos >= 0) spinnerBirthplace.setSelection(countryPos)
            
            btnSave.text = getString(R.string.update_student)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val contact = etContact.text.toString().trim()
            val gender = spinnerGender.selectedItem.toString()
            val birthplace = spinnerBirthplace.selectedItem.toString()

            if (name.isNotEmpty() && email.isNotEmpty() && contact.isNotEmpty()) {
                if (studentToEdit != null) {
                    viewModel.update(
                        studentToEdit!!.copy(
                            name = name,
                            email = email,
                            contact = contact,
                            gender = gender,
                            birthplace = birthplace
                        )
                    )
                    Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.insert(
                        Student(
                            name = name,
                            email = email,
                            contact = contact,
                            gender = gender,
                            birthplace = birthplace
                        )
                    )
                    Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show()
                }
                finish()
            } else {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
