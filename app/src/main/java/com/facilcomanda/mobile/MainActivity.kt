package com.facilcomanda.mobile

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.commit
import com.facilcomanda.mobile.ui.LoginFragment
import com.facilcomanda.mobile.ui.TablesFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var drawer: DrawerLayout
    private lateinit var userInfo: TextView
    private lateinit var menuButton: View
    private var logoutAction: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        drawer = findViewById(R.id.drawer)
        userInfo = findViewById(R.id.userInfo)
        menuButton = findViewById(R.id.menuButton)

        menuButton.setOnClickListener { drawer.openDrawer(GravityCompat.START) }
        findViewById<View>(R.id.navComandas).setOnClickListener {
            showTables()
            drawer.closeDrawer(GravityCompat.START)
        }
        findViewById<View>(R.id.logoutButton).setOnClickListener {
            logoutAction?.invoke() ?: showLogin()
            drawer.closeDrawer(GravityCompat.START)
        }
        if (savedInstanceState == null) showLogin()
    }

    fun showLogin() {
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        menuButton.visibility = View.GONE
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, LoginFragment())
        }
    }

    fun showTables(displayName: String = "") {
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
        menuButton.visibility = View.VISIBLE
        if (displayName.isNotBlank()) userInfo.text = "$displayName\nMESERO"
        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, TablesFragment())
        }
    }

    fun setLogoutAction(action: () -> Unit) {
        logoutAction = action
    }

    fun setUserInfo(displayName: String) {
        userInfo.text = "${displayName.ifBlank { "MESERO" }}\nMESERO"
    }
}
