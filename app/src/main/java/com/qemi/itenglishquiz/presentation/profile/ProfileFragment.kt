package com.qemi.itenglishquiz.presentation.profile

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.qemi.itenglishquiz.databinding.FragmentProfileBinding
import com.qemi.itenglishquiz.presentation.auth.LoginActivity
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper

    // Для работы с изображениями
    private var profileImagePath: String? = null
    private var currentPhotoPath: String? = null

    // Константы для разрешений
    private companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
        private const val STORAGE_PERMISSION_REQUEST_CODE = 101
        private const val CAMERA_REQUEST_CODE = 102
        private const val GALLERY_REQUEST_CODE = 103
    }

    // Launcher для камеры
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            handleCameraResult()
        }
    }

    // Launcher для галереи
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                handleGalleryResult(uri)
            }
        }
    }

    // Launcher для запроса разрешений
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[android.Manifest.permission.CAMERA] ?: false
        val storageGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[android.Manifest.permission.READ_MEDIA_IMAGES] ?: false
        } else {
            permissions[android.Manifest.permission.READ_EXTERNAL_STORAGE] ?: false
        }

        if (cameraGranted) {
            openCamera()
        } else if (storageGranted) {
            openGallery()
        } else {
            Toast.makeText(requireContext(), "Для выбора фото необходимо разрешение", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())

        // Загружаем данные пользователя
        loadUserData()

        // Загружаем фото профиля
        loadProfileImage()

        // Обработчики кнопок
        setupClickListeners()
    }

    private fun loadUserData() {
        val sharedPref = requireContext().getSharedPreferences("user_prefs", 0)
        val email = sharedPref.getString("user_email", "No email")
        val role = sharedPref.getString("user_role", "USER")
        val userId = sharedPref.getInt("user_id", 0)

        // Сохраняем путь к фото
        profileImagePath = sharedPref.getString("profile_image_path", null)

        // Устанавливаем email
        binding.emailTextView.text = email

        // Устанавливаем роль
        val roleText = when (role) {
            "ADMIN" -> "Администратор"
            "TEACHER" -> "Преподаватель"
            else -> "Пользователь"
        }
        binding.roleTextView.text = roleText

        // Отображаем ID пользователя (для отладки)
        binding.userIdTextView.text = "ID: $userId"
    }

    private fun loadProfileImage() {
        profileImagePath?.let { path ->
            try {
                val file = File(path)
                if (file.exists()) {
                    val bitmap = android.graphics.BitmapFactory.decodeFile(path)
                    bitmap?.let {
                        binding.profileImageView.setImageBitmap(it)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupClickListeners() {
        binding.changePhotoButton.setOnClickListener {
            showImageSourceDialog()
        }

        binding.savePhotoButton.setOnClickListener {
            saveProfileImage()
        }

        binding.logoutButton.setOnClickListener {
            logout()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Сделать фото", "Выбрать из галереи", "Отмена")

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите источник фото")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermission() // Сделать фото
                    1 -> checkStoragePermission() // Выбрать из галереи
                    2 -> dialog.dismiss() // Отмена
                }
            }
            .show()
    }

    private fun checkCameraPermission() {
        val permissions = mutableListOf<String>()

        // Проверяем разрешение на камеру
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(android.Manifest.permission.CAMERA)
        }

        // Для старых Android проверяем разрешение на запись
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        } else {
            openCamera()
        }
    }

    private fun checkStoragePermission() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.READ_MEDIA_IMAGES
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            // Android < 13
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        } else {
            openGallery()
        }
    }

    private fun openCamera() {
        try {
            val photoFile = createImageFile()
            currentPhotoPath = photoFile.absolutePath

            val photoURI = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                photoFile
            )

            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

            takePictureLauncher.launch(takePictureIntent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Ошибка при открытии камеры", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)

        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    private fun handleCameraResult() {
        currentPhotoPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                try {
                    val bitmap = android.graphics.BitmapFactory.decodeFile(path)
                    bitmap?.let {
                        // Поворачиваем изображение если нужно
                        val rotatedBitmap = rotateImageIfRequired(it, path)

                        // Устанавливаем изображение в ImageView
                        binding.profileImageView.setImageBitmap(rotatedBitmap)

                        // Показываем кнопку сохранения
                        binding.savePhotoButton.visibility = View.VISIBLE

                        // Сохраняем bitmap для последующего сохранения
                        binding.profileImageView.tag = rotatedBitmap

                        Toast.makeText(requireContext(), "Фото сделано!", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Ошибка обработки фото", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun rotateImageIfRequired(bitmap: Bitmap, imagePath: String): Bitmap {
        try {
            val exif = android.media.ExifInterface(imagePath)
            val orientation = exif.getAttributeInt(
                android.media.ExifInterface.TAG_ORIENTATION,
                android.media.ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = android.graphics.Matrix()
            when (orientation) {
                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                else -> return bitmap
            }

            return Bitmap.createBitmap(
                bitmap, 0, 0,
                bitmap.width, bitmap.height,
                matrix, true
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return bitmap
    }

    private fun openGallery() {
        try {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Галерея не найдена", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleGalleryResult(uri: android.net.Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            bitmap?.let {
                // Устанавливаем изображение в ImageView
                binding.profileImageView.setImageBitmap(it)

                // Показываем кнопку сохранения
                binding.savePhotoButton.visibility = View.VISIBLE

                // Сохраняем bitmap для последующего сохранения
                binding.profileImageView.tag = bitmap

                Toast.makeText(requireContext(), "Фото выбрано", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Ошибка при загрузке фото", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfileImage() {
        val bitmap = binding.profileImageView.tag as? Bitmap
            ?: (binding.profileImageView.drawable as? BitmapDrawable)?.bitmap

        if (bitmap == null) {
            Toast.makeText(requireContext(), "Нет фото для сохранения", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Получаем ID пользователя
            val sharedPref = requireContext().getSharedPreferences("user_prefs", 0)
            val userId = sharedPref.getInt("user_id", 0)

            if (userId == 0) {
                Toast.makeText(requireContext(), "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show()
                return
            }

            // Создаем файл для сохранения
            val profileDir = File(requireContext().filesDir, "profile_images")
            if (!profileDir.exists()) {
                profileDir.mkdirs()
            }

            val fileName = "profile_${userId}_${System.currentTimeMillis()}.jpg"
            val file = File(profileDir, fileName)

            // Сжимаем и сохраняем изображение
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()

            // Обновляем в базе данных
            val success = dbHelper.updateUserProfileImage(userId, file.absolutePath)

            if (success) {
                // Сохраняем путь в SharedPreferences
                sharedPref.edit()
                    .putString("profile_image_path", file.absolutePath)
                    .apply()

                profileImagePath = file.absolutePath

                Toast.makeText(requireContext(), "Фото профиля сохранено!", Toast.LENGTH_SHORT).show()
                binding.savePhotoButton.visibility = View.GONE
            } else {
                Toast.makeText(requireContext(), "Ошибка при сохранении фото", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Ошибка при сохранении фото", Toast.LENGTH_SHORT).show()
        }
    }

    private fun logout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Выход")
            .setMessage("Вы уверены, что хотите выйти?")
            .setPositiveButton("Да") { dialog, _ ->
                performLogout()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun performLogout() {
        val sharedPref = requireContext().getSharedPreferences("user_prefs", 0)
        sharedPref.edit().clear().apply()

        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        activity?.finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}