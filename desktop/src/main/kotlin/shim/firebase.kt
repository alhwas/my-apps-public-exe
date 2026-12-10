@file:Suppress("unused", "UNUSED_PARAMETER")
package com.google.firebase.messaging

import com.google.android.gms.tasks.Task

/** لا يوجد Firebase في ويندوز؛ الإشعارات تأتي من متابعة الخادم (المرحلة الثانية). */
class FirebaseMessaging private constructor() {
    val token: Task<String> get() = Task.failed(IllegalStateException("FCM غير متاح في ويندوز"))
    fun deleteToken(): Task<Void?> = Task.failed(IllegalStateException("FCM غير متاح في ويندوز"))
    fun subscribeToTopic(topic: String): Task<Void?> = Task.failed(IllegalStateException("FCM غير متاح في ويندوز"))
    fun unsubscribeFromTopic(topic: String): Task<Void?> = Task.failed(IllegalStateException("FCM غير متاح في ويندوز"))
    var isAutoInitEnabled: Boolean = false
    companion object { private val inst = FirebaseMessaging(); @JvmStatic fun getInstance(): FirebaseMessaging = inst }
}

open class FirebaseMessagingService : android.app.Service() {
    open fun onNewToken(token: String) {}
    open fun onMessageReceived(message: RemoteMessage) {}
    open fun onDeletedMessages() {}
}

class RemoteMessage(val data: Map<String, String>, val notification: Notification? = null, val sentTime: Long = System.currentTimeMillis(), val messageId: String? = null, val from: String? = null) {
    class Notification(val title: String?, val body: String?)
}
