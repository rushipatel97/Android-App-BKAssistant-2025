package com.bkassistant.scannerapp.home

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityHomeBinding
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.TUTORIAL
import com.bkassistant.scannerapp.utils.SharedData
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.Unregistrar

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class HomeActivity : BaseActivity() {

    lateinit var activityHomeBinding: ActivityHomeBinding
    private lateinit var navController: NavController
    private lateinit var navGraph: NavGraph
    private lateinit var unregistrar: Unregistrar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityHomeBinding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(activityHomeBinding.root)

        unregistrar = KeyboardVisibilityEvent.registerEventListener(this) { isOpen ->
            activityHomeBinding.bottomNavigationView.isVisible = !isOpen
        }

        setFragmentController()
    }

    private fun setFragmentController() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        val graphInflater = navHostFragment.navController.navInflater
        navGraph = graphInflater.inflate(R.navigation.nav_graph)
        navController = navHostFragment.navController
        var navigationTab = 1

        val tutorial = SharedData.getBool(TUTORIAL)
        if (!tutorial) {
            SharedData.saveBool(TUTORIAL, true)
            navigationTab = 0
        }

        val destination = when (navigationTab) {
            0 -> {
                R.id.tutorialFragment
            }
            1 -> {
                R.id.documentFragment
            }
            2 -> {
                R.id.profileFragment
            }
            3 -> {
                R.id.chatFragment
            }
            else -> {
                R.id.documentFragment
            }
        }

        navGraph.setStartDestination(destination)
        navController.graph = navGraph

        activityHomeBinding.bottomNavigationView.setupWithNavController(navController)
    }

    override fun onBackPressed() {
        finish()
    }
}