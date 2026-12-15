package com.bignerdranch.android.zd7_v9_romanov

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v9_romanov.data.AppDatabase
import com.bignerdranch.android.zd7_v9_romanov.data.Student
import kotlinx.coroutines.launch

class StudentListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var searchEdit: EditText
    private lateinit var adapter: StudentAdapter

    var PREFS_ACCESS = "editAccess"
    var editAccess : Int = 0

    lateinit var preferencesAccess: SharedPreferences
    private val students = mutableListOf<Student>()
    private var universityId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        universityId = arguments?.getLong("universityId") ?: 0L
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_student_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



        recyclerView = view.findViewById(R.id.studentsRecycler)
        progressBar = view.findViewById(R.id.progressBar)
        searchEdit = view.findViewById(R.id.searchEdit)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = StudentAdapter(students) { student ->
            val fragment = StudentDetailsFragment.newInstance(student.id, universityId)
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
        }
        recyclerView.adapter = adapter

        view.findViewById<Button>(R.id.searchStudentListBtn).setOnClickListener { doSearch() }
        view.findViewById<Button>(R.id.refreshStudentListBtn).setOnClickListener { loadStudents() }

        view.findViewById<Button>(R.id.addStudentBtn).setOnClickListener {
            val fragment = StudentDetailsFragment.newInstance(0L, universityId)
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
        }

        loadStudents()

        preferencesAccess = requireActivity().getSharedPreferences(PREFS_ACCESS, Context.MODE_PRIVATE)

        editAccess = preferencesAccess.getInt("editAccess",0)

        if (editAccess == 0)
        {
            val addButton = view.findViewById<Button>(R.id.addStudentBtn)
                addButton.visibility = View.GONE
        }
    }

    private fun loadStudents() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            val list = AppDatabase.get(requireContext()).studentDao().getByUniversity(universityId)
            students.clear()
            students.addAll(list)

            val tvGroupsInfo = view?.findViewById<TextView>(R.id.tvGroupsInfo)
            val paidStudents = list.count { it.budgetSpecialty == null }
            val groups = Math.ceil(paidStudents / 15.0).toInt()

            tvGroupsInfo?.text = getString(R.string.student_groups_info, paidStudents, groups)

            adapter.notifyDataSetChanged()
            progressBar.visibility = View.GONE
        }
    }

    private fun doSearch() {
        val query = searchEdit.text.toString().trim().lowercase()
        if (query.isEmpty()) {
            loadStudents()
            return
        }
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            val list = AppDatabase.get(requireContext()).studentDao().getByUniversity(universityId)
            val filtered = list.filter {
                it.fullName.lowercase().contains(query) || it.specialties.any { spec -> spec.lowercase().contains(query) }
            }
            students.clear()
            students.addAll(filtered)
            adapter.notifyDataSetChanged()
            progressBar.visibility = View.GONE
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(universityId: Long) = StudentListFragment().apply {
            arguments = Bundle().apply { putLong("universityId", universityId) }
        }
    }
}