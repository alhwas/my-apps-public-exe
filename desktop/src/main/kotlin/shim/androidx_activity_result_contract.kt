@file:Suppress("unused", "UNUSED_PARAMETER")
package androidx.activity.result.contract

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.result.ActivityResult
import androidx.activity.result.PickVisualMediaRequest

abstract class ActivityResultContract<I, O>

class ActivityResultContracts private constructor() {
    class RequestPermission : ActivityResultContract<String, Boolean>()
    class RequestMultiplePermissions : ActivityResultContract<Array<String>, Map<String, @JvmSuppressWildcards Boolean>>()
    class TakePicture : ActivityResultContract<Uri, Boolean>()
    class TakePicturePreview : ActivityResultContract<Void?, Bitmap?>()
    open class GetContent : ActivityResultContract<String, Uri?>()
    open class GetMultipleContents : ActivityResultContract<String, List<@JvmSuppressWildcards Uri>>()
    open class OpenDocument : ActivityResultContract<Array<String>, Uri?>()
    open class OpenMultipleDocuments : ActivityResultContract<Array<String>, List<@JvmSuppressWildcards Uri>>()
    open class CreateDocument(val mimeType: String = "*/*") : ActivityResultContract<String, Uri?>()
    class StartActivityForResult : ActivityResultContract<android.content.Intent, ActivityResult>()
    open class PickVisualMedia : ActivityResultContract<PickVisualMediaRequest, Uri?>() {
        object ImageOnly
        object ImageAndVideo
        object VideoOnly
    }
}
