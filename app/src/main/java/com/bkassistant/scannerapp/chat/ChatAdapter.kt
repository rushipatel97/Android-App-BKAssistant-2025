package com.bkassistant.scannerapp.chat

import android.content.Context
import android.text.format.DateUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.databinding.LayoutReceiverFileChatBinding
import com.bkassistant.scannerapp.databinding.LayoutReceiverMessageChatBinding
import com.bkassistant.scannerapp.databinding.LayoutSenderFileChatBinding
import com.bkassistant.scannerapp.databinding.LayoutSenderMessageChatBinding
import com.bkassistant.scannerapp.load
import com.bkassistant.scannerapp.utils.BASE_URL
import com.bkassistant.scannerapp.utils.BASE_URL_IMG
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.ATTORNEY_NAME
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.NAME
import com.bkassistant.scannerapp.utils.SharedData
import java.text.SimpleDateFormat
import java.util.*


class ChatAdapter(var context: Context, private var ChatList: MutableList<ChatListModel>, var isLanguageSpanish: Boolean) : RecyclerView.Adapter<BaseViewHolder>() {

    var listener: OnClickChatItem? = null

    interface OnClickChatItem {
        fun viewPhoto(position: String)
    }

    override fun getItemViewType(position: Int): Int {
        return if (ChatList[position].fromUserId == 610L) {
            when (ChatList[position].type) {
                2 -> {
                    ChatType.TYPE_RECEIVER_FILE.ordinal
                }
                else -> {
                    ChatType.TYPE_RECEIVER.ordinal
                }
            }
        } else {
            when (ChatList[position].type) {
                2 -> {
                    ChatType.TYPE_SENDER_FILE.ordinal
                }
                else -> {
                    ChatType.TYPE_SENDER.ordinal
                }
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        when (viewType) {
            ChatType.TYPE_SENDER.ordinal -> {
                return SenderViewHolder(
                    LayoutSenderMessageChatBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }
            ChatType.TYPE_RECEIVER.ordinal -> {
                return ReceiverViewHolder(
                    LayoutReceiverMessageChatBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ChatType.TYPE_RECEIVER_FILE.ordinal -> {
                return ReceiverFileViewHolder(
                    LayoutReceiverFileChatBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ChatType.TYPE_SENDER_FILE.ordinal -> {
                return SenderFileViewHolder(
                    LayoutSenderFileChatBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                return ReceiverViewHolder(
                    LayoutReceiverMessageChatBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return ChatList.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        when (getItemViewType(position)) {
            ChatType.TYPE_SENDER.ordinal -> {
                (holder as SenderViewHolder).bind(ChatList[position])

            }
            ChatType.TYPE_RECEIVER.ordinal -> {
                (holder as ReceiverViewHolder).bind1(ChatList[position])

            }
            ChatType.TYPE_SENDER_FILE.ordinal -> {
                (holder as SenderFileViewHolder).bind(ChatList[position])

            }
            ChatType.TYPE_RECEIVER_FILE.ordinal -> {
                (holder as ReceiverFileViewHolder).bind1(ChatList[position])

            }

        }
    }

    inner class SenderViewHolder(var binding: LayoutSenderMessageChatBinding) :
        BaseViewHolder(binding.root) {
        override fun clear() {
        }

        override fun onBind() {
        }

        fun bind(chatList: ChatListModel?) {
            if (chatList != null) {
                binding.tvTime.text = chatList.sentAt?.let {
                    getServerFormattedDateHangoutTime(
                        it
                    )
                }
                binding.tvSenderName.text = SharedData.getString(NAME)
                binding.tvMessage.text = getMessage(isLanguageSpanish, chatList)

            }


        }
    }


    inner class ReceiverViewHolder(private var binding: LayoutReceiverMessageChatBinding) :
        BaseViewHolder(binding.root) {
        override fun clear() {
        }

        override fun onBind() {
        }

        fun bind1(chatList: ChatListModel) {
            binding.tvReceiverMessage.text = getMessage(isLanguageSpanish, chatList)
            binding.tvSenderName.text = SharedData.getString(ATTORNEY_NAME)

            binding.tvTime.text = chatList.sentAt?.let {
                getServerFormattedDateHangoutTime(
                    it
                )
            }

        }

    }

    inner class SenderFileViewHolder(var binding: LayoutSenderFileChatBinding) :
        BaseViewHolder(binding.root) {
        override fun clear() {
        }

        override fun onBind() {
        }

        fun bind(chatList: ChatListModel?) {
            if (chatList != null) {
                binding.tvTime.text = chatList.sentAt?.let {
                    getServerFormattedDateHangoutTime(
                        it
                    )
                }
                binding.tvSenderName.text = SharedData.getString(NAME)

                //Log.e("ImageUrl", "Url : ${BASE_URL + chatList.message}")
                binding.ivImage.load(BASE_URL_IMG + chatList.message)

                binding.ivImage.setOnClickListener {
                    listener?.viewPhoto(BASE_URL_IMG + chatList.message)
                }
            }
        }
    }

    inner class ReceiverFileViewHolder(private var binding: LayoutReceiverFileChatBinding) :
        BaseViewHolder(binding.root) {
        override fun clear() {
        }

        override fun onBind() {
        }

        fun bind1(chatList: ChatListModel) {
            Log.e("ImageUrl", "Url : ${BASE_URL + chatList.message}")
            binding.ivImage.load(BASE_URL_IMG + chatList.message)
            binding.tvSenderName.text = SharedData.getString(ATTORNEY_NAME)
            binding.tvTime.text = chatList.sentAt?.let {
                getServerFormattedDateHangoutTime(
                    it
                )
            }

            binding.ivImage.setOnClickListener {
                listener?.viewPhoto(BASE_URL_IMG + chatList.message)
            }
        }
    }
}

fun getMessage(isLanguageSpanish: Boolean, chatList: ChatListModel): String{
    if (isLanguageSpanish){
        if (chatList.translated_message != null){
            return chatList.translated_message!!
        }
    }
    return chatList.message!!
}

fun getServerFormattedDateHangoutTime(time: String): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
    dateFormat.timeZone = TimeZone.getTimeZone("UTC")

    var currentTime = ""
    var date: Date? = null
    try {
        date = dateFormat.parse(time)
    } catch (e: java.lang.Exception) {
        Log.d("Exception", "getFormattedDate: unable to parse date.")
    }

    date?.time?.let {
        val isToday = DateUtils.isToday(it)
        if (isToday) {
            currentTime = SimpleDateFormat(" hh:mm aa").format(date)
        } else {
            currentTime = SimpleDateFormat("dd MMM hh:mm aa").format(date)

        }
    }
    return currentTime
}