package com.bignerdranch.android.zd7_v9_romanov.data

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import kotlinx.coroutines.launch
import java.net.URLEncoder

class UniversityRepository(context: Context) {
    private val db = AppDatabase.get(context)
    private val dao = db.universityDao()
    private val specDao = db.specialtyDao()
    private val queue: RequestQueue = Volley.newRequestQueue(context)

    /** Стандартные специальности для предзаполнения. */
    private val defaultSpecialties = listOf(
        "Программная инженерия", "Информатика", "Экономика",
        "Бухгалтерский учёт", "Педагогика", "Дизайн"
    )

    fun syncFromApi(onDone: (Result<Int>) -> Unit) {
        val url = "http://universities.hipolabs.com/search?country=Belarus"
        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                kotlinx.coroutines.GlobalScope.launch {
                    var count = 0
                    for (i in 0 until response.length()) {
                        val obj = response.getJSONObject(i)
                        val name = obj.optString("name", "Без названия")
                        val country = obj.optString("country", "")
                        val encoded = URLEncoder.encode(name, "UTF-8")
                        val photoUrl = "https://ui-avatars.com/api/?name=$encoded&background=EEEEEE&color=212121&size=60"

                        val existing = dao.findByNameAndCountry(name, country)
                        val id = if (existing == null) {
                            dao.insert(UniversityItem(name = name, region = "Не указан",
                                country = country, photoUrl = photoUrl))
                        } else existing.id


                        if (specDao.getByUniversity(id).isEmpty()) {
                            specDao.insertAll(defaultSpecialties.map {
                                Specialty(universityId = id, name = it)
                            })
                        }
                        count++
                    }
                    onDone(Result.success(count))
                }
            },
            { e -> onDone(Result.failure(e)) }
        )
        queue.add(request)
    }

    suspend fun getAll() = dao.getAll()
    suspend fun getById(id: Long) = dao.getById(id)
    suspend fun update(u: UniversityItem) = dao.update(u)
    suspend fun delete(id: Long) = dao.deleteById(id)   // добавьте в DAO
}