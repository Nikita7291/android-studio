package ru.nikita.autoexam

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.roundToInt
import android.graphics.Bitmap
private val MediaBlue = Color(0xFF315CE8)
private val MediaMuted = Color(0xFF68748C)
private val MediaRoad = Color(0xFFE8EDF4)
private val MediaLine = Color(0xFFB8C3D2)

@Composable
internal fun ParkingManeuverAnimation() {
    val context = LocalContext.current
    val transition = rememberInfiniteTransition(label = "parking_maneuver")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing)
        ),
        label = "car_path_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(context.getString(R.string.txt_animatsiya_manevra), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                context.getString(R.string.txt_traektoriya_parallelnoi_parkovki_zadnim_ho),
                color = MediaMuted,
                fontSize = 12.sp
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MediaRoad)
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    drawLine(
                        color = MediaLine,
                        start = Offset(0f, h * 0.43f),
                        end = Offset(w, h * 0.43f),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, h * 0.86f),
                        end = Offset(w, h * 0.86f),
                        strokeWidth = 3f
                    )
                    drawRoundRect(
                        color = MediaBlue.copy(alpha = 0.12f),
                        topLeft = Offset(w * 0.43f, h * 0.06f),
                        size = Size(w * 0.48f, h * 0.34f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f)
                    )
                    drawRoundRect(
                        color = MediaBlue,
                        topLeft = Offset(w * 0.43f, h * 0.06f),
                        size = Size(w * 0.48f, h * 0.34f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f),
                        style = Stroke(width = 3f)
                    )
                    drawRoundRect(
                        color = Color(0xFF93A3B8),
                        topLeft = Offset(w * 0.48f, h * 0.10f),
                        size = Size(w * 0.10f, h * 0.25f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    drawRoundRect(
                        color = Color(0xFF93A3B8),
                        topLeft = Offset(w * 0.76f, h * 0.10f),
                        size = Size(w * 0.10f, h * 0.25f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    drawLine(
                        color = MediaLine,
                        start = Offset(w * 0.08f, h * 0.67f),
                        end = Offset(w * 0.90f, h * 0.67f),
                        strokeWidth = 2f
                    )
                }

                val firstPhase = (progress / 0.38f).coerceIn(0f, 1f)
                val reversePhase = ((progress - 0.38f) / 0.62f).coerceIn(0f, 1f)
                val xFraction = if (progress < 0.38f) {
                    0.07f + 0.28f * firstPhase
                } else {
                    0.35f + 0.22f * reversePhase
                }
                val yFraction = if (progress < 0.38f) {
                    0.64f
                } else {
                    0.64f - 0.40f * reversePhase
                }
                val rotation = if (progress < 0.38f) 0f else -82f * reversePhase

                Text(
                    text = context.getString(R.string.txt_icon_car),
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (widthPx * xFraction).roundToInt(),
                                y = (heightPx * yFraction).roundToInt()
                            )
                        }
                        .size(42.dp)
                        .graphicsLayer { rotationZ = rotation },
                    fontSize = 31.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(context.getString(R.string.txt_1_podezd), color = MediaMuted, fontSize = 11.sp)
                Text(context.getString(R.string.txt_2_manevr), color = MediaMuted, fontSize = 11.sp)
                Text(context.getString(R.string.txt_3_parkovka), color = MediaMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
internal fun ExercisePhotoSection(exerciseId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var photoPath by remember(exerciseId) {
        mutableStateOf(ExercisePhotoStore.getPhotoPath(context, exerciseId))
    }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun saveSelectedPhoto(uri: Uri, temporaryFile: File? = null) {
        scope.launch {
            isSaving = true
            errorMessage = null
            try {
                photoPath = ExercisePhotoStore.savePhoto(context, exerciseId, uri)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                errorMessage = error.message ?: context.getString(R.string.txt_ne_udalos_sohranit_fotografiyu)
            } finally {
                temporaryFile?.delete()
                isSaving = false
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) saveSelectedPhoto(uri)
    }

    val camera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val capturedFile = pendingCameraFile
        val capturedUri = pendingCameraUri
        pendingCameraFile = null
        pendingCameraUri = null
        if (saved && capturedFile != null && capturedUri != null) {
            saveSelectedPhoto(capturedUri, capturedFile)
        } else {
            capturedFile?.delete()
        }
    }

    val imageBitmap = remember(photoPath) {
        photoPath?.let { path -> BitmapFactory.decodeFile(path)?.asImageBitmap() }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(context.getString(R.string.txt_fotografiya_uprazhneniya), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                context.getString(R.string.txt_dobavte_snimok_ploschadki_ili_zametku_s_za),
                color = MediaMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = context.getString(R.string.txt_fotografiya_uprazhneniya),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                TextButton(
                    onClick = {
                        ExercisePhotoStore.deletePhoto(context, exerciseId)
                        photoPath = null
                        errorMessage = null
                    },
                    enabled = !isSaving
                ) {
                    Text(context.getString(R.string.txt_udalit_fotografiyu))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(context.getString(R.string.txt_vybrat_foto))
                }
                OutlinedButton(
                    onClick = {
                        try {
                            val directory = File(context.cacheDir, "exercise_photos")
                            if (!directory.exists() && !directory.mkdirs()) {
                                throw IOException(context.getString(R.string.txt_ne_udalos_sozdat_vremennuyu_papku))
                            }
                            val file = File.createTempFile("exercise_\${exerciseId}_", ".jpg", directory)
                            val uri = FileProvider.getUriForFile(
                                context,
                                "\${context.packageName}.fileprovider",
                                file
                            )
                            pendingCameraFile = file
                            pendingCameraUri = uri
                            camera.launch(uri)
                        } catch (error: Exception) {
                            errorMessage = error.message ?: context.getString(R.string.txt_ne_udalos_zapustit_kameru)
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(context.getString(R.string.txt_sdelat_foto))
                }
            }

            if (isSaving) {
                androidx.compose.material3.LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    color = Color(0xFFB42318),
                    fontSize = 12.sp
                )
            }
        }
    }
}

private object ExercisePhotoStore {
    private const val PREFERENCES = "exercise_photos"
    private const val MAX_IMAGE_EDGE = 1600

    fun getPhotoPath(context: Context, exerciseId: Int): String? =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString("photo_\${exerciseId}", null)
            ?.takeIf { File(it).exists() }

    suspend fun savePhoto(context: Context, exerciseId: Int, uri: Uri): String =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            } ?: throw IOException(context.getString(R.string.txt_ne_udalos_otkryt_vybrannoe_izobrazhenie))

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IOException(context.getString(R.string.txt_vybrannyi_fail_ne_yavlyaetsya_izobrazhenie))
            }

            var sampleSize = 1
            while (
                bounds.outWidth / sampleSize > MAX_IMAGE_EDGE ||
                bounds.outHeight / sampleSize > MAX_IMAGE_EDGE
            ) {
                sampleSize *= 2
            }

            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: throw IOException(context.getString(R.string.txt_ne_udalos_obrabotat_izobrazhenie))

            try {
                val directory = File(context.filesDir, "exercise_photos")
                if (!directory.exists() && !directory.mkdirs()) {
                    throw IOException(context.getString(R.string.txt_ne_udalos_sozdat_papku_dlya_fotografii))
                }
                val target = File(directory, "exercise_\${exerciseId}.jpg")
                FileOutputStream(target).use { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 86, output)) {
                        throw IOException(context.getString(R.string.txt_ne_udalos_sohranit_fotografiyu))
                    }
                }
                context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                    .edit()
                    .putString("photo_\${exerciseId}", target.absolutePath)
                    .apply()
                target.absolutePath
            } finally {
                bitmap.recycle()
            }
        }

    fun deletePhoto(context: Context, exerciseId: Int) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        preferences.getString("photo_\${exerciseId}", null)?.let { File(it).delete() }
        preferences.edit().remove("photo_\${exerciseId}").apply()
    }
}
