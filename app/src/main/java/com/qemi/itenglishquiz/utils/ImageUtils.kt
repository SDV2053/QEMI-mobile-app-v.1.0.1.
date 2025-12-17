package com.qemi.itenglishquiz.utils

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageUtils {

    // Константы для разрешений
    private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    private const val STORAGE_PERMISSION_REQUEST_CODE = 101
    private const val CAMERA_REQUEST_CODE = 102
    private const val GALLERY_REQUEST_CODE = 103

    // Путь к текущему фото
    private var currentPhotoPath: String? = null

    /**
     * Показывает диалог выбора источника фото
     */
    fun showImageSourceDialog(context: Context, activity: Activity) {
        val options = arrayOf("Сделать фото", "Выбрать из галереи", "Отмена")

        AlertDialog.Builder(context)
            .setTitle("Выберите источник фото")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermission(activity)
                    1 -> checkStoragePermission(activity)
                    2 -> dialog.dismiss()
                }
            }
            .show()
    }

    /**
     * Проверяет разрешение на камеру
     */
    private fun checkCameraPermission(activity: Activity) {
        val permissions = mutableListOf<String>()

        // Проверяем разрешение на камеру
        if (ContextCompat.checkSelfPermission(
                activity,
                android.Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(android.Manifest.permission.CAMERA)
        }

        // Для Android < 13 проверяем разрешение на запись
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(
                    activity,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                activity,
                permissions.toTypedArray(),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        } else {
            openCamera(activity)
        }
    }

    /**
     * Проверяет разрешение на доступ к хранилищу
     */
    private fun checkStoragePermission(activity: Activity) {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (ContextCompat.checkSelfPermission(
                    activity,
                    android.Manifest.permission.READ_MEDIA_IMAGES
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11-12
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:${activity.packageName}")
                activity.startActivity(intent)
                return
            }
        } else {
            // Android < 11
            if (ContextCompat.checkSelfPermission(
                    activity,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            if (ContextCompat.checkSelfPermission(
                    activity,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                activity,
                permissions.toTypedArray(),
                STORAGE_PERMISSION_REQUEST_CODE
            )
        } else {
            openGallery(activity)
        }
    }

    /**
     * Открывает камеру
     */
    private fun openCamera(activity: Activity) {
        try {
            val photoFile = createImageFile(activity)
            currentPhotoPath = photoFile.absolutePath

            val photoURI = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.provider",
                photoFile
            )

            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)

            // Добавляем разрешения для камеры приложений
            val resolvedActivities = activity.packageManager.queryIntentActivities(
                takePictureIntent,
                PackageManager.MATCH_DEFAULT_ONLY
            )
            for (resolvedActivityInfo in resolvedActivities) {
                activity.grantUriPermission(
                    resolvedActivityInfo.activityInfo.packageName,
                    photoURI,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            activity.startActivityForResult(takePictureIntent, CAMERA_REQUEST_CODE)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(activity, "Ошибка при открытии камеры", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Открывает галерею
     */
    private fun openGallery(activity: Activity) {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        val pickIntent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )

        // Используем setDataAndType вместо последовательных вызовов setData и setType
        val pickIntentCorrected = Intent(Intent.ACTION_PICK).apply {
            data = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            type = "image/*"
        }

        val chooserIntent = Intent.createChooser(intent, "Выберите изображение")
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(pickIntentCorrected))

        activity.startActivityForResult(chooserIntent, GALLERY_REQUEST_CODE)
    }

    /**
     * Создает файл для изображения
     */
    private fun createImageFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)

        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    /**
     * Обрабатывает результат выбора изображения
     */
    fun handleActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        activity: Activity,
        onImageSelected: (Bitmap) -> Unit
    ) {
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            CAMERA_REQUEST_CODE -> {
                currentPhotoPath?.let { path ->
                    val bitmap = getRotatedBitmap(path)
                    bitmap?.let { onImageSelected(it) }
                }
            }

            GALLERY_REQUEST_CODE -> {
                data?.data?.let { uri ->
                    try {
                        activity.contentResolver.openInputStream(uri)?.use { inputStream ->
                            val bitmap = BitmapFactory.decodeStream(inputStream)
                            bitmap?.let { onImageSelected(it) }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(activity, "Ошибка при загрузке изображения", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    /**
     * Исправляет поворот изображения
     */
    private fun getRotatedBitmap(imagePath: String): Bitmap? {
        return try {
            var bitmap = BitmapFactory.decodeFile(imagePath)

            // Исправляем поворот
            val exif = ExifInterface(imagePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            if (orientation != ExifInterface.ORIENTATION_NORMAL) {
                bitmap = Bitmap.createBitmap(
                    bitmap,
                    0, 0,
                    bitmap.width, bitmap.height,
                    matrix, true
                )
            }

            // Сжимаем изображение
            compressAndSaveImage(bitmap, imagePath)
            BitmapFactory.decodeFile(imagePath)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Сжимает и сохраняет изображение
     */
    private fun compressAndSaveImage(bitmap: Bitmap, filePath: String) {
        try {
            // Создаем уменьшенную копию (макс. 800x800)
            val maxSize = 800
            var width = bitmap.width
            var height = bitmap.height
            val bitmapRatio = width.toFloat() / height.toFloat()

            if (bitmapRatio > 1) {
                width = maxSize
                height = (width / bitmapRatio).toInt()
            } else {
                height = maxSize
                width = (height * bitmapRatio).toInt()
            }

            val scaledBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true)

            // Сохраняем сжатое изображение
            FileOutputStream(filePath).use { outputStream ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                outputStream.flush()
            }
            scaledBitmap.recycle()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Сохраняет изображение в галерею
     */
    fun saveImageToGallery(context: Context, bitmap: Bitmap, fileName: String): Uri? {
        return try {
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                }
            }

            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )

            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
                }
            }

            uri
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Загружает изображение из файла
     */
    fun loadImageFromFile(filePath: String?): Bitmap? {
        if (filePath.isNullOrEmpty()) return null

        return try {
            BitmapFactory.decodeFile(filePath)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Обрабатывает запрос разрешений
     */
    fun handlePermissionResult(
        requestCode: Int,
        grantResults: IntArray,
        activity: Activity
    ) {
        when (requestCode) {
            CAMERA_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera(activity)
                } else {
                    Toast.makeText(
                        activity,
                        "Для использования камеры необходимо разрешение",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            STORAGE_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openGallery(activity)
                } else {
                    Toast.makeText(
                        activity,
                        "Для выбора фото необходимо разрешение",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}