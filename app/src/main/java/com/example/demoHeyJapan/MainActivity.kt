package com.example.demoHeyJapan

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.navigation.fragment.NavHostFragment
import com.example.demoHeyJapan.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var bottomNavigationView: BottomNavigationView

    // Track currently selected tab
    private var currentTabTag: String = TAB_LESSONS


    // Tags for each NavHostFragment
    private companion object {
        const val TAB_LESSONS = "tab_lessons"
        const val TAB_SEARCH = "tab_search"
        const val TAB_NOTIFICATIONS = "tab_notifications"
        const val TAB_PROFILE = "tab_profile"
        const val KEY_CURRENT_TAB = "current_tab"

        // Destinations where bottom nav should be visible (main tab destinations)
        val BOTTOM_NAV_VISIBLE_DESTINATIONS = setOf(
            R.id.lessonsFragment,
            R.id.searchFragment,
            R.id.notificationsFragment,
            R.id.profileFragment
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState != null) {
            currentTabTag = savedInstanceState.getString(KEY_CURRENT_TAB, TAB_LESSONS)
        }

        setupBottomNavigationBar()
        setupNavigationListener()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_CURRENT_TAB, currentTabTag)
    }

    private fun setupBottomNavigationBar() {
        bottomNavigationView = binding.bottomNavigation

        // Initialize or restore the NavHostFragment for the current tab
        if (supportFragmentManager.findFragmentByTag(currentTabTag) == null) {
            // First time - create the initial NavHostFragment
            switchTab(currentTabTag, R.navigation.nav_graph_lessons, isFirstTime = true)
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            val (tag, graphId) = when (item.itemId) {
                R.id.nav_graph_lessons -> TAB_LESSONS to R.navigation.nav_graph_lessons
                R.id.nav_graph_search -> TAB_SEARCH to R.navigation.nav_graph_search
                R.id.nav_graph_notifications -> TAB_NOTIFICATIONS to R.navigation.nav_graph_notifications
                R.id.nav_graph_profile -> TAB_PROFILE to R.navigation.nav_graph_profile
                else -> return@setOnItemSelectedListener false
            }

            if (currentTabTag != tag) {
                switchTab(tag, graphId)
            }
            true
        }

        // Set the correct selected item based on current tab
        bottomNavigationView.selectedItemId = when (currentTabTag) {
            TAB_LESSONS -> R.id.nav_graph_lessons
            TAB_SEARCH -> R.id.nav_graph_search
            TAB_NOTIFICATIONS -> R.id.nav_graph_notifications
            TAB_PROFILE -> R.id.nav_graph_profile
            else -> R.id.nav_graph_lessons
        }
    }

    private fun switchTab(tag: String, graphId: Int, isFirstTime: Boolean = false) {
        val fragmentManager = supportFragmentManager
        val currentFragment = fragmentManager.findFragmentByTag(currentTabTag)
        val targetFragment = fragmentManager.findFragmentByTag(tag)

        val transaction = fragmentManager.beginTransaction()

        // Hide current fragment if it exists
        if (currentFragment != null && currentFragment.isAdded) {
            transaction.hide(currentFragment)
        }

        if (targetFragment == null) {
            // Create new NavHostFragment for this tab
            val newNavHostFragment = NavHostFragment.create(graphId)
            transaction.add(R.id.nav_host_container, newNavHostFragment, tag)
        } else {
            // Show existing fragment
            transaction.show(targetFragment)
        }

        if (!isFirstTime) {
            transaction.commit()
        } else {
            transaction.commitNow()
        }

        currentTabTag = tag
    }

    private fun setupNavigationListener() {
        // Listen to destination changes across all NavHostFragments
        supportFragmentManager.addFragmentOnAttachListener { _, fragment ->
            if (fragment is NavHostFragment) {
                fragment.navController.addOnDestinationChangedListener { _, destination, _ ->
                    // Show bottom nav only on main tab destinations
                    val shouldShowBottomNav = destination.id in BOTTOM_NAV_VISIBLE_DESTINATIONS
                    binding.bottomNavCard.visibility = if (shouldShowBottomNav) View.VISIBLE else View.GONE
                }
            }
        }

        // Setup listener for any existing NavHostFragments
        supportFragmentManager.fragments.forEach { fragment ->
            if (fragment is NavHostFragment) {
                fragment.navController.addOnDestinationChangedListener { _, destination, _ ->
                    val shouldShowBottomNav = destination.id in BOTTOM_NAV_VISIBLE_DESTINATIONS
                    binding.bottomNavCard.visibility = if (shouldShowBottomNav) View.VISIBLE else View.GONE
                }
            }
        }
    }


    fun switchToSearchTab() {
        bottomNavigationView.selectedItemId = R.id.nav_graph_search
    }
}

