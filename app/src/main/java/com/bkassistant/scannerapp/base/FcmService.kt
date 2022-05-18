package com.bkassistant.scannerapp.base

import android.app.*
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.text.parseAsHtml
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.ScannerApplication
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.ACCESS_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.DEVICE_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.LOGGED_IN
import com.bkassistant.scannerapp.utils.SharedData
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage


class FcmService : FirebaseMessagingService() {


    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.e("device_token", token)
        SharedData.saveString(DEVICE_TOKEN, token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.e("RemoteMessage", remoteMessage.data.toString())
        if (SharedData.getBool(LOGGED_IN)) {
            createNotificationChannel(
                remoteMessage
            )
        }
    }

    private fun createNotificationChannel(
        remoteMessage: RemoteMessage?,
    ) {
        val notificationManager = NotificationManagerCompat.from(this)
        val notifyIntent = Intent(
            this,
            HomeActivity::class.java
        )
        notifyIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

        val data: Map<String, String>? = remoteMessage?.data
        val body = data?.get("body") ?: ""
        val title = data?.get("title") ?: ""

        notifyIntent.putExtra(getString(R.string.title), title)


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            //normal channel
            val name = getString(R.string.new_channel_name)
            val description = getString(R.string.new_channel_description)
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channelBasic = NotificationChannel(getString(R.string.channel_id), name, importance)
            channelBasic.description = description
            notificationManager.createNotificationChannel(channelBasic)

        }


        val notificationId = System.currentTimeMillis().toInt()

        val pIntent: PendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.getActivity(
                this, notificationId, notifyIntent,
                PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getActivity(
                this, notificationId, notifyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
            )
        }
        val channel_id = getString(R.string.channel_id)

        val mBuilder = NotificationCompat.Builder(this, channel_id)
            .setSmallIcon(R.drawable.splash_logo)
            .setContentText(body.parseAsHtml())
            .setContentTitle(title)
            .setContentIntent(pIntent)
            .setColor(ContextCompat.getColor(this, R.color.main_color))
            .setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_ALL)

        if(HomeActivity.isPause){
            notificationManager.notify(notificationId, mBuilder.build())
        }else{
            if (HomeActivity.currentDestination != R.id.chatFragment) {
                notificationManager.notify(notificationId, mBuilder.build())
            }
        }



    }

}

