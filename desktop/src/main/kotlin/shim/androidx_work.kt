@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.work

import android.content.Context
import com.athir.desktop.DesktopRuntime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class Data internal constructor(private val values: Map<String, Any?>) {
    val keyValueMap: Map<String, Any?> get() = values
    fun getString(key: String): String? = values[key]?.toString()
    fun getInt(key: String, defaultValue: Int): Int = (values[key] as? Number)?.toInt() ?: defaultValue
    fun getLong(key: String, defaultValue: Long): Long = (values[key] as? Number)?.toLong() ?: defaultValue
    fun getBoolean(key: String, defaultValue: Boolean): Boolean = values[key] as? Boolean ?: defaultValue
    fun getDouble(key: String, defaultValue: Double): Double = (values[key] as? Number)?.toDouble() ?: defaultValue
    fun getFloat(key: String, defaultValue: Float): Float = (values[key] as? Number)?.toFloat() ?: defaultValue
    @Suppress("UNCHECKED_CAST") fun getStringArray(key: String): Array<String>? = values[key] as? Array<String>
    fun hasKeyWithValueOfType(key: String, klass: Class<*>): Boolean = klass.isInstance(values[key])
    class Builder {
        private val m = LinkedHashMap<String, Any?>()
        fun putString(k: String, v: String?): Builder { m[k] = v; return this }
        fun putInt(k: String, v: Int): Builder { m[k] = v; return this }
        fun putLong(k: String, v: Long): Builder { m[k] = v; return this }
        fun putBoolean(k: String, v: Boolean): Builder { m[k] = v; return this }
        fun putDouble(k: String, v: Double): Builder { m[k] = v; return this }
        fun putAll(d: Data): Builder { m.putAll(d.values); return this }
        fun putAll(map: Map<String, Any?>): Builder { m.putAll(map); return this }
        fun build(): Data = Data(LinkedHashMap(m))
    }
    companion object { @JvmField val EMPTY = Data(emptyMap()) }
}

fun workDataOf(vararg pairs: Pair<String, Any?>): Data = Data(linkedMapOf(*pairs))

class WorkerParameters internal constructor(val id: UUID, val inputData: Data, val tags: Set<String>, val runAttemptCount: Int)

abstract class ListenableWorker(appContext: Context, workerParams: WorkerParameters) {
    val applicationContext: Context = appContext
    val inputData: Data = workerParams.inputData
    val runAttemptCount: Int = workerParams.runAttemptCount
    val id: UUID = workerParams.id
    val tags: Set<String> = workerParams.tags
    @Volatile var isStopped: Boolean = false; internal set
    open fun onStopped() {}
    sealed class Result {
        class Success internal constructor(val outputData: Data) : Result()
        class Failure internal constructor(val outputData: Data) : Result()
        class Retry internal constructor() : Result()
        companion object {
            @JvmStatic fun success(): Result = Success(Data.EMPTY)
            @JvmStatic fun success(outputData: Data): Result = Success(outputData)
            @JvmStatic fun failure(): Result = Failure(Data.EMPTY)
            @JvmStatic fun failure(outputData: Data): Result = Failure(outputData)
            @JvmStatic fun retry(): Result = Retry()
        }
    }
}

abstract class CoroutineWorker(appContext: Context, params: WorkerParameters) : ListenableWorker(appContext, params) {
    abstract suspend fun doWork(): Result
    open suspend fun getForegroundInfo(): ForegroundInfo = ForegroundInfo(0, null)
    suspend fun setForeground(info: ForegroundInfo) {}
    suspend fun setProgress(data: Data) {}
}
abstract class Worker(appContext: Context, params: WorkerParameters) : ListenableWorker(appContext, params) { abstract fun doWork(): Result }
class ForegroundInfo(val notificationId: Int, val notification: android.app.Notification?, val foregroundServiceType: Int = 0)

enum class NetworkType { NOT_REQUIRED, CONNECTED, UNMETERED, NOT_ROAMING, METERED, TEMPORARILY_UNMETERED }
enum class BackoffPolicy { EXPONENTIAL, LINEAR }
enum class ExistingWorkPolicy { REPLACE, KEEP, APPEND, APPEND_OR_REPLACE }
enum class ExistingPeriodicWorkPolicy { REPLACE, KEEP, UPDATE, CANCEL_AND_REENQUEUE }
enum class OutOfQuotaPolicy { RUN_AS_NON_EXPEDITED_WORK_REQUEST, DROP_WORK_REQUEST }

class Constraints private constructor(val requiredNetworkType: NetworkType) {
    class Builder {
        private var net = NetworkType.NOT_REQUIRED
        fun setRequiredNetworkType(t: NetworkType): Builder { net = t; return this }
        fun setRequiresBatteryNotLow(b: Boolean): Builder = this
        fun setRequiresCharging(b: Boolean): Builder = this
        fun setRequiresStorageNotLow(b: Boolean): Builder = this
        fun setRequiresDeviceIdle(b: Boolean): Builder = this
        fun build(): Constraints = Constraints(net)
    }
    companion object { @JvmField val NONE = Constraints(NetworkType.NOT_REQUIRED) }
}

open class WorkRequest internal constructor(val workerClass: Class<out ListenableWorker>, val input: Data, val constraints: Constraints,
                                            val initialDelayMs: Long, val backoffPolicy: BackoffPolicy, val backoffDelayMs: Long, val tags: Set<String>) {
    val id: UUID = UUID.randomUUID()
}

class OneTimeWorkRequest internal constructor(cls: Class<out ListenableWorker>, input: Data, constraints: Constraints, delay: Long, policy: BackoffPolicy, backoff: Long, tags: Set<String>)
    : WorkRequest(cls, input, constraints, delay, policy, backoff, tags) {
    class Builder(private val cls: Class<out ListenableWorker>) {
        private var input = Data.EMPTY; private var constraints = Constraints.NONE; private var delay = 0L
        private var policy = BackoffPolicy.EXPONENTIAL; private var backoff = 30_000L; private val tags = LinkedHashSet<String>()
        fun setInputData(d: Data): Builder { input = d; return this }
        fun setConstraints(c: Constraints): Builder { constraints = c; return this }
        fun setInitialDelay(duration: Long, unit: TimeUnit): Builder { delay = unit.toMillis(duration); return this }
        fun setInitialDelay(duration: Duration): Builder { delay = duration.toMillis(); return this }
        fun setBackoffCriteria(p: BackoffPolicy, d: Long, unit: TimeUnit): Builder { policy = p; backoff = unit.toMillis(d).coerceAtLeast(10_000L); return this }
        fun setBackoffCriteria(p: BackoffPolicy, d: Duration): Builder { policy = p; backoff = d.toMillis().coerceAtLeast(10_000L); return this }
        fun setExpedited(p: OutOfQuotaPolicy): Builder = this
        fun addTag(tag: String): Builder { tags += tag; return this }
        fun keepResultsForAtLeast(d: Long, unit: TimeUnit): Builder = this
        fun build(): OneTimeWorkRequest = OneTimeWorkRequest(cls, input, constraints, delay, policy, backoff, tags.toSet())
    }
    companion object { @JvmStatic fun from(cls: Class<out ListenableWorker>): OneTimeWorkRequest = Builder(cls).build() }
}

inline fun <reified W : ListenableWorker> OneTimeWorkRequestBuilder(): OneTimeWorkRequest.Builder = OneTimeWorkRequest.Builder(W::class.java)

interface Operation

/**
 * مدير المهام الخلفية: في ويندوز تعمل المهمة داخل البرنامج نفسه (وهو مفتوح أو مصغّر)،
 * مع إعادة المحاولة التصاعدية عند الفشل وانتظار الاتصال عند الحاجة.
 */
class WorkManager private constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val unique = ConcurrentHashMap<String, Job>()
    private val byTag = ConcurrentHashMap<String, MutableSet<Job>>()

    private fun online(): Boolean = (DesktopRuntime.appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager).activeNetwork != null

    private fun run(request: WorkRequest): Job = scope.launch {
        if (request.initialDelayMs > 0) delay(request.initialDelayMs)
        var attempt = 0
        while (true) {
            if (request.constraints.requiredNetworkType != NetworkType.NOT_REQUIRED) { while (!online()) delay(5_000) }
            val params = WorkerParameters(request.id, request.input, request.tags, attempt)
            val worker = request.workerClass.getConstructor(Context::class.java, WorkerParameters::class.java).newInstance(DesktopRuntime.appContext, params)
            val result = runCatching {
                when (worker) {
                    is CoroutineWorker -> worker.doWork()
                    is Worker -> worker.doWork()
                    else -> ListenableWorker.Result.failure()
                }
            }.getOrElse { it.printStackTrace(); ListenableWorker.Result.retry() }
            if (result !is ListenableWorker.Result.Retry) break
            attempt++
            if (attempt > 12) break
            val wait = if (request.backoffPolicy == BackoffPolicy.LINEAR) request.backoffDelayMs * attempt else request.backoffDelayMs * (1L shl (attempt - 1).coerceAtMost(6))
            delay(wait.coerceAtMost(5 * 60_000L))
        }
    }

    private fun track(request: WorkRequest, job: Job) {
        request.tags.forEach { t -> byTag.getOrPut(t) { java.util.Collections.newSetFromMap(ConcurrentHashMap()) }.add(job) }
        job.invokeOnCompletion { request.tags.forEach { t -> byTag[t]?.remove(job) } }
    }

    fun enqueue(request: WorkRequest): Operation { track(request, run(request)); return object : Operation {} }
    fun enqueue(requests: List<WorkRequest>): Operation { requests.forEach { enqueue(it) }; return object : Operation {} }
    fun enqueueUniqueWork(uniqueWorkName: String, existingWorkPolicy: ExistingWorkPolicy, request: OneTimeWorkRequest): Operation {
        synchronized(unique) {
            val existing = unique[uniqueWorkName]
            if (existing != null && existing.isActive) {
                when (existingWorkPolicy) {
                    ExistingWorkPolicy.KEEP -> return object : Operation {}
                    ExistingWorkPolicy.APPEND, ExistingWorkPolicy.APPEND_OR_REPLACE -> {
                        val job = scope.launch { existing.join(); run(request).join() }
                        unique[uniqueWorkName] = job; track(request, job); return object : Operation {}
                    }
                    ExistingWorkPolicy.REPLACE -> existing.cancel()
                }
            }
            val job = run(request)
            unique[uniqueWorkName] = job; track(request, job)
        }
        return object : Operation {}
    }
    fun cancelUniqueWork(uniqueWorkName: String): Operation { unique.remove(uniqueWorkName)?.cancel(); return object : Operation {} }
    fun cancelAllWorkByTag(tag: String): Operation { byTag.remove(tag)?.forEach { it.cancel() }; return object : Operation {} }
    fun cancelAllWork(): Operation { unique.values.forEach { it.cancel() }; unique.clear(); return object : Operation {} }
    fun pruneWork(): Operation = object : Operation {}

    companion object {
        private val instance by lazy { WorkManager() }
        @JvmStatic fun getInstance(context: Context): WorkManager = instance
    }
}
