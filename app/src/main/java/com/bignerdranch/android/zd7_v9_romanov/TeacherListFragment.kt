package com.bignerdranch.android.zd7_v9_romanov

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v9_romanov.data.AppDatabase
import com.bignerdranch.android.zd7_v9_romanov.data.Teacher
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class TeacherListFragment : Fragment() {

    var PREFS_ACCESS = "editAccess"
    var editAccess : Int = 0

    lateinit var preferencesAccess: SharedPreferences

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TeacherAdapter

    // Полный список из БД
    private val allTeachers = mutableListOf<Teacher>()
    // Отфильтрованный список для отображения
    private val displayedTeachers = mutableListOf<Teacher>()

    private var universityId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        universityId = arguments?.getLong("universityId") ?: 0L
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_teacher_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.teachersRecycler)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = TeacherAdapter(displayedTeachers) { teacher ->
            val fragment = TeacherDetailsFragment.newInstance(teacher.id, universityId)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null).commit()
        }
        recyclerView.adapter = adapter

        // Обработчик кнопки "Добавить"
        view.findViewById<Button>(R.id.addTeacherBtn).setOnClickListener {
            val fragment = TeacherDetailsFragment.newInstance(0L, universityId)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null).commit()
        }

        // Обработчик кнопки "Поиск"
        val searchEdit = view.findViewById<EditText>(R.id.searchTeacherEdit)
        view.findViewById<Button>(R.id.searchTeacherBtn).setOnClickListener {
            doSearch(searchEdit.text.toString().trim())
        }



        loadTeachers()

        preferencesAccess = requireActivity().getSharedPreferences(PREFS_ACCESS, Context.MODE_PRIVATE)

        editAccess = preferencesAccess.getInt("editAccess",0)

        if (editAccess == 0)
        {
            val addButton = view.findViewById<Button>(R.id.addTeacherBtn)
            addButton.visibility = View.GONE
        }

        // Нижняя навигация
        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNavigationTeachers)
        bottomNav.selectedItemId = R.id.nav_teachers
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_teachers -> true
                R.id.nav_universities -> {val fragment = UniversityListFragment.newInstance(editAccess)
                    parentFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
                    true}
                else -> false
            }
        }
    }

    private fun loadTeachers() {
        lifecycleScope.launch {
            // Загружаем всех преподавателей этого вуза
            val list = AppDatabase.get(requireContext()).teacherDao().getByUniversity(universityId)

            allTeachers.clear()
            allTeachers.addAll(list)

            // Изначально показываем всех
            displayedTeachers.clear()
            displayedTeachers.addAll(allTeachers)
            adapter.notifyDataSetChanged()
        }
    }

    private fun doSearch(query: String) {
        if (query.isEmpty()) {
            // Если строка пустая, показываем всех
            displayedTeachers.clear()
            displayedTeachers.addAll(allTeachers)
        } else {
            // Фильтруем по ФИО или по специальностям
            val filtered = allTeachers.filter { teacher ->
                val matchesName = teacher.fullName.contains(query, ignoreCase = true)
                val matchesSpec = teacher.specialties.any { it.contains(query, ignoreCase = true) }
                matchesName || matchesSpec
            }

            displayedTeachers.clear()
            displayedTeachers.addAll(filtered)
        }
        adapter.notifyDataSetChanged()
    }

    companion object {
        @JvmStatic
        fun newInstance(universityId: Long) = TeacherListFragment().apply {
            arguments = Bundle().apply { putLong("universityId", universityId) }
        }
    }
}