package com.bkassistant.scannerapp.chat

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Context.NOTIFICATION_SERVICE
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.base.EndlessRecyclerViewScrollListener
import com.bkassistant.scannerapp.base.Scope
import com.bkassistant.scannerapp.checkIfHasNetwork
import com.bkassistant.scannerapp.databinding.FragmentChatBinding
import com.bkassistant.scannerapp.disable
import com.bkassistant.scannerapp.model.uploadDocuments.UploadFileResponse
import com.bkassistant.scannerapp.providers.socketio.SocketIO
import com.bkassistant.scannerapp.toJsonObject
import com.bkassistant.scannerapp.toObject
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConversionUtil
import com.bkassistant.scannerapp.utils.ConversionUtil.convertImageToPdf
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPLOAD_FILE
import com.github.dhaval2404.imagepicker.ImagePicker
import com.github.dhaval2404.imagepicker.util.FileUriUtils
import com.livinglifetechway.quickpermissions_kotlin.runWithPermissions
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.quality
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import org.koin.android.ext.android.inject
import java.io.File


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ChatFragment : BaseFragment(), ConversionUtil.PdfReady {

    lateinit var fragmentChatBinding: FragmentChatBinding
    lateinit var adapter: ChatAdapter
    var chatList = ArrayList<ChatListModel>()
    private val socketIO: SocketIO by inject()
    var mAgendaScrollListener: EndlessRecyclerViewScrollListener? = null
    var layoutManager: LinearLayoutManager? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        fragmentChatBinding = FragmentChatBinding.inflate(inflater, container, false)
        setupAdapter()
        listenOnCallEvents()
        getAllMessages()
        chatWith()
        setUpScrollListener()
        onClickListeners()
        return fragmentChatBinding.root
    }

    private fun onClickListeners() {
        fragmentChatBinding.clSend.setOnClickListener {
            fragmentChatBinding.clSend.disable()
            if (checkIfHasNetwork()) {
                if (fragmentChatBinding.etSend.text.toString().trim().isNotEmpty()) {
                    sendMessage(fragmentChatBinding.etSend.text.toString().trim(), 1)
                }
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        }

        val isLanguageSpanish = SharedData.getBool(ConstantUtils.ISSPANISH)

        if (isLanguageSpanish) {
            fragmentChatBinding.tvChangeLanguage.text = "English"
        } else {
            fragmentChatBinding.tvChangeLanguage.text = "Español"
        }

        fragmentChatBinding.tvChangeLanguage.setOnClickListener {

            val isLanguageSpanishBool = SharedData.getBool(ConstantUtils.ISSPANISH)

            if (isLanguageSpanishBool) {
                SharedData.saveBool(ConstantUtils.ISSPANISH, false)
                fragmentChatBinding.tvChangeLanguage.text = "Español"
            } else {
                SharedData.saveBool(ConstantUtils.ISSPANISH, true)
                fragmentChatBinding.tvChangeLanguage.text = "English"
            }

            if (adapter != null) {
                adapter.isLanguageSpanish = !isLanguageSpanishBool
            }

            chatList.clear()
            getAllMessages()
        }

        fragmentChatBinding.clAttach.setOnClickListener {
            fragmentChatBinding.clAttach.disable()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runWithPermissions(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) {
                    ImagePicker.Companion.with(this).crop()
                        .compress(1024).maxResultSize(1080, 1080).start()
                }
            } else {
                runWithPermissions(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) {
                    ImagePicker.Companion.with(this).crop()
                        .compress(1024).maxResultSize(1080, 1080).start()
                }
            }
        }
    }

    private fun setupAdapter() {
        val isLanguageSpanish = SharedData.getBool(ConstantUtils.ISSPANISH)

        layoutManager = LinearLayoutManager(requireContext())
        layoutManager?.stackFromEnd = true
        layoutManager?.reverseLayout = true
        fragmentChatBinding.rvChat.layoutManager = layoutManager
        adapter = ChatAdapter(requireContext(), chatList, isLanguageSpanish)
        fragmentChatBinding.rvChat.adapter = adapter

        adapter.listener = object : ChatAdapter.OnClickChatItem {
            override fun viewPhoto(position: String) {
                findNavController().navigate(
                    R.id.viewPhotoDialog, bundleOf(
                        getString(R.string.image_url) to position
                    )
                )
            }

        }
    }

    fun sendMessage(message: String, type: Int) {
        Scope.Main {
            val obj = toJsonObject(
                "user_id" to 610,
                "message" to message,
                "type" to type
            )
            socketIO.emitMessage(
                "sendMessage",
                obj
            ) { _, value ->
                Log.e("sendMessage", "$value")
            }
        }
    }


    private fun chatWith() {
        Scope.Main {
            val obj = toJsonObject(
                "user_id" to 610,
            )
            socketIO.emitMessage(
                "chatWith",
                obj
            ) { _, value ->
                Log.e("chatWith", "$value")
            }
        }
    }


    fun getAllMessages() {
        if (checkIfHasNetwork()) {
            Scope.Main {
                var obj = toJsonObject(
                    "limit" to 10,
                    "offset" to chatList.size,
                    "user_id" to 610,
                )
                socketIO.emitMessage(
                    "getAllMessages",
                    obj
                ) { _, value ->
                    Log.e("getAllMessages", "$value")
                }
            }
            if (chatList.size == 0) {
                showLoading()

            }
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }


    }

    private fun listenOnCallEvents() {

        socketIO.listenOff("receiveAllMessages")
        socketIO.listenOff("receiveMessage")

        socketIO.listenOn(
            "receiveAllMessages"
        ) { args ->
            Scope.Main {
                try {
                    val obj = JSONArray(args[0].toString())
                    Log.e("Chat->AllMessages", obj.toString())
                    if (obj.length() != 0) {
                        for (i in 0 until obj.length()) {
                            val obj = obj.getJSONObject(i)
                            val chatData = obj.toString().toObject<ChatListModel>()
                            chatList.add(chatData)

                        }
                        adapter.notifyDataSetChanged()
                        if (chatList.size == 10) {
                            scrollToLastPosition()

                        }

                        if (chatList.isEmpty()) {
                            fragmentChatBinding.rvChat.isVisible = false
                            fragmentChatBinding.tvNoData.isVisible = true
                        } else {
                            fragmentChatBinding.rvChat.isVisible = true
                            fragmentChatBinding.tvNoData.isVisible = false
                        }

                    }
                    // Clear all notification
                    val nMgr =
                        activity?.getSystemService(NOTIFICATION_SERVICE) as NotificationManager?
                    nMgr?.cancelAll()
                    hideLoading()


                } catch (e: java.lang.Exception) {
                    e.printStackTrace()
                    hideLoading()
                }
            }

        }
        socketIO.listenOn(
            "receiveMessage"
        ) { args ->
            println("Chat->receiveMessage")
            Scope.Main {
                Scope.Main {
                    try {
                        val obj = JSONObject(args[0].toString())
                        val chatData = obj.toString().toObject<ChatListModel>()
                        Log.e("Chat->receiveMessages", chatData.type.toString())

                        chatList.add(0, chatData)
                        if (chatData.type == 1) {
                            fragmentChatBinding.etSend.text.clear()

                        }
                        adapter.notifyDataSetChanged()
                        scrollToLastPosition()

                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }
                }

            }
        }

    }

    private fun scrollToLastPosition() {
        fragmentChatBinding.rvChat.postDelayed({
            fragmentChatBinding.rvChat.scrollToPosition(0);
        }, 100);
    }


    private fun setUpScrollListener() {
        mAgendaScrollListener =
            object :
                EndlessRecyclerViewScrollListener(layoutManager as LinearLayoutManager) {
                override fun onLoadMore(
                    page: Int,
                    totalItemsCount: Int,
                    view: RecyclerView?,
                ) {
                }

                override fun onScrollFirstVisibleItem(position: Int, visiblePosition: Int) {
                    Log.e("OnScrollPositionn", "Onloadmore${visiblePosition}")
                    Log.e("SIZEE", "Onloadmore${chatList.size}")
                    if (visiblePosition == chatList.size - 1) {
                        Log.e("LoadMessagesss", "LoadMessagess")
                        getAllMessages()

                    }

                }

            }
        fragmentChatBinding.rvChat.addOnScrollListener(mAgendaScrollListener!!)

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            val fileUri = data?.data!!
            val filePath = FileUriUtils.getRealPath(requireContext(), fileUri)
            lifecycleScope.launch {

                var compressedImageFile: File? = null

                val process = async {
                    compressedImageFile =
                        Compressor.compress(requireContext(), File(filePath)) {
                            default(format = Bitmap.CompressFormat.JPEG)
                            quality(70)
                        }
                }
                process.await()
                compressedImageFile?.path?.let { getFileUrl(it) }
            }
        }
    }

    private fun getFileUrl(path: String) {

        if (checkIfHasNetwork()) {
            (requireActivity() as BaseActivity).showLoading()

            convertImageToPdf(context, Uri.parse(path), 1);
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Scope.Main {
            var obj = toJsonObject(
                "user_id" to null,
            )
            socketIO.emitMessage(
                "chatWith",
                obj
            ) { _, value ->
                Log.e("chatWith", "$value")
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Scope.Main {
            var obj = toJsonObject(
                "user_id" to null,
            )
            socketIO.emitMessage(
                "chatWith",
                obj
            ) { _, value ->
                Log.e("chatWith", "$value")
            }
        }
    }

    override fun onReady(path: String?, which: Int,docName:String) {
        AndroidNetworking.upload(UPLOAD_FILE)
            .addMultipartFile("attachment", File(path))
            .addMultipartParameter("to_user_id", "613")
            .setTag("UploadFile")
            .setPriority(Priority.HIGH)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .build()
            .getAsObject(
                UploadFileResponse::class.java,
                object : ParsedRequestListener<UploadFileResponse?> {
                    override fun onResponse(response: UploadFileResponse?) {
                        println("UploadFileResponsee${response.toString()}")
                        (requireActivity() as BaseActivity).hideLoading()
                        sendMessage(response?.data.toString(), 2)
                    }

                    override fun onError(anError: ANError) {
                        (requireActivity() as BaseActivity).hideLoading()
                        println("UploadFileError${anError.message.toString()}")
                    }
                })
    }
}