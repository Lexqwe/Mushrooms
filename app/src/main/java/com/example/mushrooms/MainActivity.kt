package com.example.mushrooms

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.mushrooms.databinding.ActivityMainBinding
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
//        enableEdgeToEdge()
        setContentView(binding.root)
        setFragment(HomeFragment.newInstance())
        binding.buttonNav.setOnItemSelectedListener { item ->
            when(item.itemId){
                R.id.Home -> {
                    setFragment(HomeFragment.newInstance())
                    true
                }
                R.id.Search -> {
                    setFragment(SearchFragment.newInstance())
                    true
                }
                R.id.Glossary -> {
                    setFragment(GlossaryFragment.newInstance())
                    true
                }
                else -> false
            }
        }
    }

    fun setFragment(fragment: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.place_holder, fragment)
            .commit()

    }
    fun setFragmentNavSelect(fragment: Fragment, menuItemId: Int) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.place_holder, fragment)
            .commit()

        binding.buttonNav.selectedItemId = menuItemId
    }

}