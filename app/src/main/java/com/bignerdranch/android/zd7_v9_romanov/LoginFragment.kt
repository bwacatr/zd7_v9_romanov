package com.bignerdranch.android.zd7_v9_romanov

import android.content.Context
import android.content.SharedPreferences
import android.content.SharedPreferences.Editor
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

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [LoginFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        spinner = view.findViewById(R.id.accessSpinner)

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listOf("Для студента", "Для министерства", "для преподавателя")
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinner.adapter = adapter

        registerButton = view.findViewById(R.id.registerBtn)

        registerButton.setOnClickListener{
            handler(view)


        }
    }

    fun handler(view:View)
    {
        loginText = view.findViewById(R.id.loginText)
        passwordText = view.findViewById(R.id.passwordText)

        var editAccess: Int = 0

        if (spinner.selectedItemPosition == 0)
        {
            preferences = requireActivity().getSharedPreferences(PREFS_FILE1, Context.MODE_PRIVATE)
            editAccess = 0
        }
        else if (spinner.selectedItemPosition == 1)
        {
            editAccess = 2
            preferences = requireActivity().getSharedPreferences(PREFS_FILE2, Context.MODE_PRIVATE)
        }
        else
        {
            editAccess = 1
            preferences = requireActivity().getSharedPreferences(PREFS_FILE3, Context.MODE_PRIVATE)
        }



        var account: Account = Account(loginText.text.toString(), passwordText.text.toString())

        var savedAccount = Gson().fromJson(preferences.getString("account", ""), Account::class.java)



        var firstLaunch: Boolean = preferences.getBoolean("firstLaunch", true)
        ed = preferences.edit()


        if (account.login == "" || account.password == "")
        {


            val alert = AlertDialog.Builder(requireContext())
                .setTitle("Ошибка")
                .setMessage("Введите логин и пароль")
                .setPositiveButton("OK",null)
                .create()
                .show()


        }
        else if (firstLaunch)
        {
            if (passwordText.text.length < 6)
            {
                val alert = AlertDialog.Builder(requireContext())
                    .setTitle("Ошибка")
                    .setMessage("Пароль должен быть >= 6")
                    .setPositiveButton("OK",null)
                    .create()
                    .show()

                return
            }
            val JSONAccount = Gson().toJson(account)


            ed.putString("account",JSONAccount)


            firstLaunch = false

            ed.putBoolean("firstLaunch",firstLaunch)
            ed.apply()

            val fragmentManager: FragmentManager = parentFragmentManager
            val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()

            val args = Bundle()
            args.putInt("editAccess", editAccess)

            val fragment = UniversityListFragment()

            fragment.arguments = args

            fragmentTransaction.replace(R.id.fragment_container, fragment)
            fragmentTransaction.addToBackStack(LoginFragment.toString())
            fragmentTransaction.commit()




        }
        else if (account.login == savedAccount.login && account.password == savedAccount.password)
        {
            val fragmentManager: FragmentManager = parentFragmentManager
            val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()

            val args = Bundle()
            args.putInt("editAccess", editAccess)

            val fragment = UniversityListFragment()

            fragment.arguments = args

            fragmentTransaction.replace(R.id.fragment_container, fragment)
            fragmentTransaction.addToBackStack(LoginFragment.toString())
            fragmentTransaction.commit()
        }
        else
        {
            val alert = AlertDialog.Builder(requireContext())
                .setTitle("Ошибка")
                .setMessage("Введите правильный логин или пароль")
                .setPositiveButton("OK",null)
                .create()
                .show()
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            LoginFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}