package com.bignerdranch.android.zd7_v9_romanov

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bignerdranch.android.zd7_v9_romanov.data.AppDatabase
import com.bignerdranch.android.zd7_v9_romanov.data.Specialty
import com.bignerdranch.android.zd7_v9_romanov.data.Student
import kotlinx.coroutines.launch
import java.util.Calendar

class StudentDetailsFragment : Fragment() {

    private var studentId: Long = 0L
    private var universityId: Long = 0L
    private var currentStudent: Student? = null
    private var availableSpecialties: List<Specialty> = emptyList()
    private val specialtyCheckBoxes = mutableListOf<CheckBox>()

    private lateinit var db: AppDatabase
    private lateinit var etFullName: EditText
    private lateinit var etBirthDate: EditText
    private lateinit var etScore: EditText
    private lateinit var specialtiesContainer: LinearLayout
    private lateinit var spinnerBudget: Spinner
    private lateinit var tvTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        studentId = arguments?.getLong("studentId") ?: 0L
        universityId = arguments?.getLong("universityId") ?: 0L
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_student_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.get(requireContext())

        etFullName = view.findViewById(R.id.etFullName)
        etBirthDate = view.findViewById(R.id.etBirthDate)
        etScore = view.findViewById(R.id.etScore)
        specialtiesContainer = view.findViewById(R.id.specialtiesContainer)
        spinnerBudget = view.findViewById(R.id.spinnerBudget)
        tvTitle = view.findViewById(R.id.tvTitle)

        val btnSave = view.findViewById<Button>(R.id.btnSaveStudent)
        val btnDelete = view.findViewById<Button>(R.id.btnDeleteStudent)

        if (studentId == 0L) {
            tvTitle.text = getString(R.string.title_add_student)
            btnDelete.visibility = View.GONE
        } else {
            tvTitle.text = getString(R.string.title_edit_student)
            btnDelete.visibility = View.VISIBLE
        }

        setupDatePicker()
        loadSpecialtiesAndStudent()

        btnSave.setOnClickListener { saveStudent() }
        btnDelete.setOnClickListener { showDeleteDialog() }
    }

    private fun setupDatePicker() {
        etBirthDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val datePicker = DatePickerDialog(requireContext(),
                { _, year, month, dayOfMonth ->
                    val formattedDate = "%02d.%02d.%04d".format(dayOfMonth, month + 1, year)
                    etBirthDate.setText(formattedDate)
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }
    }

    private fun loadSpecialtiesAndStudent() {
        lifecycleScope.launch {
            availableSpecialties = db.specialtyDao().getByUniversity(universityId)
            if (studentId != 0L) {
                currentStudent = db.studentDao().getById(studentId)
                currentStudent?.let { student ->
                    etFullName.setText(student.fullName)
                    etBirthDate.setText(student.birthDate)
                    etScore.setText(student.certificateScore.toString())
                }
            }
            buildSpecialtiesUI()
            setupBudgetSpinner()
        }
    }

    private fun buildSpecialtiesUI() {
        specialtiesContainer.removeAllViews()
        specialtyCheckBoxes.clear()
        val studentSpecs = currentStudent?.specialties ?: emptyList()

        for (spec in availableSpecialties) {
            val checkBox = CheckBox(requireContext()).apply {
                text = spec.name
                textSize = 16f
                isChecked = studentSpecs.contains(spec.name)
                setOnCheckedChangeListener { _, _ -> updateBudgetSpinner() }
            }
            specialtiesContainer.addView(checkBox)
            specialtyCheckBoxes.add(checkBox)
        }
    }

    private fun setupBudgetSpinner() {
        updateBudgetSpinner()
    }

    private fun updateBudgetSpinner() {
        val selectedSpecs = specialtyCheckBoxes.filter { it.isChecked }.map { it.text.toString() }
        val spinnerItems = mutableListOf(getString(R.string.no_budget))
        spinnerItems.addAll(selectedSpecs)

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, spinnerItems)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerBudget.adapter = adapter

        currentStudent?.budgetSpecialty?.let { budget ->
            val index = spinnerItems.indexOf(budget)
            if (index >= 0) spinnerBudget.setSelection(index)
        }
    }

    private fun saveStudent() {
        val name = etFullName.text.toString().trim()
        val birth = etBirthDate.text.toString().trim()
        val scoreText = etScore.text.toString().trim()

        if (name.isEmpty() || birth.isEmpty() || scoreText.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.error_fill_all_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val score = scoreText.toDoubleOrNull() ?: 0.0
        val selectedSpecialties = specialtyCheckBoxes.filter { it.isChecked }.map { it.text.toString() }

        if (selectedSpecialties.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.error_select_specialty), Toast.LENGTH_SHORT).show()
            return
        }

        val budgetSpec = if (spinnerBudget.selectedItemPosition > 0) spinnerBudget.selectedItem.toString() else null

        if (budgetSpec != null) {
            lifecycleScope.launch {
                val budgetCount = db.studentDao().countBudgetOnSpecialty(universityId, budgetSpec)
                if (budgetCount >= 50 && currentStudent?.budgetSpecialty != budgetSpec) {
                    Toast.makeText(requireContext(), getString(R.string.error_budget_limit), Toast.LENGTH_LONG).show()
                } else {
                    performSave(name, birth, score, selectedSpecialties, budgetSpec)
                }
            }
        } else {
            performSave(name, birth, score, selectedSpecialties, null)
        }
    }

    private fun performSave(name: String, birth: String, score: Double, specs: List<String>, budgetSpec: String?) {
        lifecycleScope.launch {
            val studentToSave = Student(
                id = if (studentId == 0L) 0 else studentId,
                universityId = universityId,
                fullName = name,
                birthDate = birth,
                certificateScore = score,
                specialties = specs,
                budgetSpecialty = budgetSpec
            )
            db.studentDao().Upsert(studentToSave)
            Toast.makeText(requireContext(), getString(R.string.saved), Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    private fun showDeleteDialog() {
        currentStudent?.let { student ->
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.delete))
                .setMessage(getString(R.string.delete_student_confirm, student.fullName))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    lifecycleScope.launch {
                        db.studentDao().delete(student)
                        Toast.makeText(requireContext(), getString(R.string.deleted), Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(studentId: Long, universityId: Long) = StudentDetailsFragment().apply {
            arguments = Bundle().apply {
                putLong("studentId", studentId)
                putLong("universityId", universityId)
            }
        }
    }
}