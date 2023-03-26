package com.bkassistant.scannerapp.chat

import com.bkassistant.scannerapp.JSONConvertable
import com.google.gson.annotations.SerializedName

data class ChatListModel(
    @SerializedName("created_at")
    var createdAt: String? = null,
    @SerializedName("deleted_by")
    var deletedBy: String? = null,
    @SerializedName("from_user_id")
    var fromUserId: Long? = 0,
    @SerializedName("id")
    var id: Int? = 0,
    @SerializedName("message")
    var message: String? = "",
    @SerializedName("read_at")
    var readAt: String? = null,
    @SerializedName("received_at")
    var receivedAt: String? = null,
    @SerializedName("sent_at")
    var sentAt: String? = "",
    @SerializedName("status")
    var status: Int? = 0,
    @SerializedName("to_user_id")
    var toUserId: String? = null,
    @SerializedName("type")
    var type: Int = 0,
    @SerializedName("updated_at")
    var updatedAt: String? = null,
    @SerializedName("translated_message")
    var translated_message: String? = null,
    @SerializedName("original_language")
    var original_language: Int = 0

) : JSONConvertable

enum class ChatType {
    TYPE_SENDER,
    TYPE_RECEIVER,
    TYPE_SENDER_FILE,
    TYPE_RECEIVER_FILE
}

