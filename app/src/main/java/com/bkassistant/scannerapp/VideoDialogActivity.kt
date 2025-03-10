package com.bkassistant.scannerapp

import android.app.Activity
import android.content.SharedPreferences
import android.os.Bundle
import android.net.Uri
import android.view.View
import com.bkassistant.scannerapp.databinding.ActivityVideoBinding
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData

class VideoDialogActivity : Activity() {

    private lateinit var binding: ActivityVideoBinding  // Declare ViewBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize ViewBinding
        binding = ActivityVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the video URI from the intent
        val videoUri = intent.getStringExtra("videoUri")?.let { Uri.parse(it) }
        SharedData.saveInt(ConstantUtils.VIDEO_LOAD, 1)

        if (videoUri != null) {
            // Set the video URI to the VideoView using ViewBinding
            binding.videoView.setVideoURI(videoUri)

            // Start playing the video
            binding.videoView.start()

            // Set an OnCompletionListener to dismiss the activity when the video finishes
            binding.videoView.setOnCompletionListener {
                // You can either finish the activity or do other actions here
                println("Video Finished!  $videoUri")
                finish()  // Dismiss the activity when video finishes
            }
        } else {
            println("Video URI is missing  $videoUri")
            finish()
        }
    }
}
