package com.bignerdranch.android.zd7_v9_romanov

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.google.gson.Gson
import kotlin.toString

class LoginFragment : Fragment() {

    lateinit var loginText: EditText
    lateinit var passwordText: EditText
    lateinit var registerButton: Button
    lateinit var preferences: SharedPreferences
    lateinit var ed: SharedPreferences.Editor
    lateinit var spinner: Spinner

    var PREFS_FILE1 = "Account"
    var PREFS_FILE2 = "govAccount"
    var PREFS_FILE3 = "teacherAccount"

    var PREFS_ACCESS = "editAccess"

    lateinit var preferencesAccess: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        spinner = view.findViewById(R.id.accessSpinner)

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listOf(
                getString(R.string.role_student),
                getString(R.string.role_ministry),
                getString(R.string.role_teacher)
            )
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinner.adapter = adapter
        registerButton = view.findViewById(R.id.registerBtn)

        registerButton.setOnClickListener {
            handler(view)
        }
    }

    fun handler(view: View) {
        loginText = view.findViewById(R.id.loginText)
        passwordText = view.findViewById(R.id.passwordText)

        var editAccess: Int = 0

        if (spinner.selectedItemPosition == 0) {
            preferences = requireActivity().getSharedPreferences(PREFS_FILE1, Context.MODE_PRIVATE)
            editAccess = 0
        } else if (spinner.selectedItemPosition == 1) {
            editAccess = 2
            preferences = requireActivity().getSharedPreferences(PREFS_FILE2, Context.MODE_PRIVATE)
        } else {
            editAccess = 1
            preferences = requireActivity().getSharedPreferences(PREFS_FILE3, Context.MODE_PRIVATE)
        }

        var account: Account = Account(loginText.text.toString(), passwordText.text.toString())
        var savedAccount = Gson().fromJson(preferences.getString("account", ""), Account::class.java)
        var firstLaunch: Boolean = preferences.getBoolean("firstLaunch", true)
        ed = preferences.edit()

        if (account.login == "" || account.password == "") {
            val alert = AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.error))
                .setMessage(getString(R.string.error_empty_credentials))
                .setPositiveButton(getString(R.string.ok), null)
                .create()
                .show()
        } else if (firstLaunch) {
            if (passwordText.text.length < 6) {
                val alert = AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.error))
                    .setMessage(getString(R.string.error_password_length))
                    .setPositiveButton(getString(R.string.ok), null)
                    .create()
                    .show()
                return
            }
            val JSONAccount = Gson().toJson(account)
            ed.putString("account", JSONAccount)
            firstLaunch = false
            ed.putBoolean("firstLaunch", firstLaunch)
            ed.apply()

            goToUniversityList(editAccess)

        } else if (account.login == savedAccount.login && account.password == savedAccount.password) {
            goToUniversityList(editAccess)
        } else {
            val alert = AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.error))
                .setMessage(getString(R.string.error_invalid_credentials))
                .setPositiveButton(getString(R.string.ok), null)
                .create()
                .show()
        }
    }

    private fun goToUniversityList(editAccess: Int) {
        val fragmentManager: FragmentManager = parentFragmentManager
        val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()

        val args = Bundle()
        args.putInt("editAccess", editAccess)

        preferencesAccess = requireActivity().getSharedPreferences(PREFS_ACCESS, Context.MODE_PRIVATE)
        ed = preferencesAccess.edit()

        ed.putInt("editAccess", editAccess)
        ed.apply()


        val fragment = UniversityListFragment()
        fragment.arguments = args

        fragmentTransaction.replace(R.id.fragment_container, fragment)
        fragmentTransaction.addToBackStack(LoginFragment().toString())
        fragmentTransaction.commit()
    }
}