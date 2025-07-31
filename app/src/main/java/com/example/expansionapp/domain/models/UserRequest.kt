package com.example.expansionapp.domain.models

data class UserRequest(
    val id: String = System.currentTimeMillis().toString(),
    val text: String,
    val type: RequestType = RequestType.TEXT,
    val attachments: List<Attachment> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

enum class RequestType {
    TEXT,
    VOICE,
    TEXT_WITH_IMAGE
}

data class Attachment(
    val type: AttachmentType,
    val uri: String,
    val mimeType: String? = null
)

enum class AttachmentType {
    IMAGE,
    AUDIO,
    FILE
}