@file:Suppress("unused")
package com.google.android.gms.tasks

fun interface OnCompleteListener<T> { fun onComplete(task: Task<T>) }
fun interface OnSuccessListener<T> { fun onSuccess(result: T) }
fun interface OnFailureListener { fun onFailure(e: Exception) }

class Task<T> private constructor(private val value: T?, val exception: Exception?) {
    val isSuccessful: Boolean get() = exception == null
    val isComplete: Boolean get() = true
    val isCanceled: Boolean get() = false
    @Suppress("UNCHECKED_CAST") val result: T get() { exception?.let { throw RuntimeException(it) }; return value as T }
    fun addOnCompleteListener(l: OnCompleteListener<T>): Task<T> { com.athir.desktop.DesktopRuntime.onMain { l.onComplete(this) }; return this }
    fun addOnSuccessListener(l: OnSuccessListener<T>): Task<T> { if (exception == null) com.athir.desktop.DesktopRuntime.onMain { l.onSuccess(result) }; return this }
    fun addOnFailureListener(l: OnFailureListener): Task<T> { exception?.let { e -> com.athir.desktop.DesktopRuntime.onMain { l.onFailure(e) } }; return this }
    companion object {
        fun <T> failed(e: Exception): Task<T> = Task(null, e)
        fun <T> success(v: T): Task<T> = Task(v, null)
    }
}
