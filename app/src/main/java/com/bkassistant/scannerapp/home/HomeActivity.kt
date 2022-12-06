package com.bkassistant.scannerapp.home

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.TextView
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
import com.bkassistant.scannerapp.providers.socketio.SocketIO
import com.bkassistant.scannerapp.toJsonObject
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.SOCKET_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.TUTORIAL
import com.bkassistant.scannerapp.utils.SharedData
import com.github.nkzawa.emitter.Emitter
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.tencent.paddleocrncnn.PaddleOCRNcnn
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.Unregistrar
import org.json.JSONObject
import org.koin.android.ext.android.inject
import java.io.File


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class HomeActivity : BaseActivity(), NavController.OnDestinationChangedListener {

    companion object {
        var currentDestination: Int = 0
        var isPause: Boolean = false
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

        val ret_init: Boolean = PaddleOCRNcnn().Init(assets)
        if (!ret_init) {
            Log.e("HomeActivity", "paddleocrncnn Init failed")
        }

        PaddleOCRNcnn().copyFiles(this);
        var PATH:String = getFilesDir()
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
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE ) {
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


    fun updatePopup(message: String?) {

        val dialog: Dialog?
        dialog = Dialog(this)
        dialog.setContentView(R.layout.update_dialog)
        dialog.show()
        dialog.setCancelable(false)
        val text_message = dialog.findViewById<TextView>(R.id.text_message)
        text_message.setText(message)

        val txt_later = dialog.findViewById<TextView>(R.id.txt_later)
        txt_later.setOnClickListener {
            dialog.cancel()
        }

        val txt_update = dialog.findViewById<TextView>(R.id.txt_update)
        txt_update.setOnClickListener {
            val appStoreIntent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.bkassistant.scannerapp")
                )
            startActivity(appStoreIntent)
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

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Log.e("OnNewIntent", "OnNewIntent")
        intent?.let { redirectByNotification(it) }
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