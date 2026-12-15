package com.bignerdranch.android.zd7_v9_romanov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v9_romanov.data.UniversityItem
import com.bignerdranch.android.zd7_v9_romanov.data.UniversityRepository
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class UniversityListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var searchEdit: EditText
    private lateinit var adapter: UniversityAdapter

    private val universities = mutableListOf<UniversityItem>()
    private lateinit var repo: UniversityRepository
    private var editAccess = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editAccess = arguments?.getInt("editAccess") ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_university_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.universityRecycler)
        progressBar = view.findViewById(R.id.progressBar)
        searchEdit = view.findViewById(R.id.searchEdit)

        // Настраиваем RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        // SnapHelper делает так, чтобы карточка останавливалась ровно по центру
        val snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(recyclerView)

        // Инициализируем адаптер
        adapter = UniversityAdapter(universities) { item ->
            val f = if (editAccess == 2) {
                UniversityDetailsFragment.newInstance(item.id, editAccess)
            } else {
                StudentListFragment.newInstance(item.id)
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, f)
                .addToBackStack(null).commit()
        }
        recyclerView.adapter = adapter

        // Нижняя навигация
        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_teachers -> {
                    val fragment = TeacherListFragment.newInstance(0L)
                    parentFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
                    true
                }
                R.id.nav_universities -> true
                else -> false
            }
        }

        repo = UniversityRepository(requireContext())

        // Кнопка обновления
        view.findViewById<Button>(R.id.refreshBtn).setOnClickListener { syncAndReload() }

        // Кнопка поиска (текстовый watcher)
        searchEdit.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val q = s.toString().trim()
                lifecycleScope.launch {
                    val list = repo.getAll().filter { it.name.contains(q, ignoreCase = true) }
                    universities.clear()
                    universities.addAll(list)
                    adapter.notifyDataSetChanged()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        loadFromDb()
    }

    private fun loadFromDb() {
        lifecycleScope.launch {
            val list = repo.getAll()
            universities.clear()
            universities.addAll(list)
            adapter.notifyDataSetChanged()

            if (list.isEmpty()) {
                Toast.makeText(requireContext(), "База пуста. Нажмите 'Обновить' для загрузки.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun syncAndReload() {
        progressBar.visibility = View.VISIBLE
        repo.syncFromApi { r ->
            requireActivity().runOnUiThread {
                progressBar.visibility = View.GONE
                r.onSuccess {
                    Toast.makeText(requireContext(), getString(R.string.loaded_count, it), Toast.LENGTH_SHORT).show()
                    loadFromDb()
                }.onFailure {
                    Toast.makeText(requireContext(), getString(R.string.error_loading, it.message), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(editAccess: Int) = UniversityListFragment().apply {
            arguments = Bundle().apply { putInt("editAccess", editAccess) }
        }
    }
}