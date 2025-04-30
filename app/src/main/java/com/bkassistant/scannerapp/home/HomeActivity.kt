package com.bkassistant.scannerapp.home


import android.app.Dialog
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.Window
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.base.Scope
import com.bkassistant.scannerapp.databinding.ActivityHomeBinding
import com.bkassistant.scannerapp.databinding.GuideDialogBinding
import com.bkassistant.scannerapp.login.LoginActivity
import com.bkassistant.scannerapp.providers.socketio.SocketIO
import com.bkassistant.scannerapp.toJsonObject
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.SOCKET_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.TUTORIAL
import com.bkassistant.scannerapp.utils.SharedData
import com.github.nkzawa.emitter.Emitter
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.tencent.paddleocrncnn.PaddleOCRNcnn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.Unregistrar
import org.json.JSONObject
import org.koin.android.ext.android.inject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class HomeActivity : BaseActivity(), NavController.OnDestinationChangedListener {

    companion object {
        var currentDestination: Int = 0
        var isPause: Boolean = false
        var filePathFromShare: String = ""
    }

    lateinit var activityHomeBinding: ActivityHomeBinding
    private lateinit var navController: NavController
    private lateinit var navGraph: NavGraph
    private lateinit var unregistrar: Unregistrar
    var unreadMsgListener: Job? = null
    private val socketIO: SocketIO by inject()

    private var db: FirebaseFirestore? = null

    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityHomeBinding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(activityHomeBinding.root)
        sharedPreferences = getSharedPreferences("ScanApp", Context.MODE_PRIVATE)
        unregistrar = KeyboardVisibilityEvent.registerEventListener(this) { isOpen ->
            activityHomeBinding.bottomNavigationView.isVisible = !isOpen
        }

        setFragmentController()
        setupSocketListeners()
        unreadMsgListener()

        /*val ret_init: Boolean = PaddleOCRNcnn().Init(assets)
        if (!ret_init) {
            Log.d("HomeActivity", "paddleocrncnn Init failed")
        }*/

        PaddleOCRNcnn().copyFiles(this);
        var PATH: String = getFilesDir()
            .getAbsolutePath() + File.separator.toString() + "OCR" + File.separator
        //}
        //}
//        Log.e("LCDOCR", "JNI : Data Path is $PATH")
//        val loaded: Boolean = PaddleOCRNcnn().load(
//            PATH + "mortagedetection.cfg", PATH + "mortagedetection.weights",
//            PATH + "carddetection.cfg", PATH + "carddetection.weights",
//            PATH + "taxdetection.cfg", PATH + "taxdetection.weights")
//        if (!loaded) {
//            Log.e("HomeActivity", "Darknet Init failed")
//        }

        val appUpdateManager = AppUpdateManagerFactory.create(this)

// Returns an intent object that you use to check for an update.
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

// Checks that the platform will allow the specified type of update.
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                // Request the update.
//                val message = queryDocumentSnapshots.documents[0].get("Message")
                //updatePopup("Please update Android app") <-- pedro change
            }
        }


//        if (getPopup(sharedPreferences)) {
//            db = FirebaseFirestore.getInstance()
//            db!!.collection("VersionCheck").get().addOnSuccessListener { queryDocumentSnapshots ->
//                val list = queryDocumentSnapshots.documents[0].get("Version")
//
//                Log.e("cxx", list.toString())
//
//                val pInfo = this.packageManager.getPackageInfo(
//                    this.packageName, 0
//                )
//                val versionCode = pInfo.versionCode
//
//                if (list.toString().toInt() < versionCode.toInt()) {
//                    val message = queryDocumentSnapshots.documents[0].get("Message")
//                    updatePopup(message as String?)
//                }
//                Log.e("cxxx", versionCode.toString())
//            }.addOnFailureListener {
//
//            }
//            setPopup(sharedPreferences,false)
//        }
        if (intent?.action == Intent.ACTION_SEND) {
            handleSendIntent(intent)
        }

        if (intent?.action == Intent.ACTION_VIEW) {
            handleViewIntent(intent)
        }
    }

    private fun handleSendIntent(intent: Intent) {
        val fileUri: Uri? = intent.getParcelableExtra(Intent.EXTRA_STREAM)
        if (fileUri != null) {
            val filePath = getFilePathFromUri2(this, fileUri)
            if (filePath != null && filePath?.isNotEmpty()!!) {
                filePathFromShare = filePath
            }
            Log.e("showFilePath", "send: " + filePath)
        }

        val isLoggedIn = SharedData.getBool(ConstantUtils.LOGGED_IN)
        if (!isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }

    }

    private fun handleViewIntent(intent: Intent) {
        val fileUri: Uri? = intent.data
        if (fileUri != null) {
            val filePath = getFilePathFromUri2(this, fileUri)
            if (filePath != null && filePath?.isNotEmpty()!!) {
                filePathFromShare = filePath
            }

            Log.e("showFilePath", "view: " + filePath)
        }

        val isLoggedIn = SharedData.getBool(ConstantUtils.LOGGED_IN)
        if (!isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }

    }

    private fun getFilePathFromUri(uri: Uri): String? {
        var filePath: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex("_data")
                    if (columnIndex != -1) {
                        filePath = it.getString(columnIndex)
                    }
                }
            }
        } else if (uri.scheme == "file") {
            filePath = uri.path
        }
        return filePath
    }

    private fun getFilePathFromUri2(context: Context, uri: Uri): String? {
        val contentResolver: ContentResolver = context.contentResolver
        val cursor: Cursor? = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val displayName = it.getString(it.getColumnIndex(OpenableColumns.DISPLAY_NAME))
                val tempFile = File(context.cacheDir, displayName)
                try {
                    val inputStream: InputStream? = contentResolver.openInputStream(uri)
                    val outputStream = FileOutputStream(tempFile)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()
                    return tempFile.absolutePath
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        return null
    }


//    fun getPopup(): Boolean {
//        return sharedPreferences.getBoolean("poupup", true)
//    }
//
//    fun setPopup(position: Boolean) {
//        sharedPreferences.edit()?.putBoolean("poupup", position)?.apply()
//    }

//    private fun getCurrentVersionCode() {
//
//            val pInfo = this.packageManager.getPackageInfo(
//                this.packageName, 0
//            )
//            versionCode = pInfo.versionCode.toString()
//
//
//    }

    override fun onResume() {
        super.onResume()
        isPause = false
        setupSocket()
    }

    override fun onPause() {
        super.onPause()
        isPause = true
    }

    private fun setupSocket() {
        if (!socketIO.isConnected()) {
            socketIO.connect()
            setupSocketListeners()

        }
    }


    private fun setupSocketListeners() {
        try {
            socketIO.listenOn(
                com.github.nkzawa.socketio.client.Socket.EVENT_CONNECT, Emitter.Listener
                { args ->
                    Log.e("Chat->EVENTCONNECTED", socketIO.isConnected().toString())

                    if (socketIO.isConnected()) {
                        var obj = toJsonObject(
                            "socket_token" to SharedData.getString(SOCKET_TOKEN),
                        )
                        Log.e("Chat->SocketLogin", obj.toString())

                        socketIO.emitMessage(
                            "socketLogin",
                            obj
                        ) { _, value ->
                            Log.e("socketLogin", "$value")
                        }


                    }
                })

            socketIO.listenOn(
                com.github.nkzawa.socketio.client.Socket.EVENT_DISCONNECT
            ) { args ->
                try {
                    Log.e("Chat->EVENT_DISCONNECT", args[0].toString())
                } catch (e: Exception) {
                    e.printStackTrace()
                }

            }

            socketIO.listenOn(
                "socketLoginResult"
            ) { args ->
                try {
                    val obj = JSONObject(args[0].toString())
                    Log.e("Chat->socketLoginResult", obj.toString())
                    redirectByNotification(intent)

                } catch (e: Exception) {
                    e.printStackTrace()
                }

            }


            socketIO.listenOn(
                "receiveUnreadCount"
            ) { args ->
                Scope.Main {
                    Scope.Main {
                        try {
                            val obj = JSONObject(args[0].toString())
                            val count = obj.getString("count")
                            activityHomeBinding.ivDot.isVisible = count.toInt() > 0

                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                        }
                    }

                }
            }


        } catch (e: Exception) {
            e.printStackTrace()
//            socketIO.connect()
        }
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
        navController.addOnDestinationChangedListener(this)

        activityHomeBinding.bottomNavigationView.setupWithNavController(navController)
        activityHomeBinding.bottomNavigationView.setOnNavigationItemSelectedListener { item ->

            when (item.itemId) {
                R.id.tutorialFragment -> {
                    navController.navigate(R.id.tutorialFragment)
                    true
                }

                R.id.documentFragment -> {
                    navController.navigate(R.id.documentFragment)
                    GlobalScope.launch {
                        delay(2000) // delay for 2 seconds
                        withContext(Dispatchers.Main) {
                            // Code to run after delay
                            guideDialog()
                        }
                    }
                    true
                }

                R.id.profileFragment -> {
                    navController.navigate(R.id.profileFragment)
                    true
                }

                R.id.chatFragment -> {
                    navController.navigate(R.id.chatFragment)
                    true
                }

                else -> false
            }
        }

        navController.addOnDestinationChangedListener { controller: NavController?, destination: NavDestination?, arguments: Bundle? ->
            updateBottomNavigation(destination!!)
        }
    }
    private fun guideDialog() {
        // Inflate the custom dialog layout using ViewBinding
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        // Use ViewBinding to inflate layout
        val binding = GuideDialogBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCancelable(false) // Prevent dismissing by clicking outside
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        // Close dialog when clicking the close button
        binding.btnClose.setOnClickListener {
            dialog.dismiss()
        }

        // Handle the button click inside the dialog
        binding.btnOK.setOnClickListener {
            dialog.dismiss() // Close the dialog
        }
        dialog.show()
    }
    private fun updateBottomNavigation(destination: NavDestination) {
        when (destination.id) {
            R.id.tutorialFragment -> {
                activityHomeBinding.bottomNavigationView.getMenu().findItem(R.id.tutorialFragment)
                    .setIcon(R.drawable.monitor_fill)
                updateUnselectedIcons(
                    activityHomeBinding.bottomNavigationView.getMenu()
                        .findItem(R.id.tutorialFragment)
                )
            }

            R.id.documentFragment -> {
                activityHomeBinding.bottomNavigationView.getMenu().findItem(R.id.documentFragment)
                    .setIcon(R.drawable.file_fill)
                updateUnselectedIcons(
                    activityHomeBinding.bottomNavigationView.getMenu()
                        .findItem(R.id.documentFragment)
                )
            }

            R.id.profileFragment -> {
                activityHomeBinding.bottomNavigationView.getMenu().findItem(R.id.profileFragment)
                    .setIcon(R.drawable.seal_question_fill)
                updateUnselectedIcons(
                    activityHomeBinding.bottomNavigationView.getMenu()
                        .findItem(R.id.profileFragment)
                )
            }

            R.id.chatFragment -> {
                activityHomeBinding.bottomNavigationView.getMenu().findItem(R.id.chatFragment)
                    .setIcon(R.drawable.info_fill)
                updateUnselectedIcons(
                    activityHomeBinding.bottomNavigationView.getMenu().findItem(R.id.chatFragment)
                )
            }
        }
    }

    private fun updateUnselectedIcons(selectedItem: MenuItem) {
        // Update other tab icons to unselected state
        for (i in 0 until activityHomeBinding.bottomNavigationView.getMenu().size()) {
            val menuItem: MenuItem = activityHomeBinding.bottomNavigationView.getMenu().getItem(i)
            if (menuItem.itemId != selectedItem.itemId) {
                menuItem.setIcon(getUnselectedIconId(menuItem.itemId))
            }
        }
    }

    private fun getUnselectedIconId(itemId: Int): Int {
        return when (itemId) {
            R.id.tutorialFragment -> R.drawable.monitor_img
            R.id.documentFragment -> R.drawable.file_img
            R.id.profileFragment -> R.drawable.seal_question
            R.id.chatFragment -> R.drawable.info
            else -> 0
        }
    }

    override fun onBackPressed() {
        finish()
    }

    override fun onDestinationChanged(
        controller: NavController,
        destination: NavDestination,
        arguments: Bundle?
    ) {
        currentDestination = destination.id
    }

    /* override fun onNewIntent(intent: Intent?) {
         super.onNewIntent(intent)
         Log.e("OnNewIntent", "OnNewIntent")
         intent?.let { redirectByNotification(it) }
     }*/

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.e("OnNewIntent", "OnNewIntent")
        intent.let { redirectByNotification(it) }
    }



    private fun redirectByNotification(intent: Intent) {
        if (intent.hasExtra(getString(R.string.title))) {
            navController.navigate(
                R.id.chatFragment
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unreadMsgListener?.cancel()
        unreadMsgListener = null
    }

    fun unreadMsgListener() {
        unreadMsgListener = Scope.Main {
            while (true) {
                var obj = toJsonObject(
                    "user_id" to 610
                )
                socketIO.emitMessage(
                    "getUnreadCount",
                    obj
                ) { _, value ->
                }

                delay(1000)
            }
        }
    }
}