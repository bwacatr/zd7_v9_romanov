package com.bignerdranch.android.zd7_v9_romanov






import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.bignerdranch.android.zd7_v9_romanov.data.UniversityItem
import org.json.JSONArray
import java.net.URLEncoder

class UniversityListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: UniversityAdapter
    private val universities = mutableListOf<UniversityItem>()

    private lateinit var requestQueue: RequestQueue

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_university_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        progressBar = view.findViewById(R.id.progressBar)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val editAccess = arguments?.getInt("editAccess")

        if (editAccess == 2) {
            adapter = UniversityAdapter(universities) { item ->
                val fragment =
                    UniversityDetailsFragment.newInstance(item.id, item.name, item.region)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }
        else
        {
            adapter = UniversityAdapter(universities) { item ->
                val fragment =
                    StudentListFragment.newInstance(item.id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }

        recyclerView.adapter = adapter

        requestQueue = Volley.newRequestQueue(requireContext())
        loadUniversities()
    }

    private fun loadUniversities() {
        progressBar.visibility = View.VISIBLE
        val url = "http://universities.hipolabs.com/search?country=Belarus"

        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response -> parseResponse(response) },
            { error ->
                progressBar.visibility = View.GONE
                Toast.makeText(requireContext(),
                    "Ошибка загрузки: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )

        requestQueue.add(request)
    }

    private fun parseResponse(response: JSONArray) {
        universities.clear()
        for (i in 0 until response.length()) {
            val obj = response.getJSONObject(i)
            val name = obj.optString("name", "Без названия")
            val country = obj.optString("country", "")

            val encoded = URLEncoder.encode(name, "UTF-8")
            val photoUrl = "https://ui-avatars.com/api/?name=$encoded&background=EEEEEE&color=212121&size=60"
            universities.add(UniversityItem(name, country, photoUrl))
        }
        adapter.notifyDataSetChanged()
        progressBar.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requestQueue.cancelAll { true } // отменяем запросы при уничтожении View
    }

    companion object {
        @JvmStatic
        fun newInstance() = UniversityListFragment()
    }
}