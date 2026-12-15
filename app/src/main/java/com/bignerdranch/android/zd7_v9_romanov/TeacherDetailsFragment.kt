package com.bignerdranch.android.zd7_v9_romanov

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bignerdranch.android.zd7_v9_romanov.data.AppDatabase
import com.bignerdranch.android.zd7_v9_romanov.data.Teacher
import kotlinx.coroutines.launch
import java.util.Calendar

class TeacherDetailsFragment : Fragment() {

    private var teacherId: Long = 0L
    private var universityId: Long = 0L
    private var currentTeacher: Teacher? = null
    private lateinit var db: AppDatabase

    private lateinit var etName: EditText
    private lateinit var etBirthDate: EditText
    private lateinit var etSpecialties: EditText
    private lateinit var etHours: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        teacherId = arguments?.getLong("teacherId") ?: 0L
        universityId = arguments?.getLong("universityId") ?: 0L
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_teacher_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.get(requireContext())

        etName = view.findViewById(R.id.etTeacherName)
        etBirthDate = view.findViewById(R.id.etTeacherBirthDate)
        etSpecialties = view.findViewById(R.id.etTeacherSpecialties)
        etHours = view.findViewById(R.id.etTeacherHours)
        val title = view.findViewById(R.id.teacherDetailsTitle) as TextView

        val btnSave = view.findViewById<Button>(R.id.btnSaveTeacher)
        val btnDelete = view.findViewById<Button>(R.id.btnDeleteTeacher)

        if (teacherId == 0L) {
            btnDelete.visibility = View.GONE
            title.setText(R.string.title_add_teacher)

        } else {
            loadTeacher()
            title.setText(R.string.title_edit_teacher)
        }

        btnSave.setOnClickListener { saveTeacher() }
        btnDelete.setOnClickListener { showDeleteDialog() }

        etBirthDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                requireContext(),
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

    private fun loadTeacher() {
        lifecycleScope.launch {
            currentTeacher = db.teacherDao().getById(teacherId)
            currentTeacher?.let {
                etName.setText(it.fullName)
                etBirthDate.setText(it.birthDate)
                etSpecialties.setText(it.specialties.joinToString(", "))
                etHours.setText(it.workloadHours.toString())
            }
        }
    }

    private fun saveTeacher() {
        val name = etName.text.toString().trim()
        val birth = etBirthDate.text.toString().trim()
        val specsString = etSpecialties.text.toString().trim()
        val hoursString = etHours.text.toString().trim()

        if (name.isEmpty() || birth.isEmpty() || hoursString.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.error_fill_required_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val hours = hoursString.toIntOrNull() ?: 0
        val specs = specsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        lifecycleScope.launch {
            val teacherToSave = Teacher(
                id = if (teacherId == 0L) 0 else teacherId,
                universityId = universityId,
                fullName = name,
                birthDate = birth,
                specialties = specs,
                workloadHours = hours
            )
            db.teacherDao().upsert(teacherToSave)

            if (hours > 1440) {
                Toast.makeText(requireContext(), getString(R.string.saved_with_bonus), Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(requireContext(), getString(R.string.saved), Toast.LENGTH_SHORT).show()
            }
            parentFragmentManager.popBackStack()
        }
    }

    private fun showDeleteDialog() {
        currentTeacher?.let {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.delete))
                .setMessage(getString(R.string.delete_teacher_confirm, it.fullName))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    lifecycleScope.launch {
                        db.teacherDao().delete(it)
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
        fun newInstance(teacherId: Long, universityId: Long) = TeacherDetailsFragment().apply {
            arguments = Bundle().apply {
                putLong("teacherId", teacherId)
                putLong("universityId", universityId)
            }
        }
    }
}