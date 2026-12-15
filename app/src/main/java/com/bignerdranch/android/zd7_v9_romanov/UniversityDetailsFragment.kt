package com.bignerdranch.android.zd7_v9_romanov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bignerdranch.android.zd7_v9_romanov.data.AppDatabase
import com.bignerdranch.android.zd7_v9_romanov.data.UniversityItem
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class UniversityDetailsFragment : Fragment() {

    private var universityId: Long = 0L
    private var editAccess: Int = 0
    private var currentUni: UniversityItem? = null
    private lateinit var db: AppDatabase

    private lateinit var nameEdit: EditText
    private lateinit var countryEdit: EditText
    private lateinit var regionEdit: EditText
    private lateinit var photoUrlEdit: EditText
    private lateinit var imageView: ImageView

    companion object {
        private const val ARG_ID = "id"
        private const val ARG_ACCESS = "editAccess"

        @JvmStatic
        fun newInstance(id: Long, editAccess: Int = 0) = UniversityDetailsFragment().apply {
            arguments = Bundle().apply {
                putLong(ARG_ID, id)
                putInt(ARG_ACCESS, editAccess)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        universityId = arguments?.getLong(ARG_ID) ?: 0L
        editAccess = arguments?.getInt(ARG_ACCESS) ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_university_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.get(requireContext())

        nameEdit = view.findViewById(R.id.detailUniName)
        countryEdit = view.findViewById(R.id.detailUniCountry)
        regionEdit = view.findViewById(R.id.detailUniRegion)
        photoUrlEdit = view.findViewById(R.id.detailUniPhotoUrl)
        imageView = view.findViewById(R.id.detailUniImage)

        val adminControls = view.findViewById<LinearLayout>(R.id.adminControls)
        val btnSave = view.findViewById<Button>(R.id.btnSaveUniversity)
        val btnDelete = view.findViewById<Button>(R.id.btnDeleteUniversity)
        val btnStudents = view.findViewById<Button>(R.id.btnStudentList)
        val btnTeachers = view.findViewById<Button>(R.id.btnTeacherList)

        if (editAccess != 2) {
            adminControls.visibility = View.GONE
            nameEdit.isEnabled = false
            countryEdit.isEnabled = false
            regionEdit.isEnabled = false
            photoUrlEdit.visibility = View.GONE
        }

        btnSave.setOnClickListener { saveUniversity() }
        btnDelete.setOnClickListener { showDeleteDialog() }

        btnStudents.setOnClickListener {
            val fragment = StudentListFragment.newInstance(universityId)
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
        }

        btnTeachers.setOnClickListener {
            val fragment = TeacherListFragment.newInstance(universityId)
            parentFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).addToBackStack(null).commit()
        }

        loadUniversity()
    }

    private fun loadUniversity() {
        lifecycleScope.launch {
            currentUni = db.universityDao().getById(universityId)
            currentUni?.let { uni ->
                nameEdit.setText(uni.name)
                countryEdit.setText(uni.country)
                regionEdit.setText(uni.region)
                photoUrlEdit.setText(uni.photoUrl ?: "")

                if (!uni.photoUrl.isNullOrEmpty()) {
                    Picasso.get()
                        .load(uni.photoUrl)
                        .placeholder(R.drawable.icon)
                        .error(R.drawable.error)
                        .into(imageView)
                }
                else
                {
                    imageView.setImageResource(R.drawable.icon)
                }
            }
        }
    }

    private fun saveUniversity() {
        val uni = currentUni ?: return
        val newName = nameEdit.text.toString().trim()
        val newCountry = countryEdit.text.toString().trim()
        val newRegion = regionEdit.text.toString().trim()
        val newPhoto = photoUrlEdit.text.toString().trim().ifEmpty { null }

        if (newName.isEmpty() || newCountry.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.error_fill_name_country), Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val updated = uni.copy(name = newName, country = newCountry, region = newRegion, photoUrl = newPhoto)
            db.universityDao().update(updated)
            currentUni = updated

            if (!newPhoto.isNullOrEmpty()) Picasso.get()
                .load(newPhoto)
                .placeholder(R.drawable.icon)
                .error(R.drawable.error)
                .into(imageView)
            Toast.makeText(requireContext(), getString(R.string.data_saved), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.delete))
            .setMessage(getString(R.string.delete_university_confirm))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                lifecycleScope.launch {
                    db.universityDao().deleteById(universityId)
                    Toast.makeText(requireContext(), getString(R.string.deleted), Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}