package com.qemi.itenglishquiz.utils

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.qemi.itenglishquiz.R

object DialogHelper {

    /**
     * Показывает диалог подтверждения с двумя кнопками (базовая версия)
     * @param context Контекст
     * @param title Заголовок диалога
     * @param message Сообщение
     * @param onConfirm Действие при подтверждении
     * @param onCancel Действие при отмене (необязательно)
     */
    fun showConfirmDialog(
        context: Context,
        title: String,
        message: String,
        onConfirm: () -> Unit,
        onCancel: (() -> Unit)? = null
    ) {
        showConfirmDialog(
            context = context,
            title = title,
            message = message,
            confirmButtonText = "Подтвердить",
            cancelButtonText = "Отмена",
            onConfirm = onConfirm,
            onCancel = onCancel
        )
    }

    /**
     * Показывает диалог подтверждения с кастомными текстами кнопок (перегруженная версия)
     * @param context Контекст
     * @param title Заголовок диалога
     * @param message Сообщение
     * @param confirmButtonText Текст кнопки подтверждения
     * @param cancelButtonText Текст кнопки отмены
     * @param onConfirm Действие при подтверждении
     * @param onCancel Действие при отмене (необязательно)
     */
    fun showConfirmDialog(
        context: Context,
        title: String,
        message: String,
        confirmButtonText: String = "Подтвердить",
        cancelButtonText: String = "Отмена",
        onConfirm: () -> Unit,
        onCancel: (() -> Unit)? = null
    ) {
        // Создаем кастомный макет диалога
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null)

        // Находим элементы
        val titleTextView = dialogView.findViewById<TextView>(R.id.dialogTitle)
        val messageTextView = dialogView.findViewById<TextView>(R.id.dialogMessage)
        val confirmButton = dialogView.findViewById<Button>(R.id.confirmButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)

        // Устанавливаем текст
        titleTextView.text = title
        messageTextView.text = message
        confirmButton.text = confirmButtonText
        cancelButton.text = cancelButtonText

        // Создаем диалог
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        // Настраиваем прозрачный фон
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Обработчики кнопок
        confirmButton.setOnClickListener {
            onConfirm()
            dialog.dismiss()
        }

        cancelButton.setOnClickListener {
            onCancel?.invoke()
            dialog.dismiss()
        }

        // Показываем диалог
        dialog.show()
    }

    /**
     * Показывает диалог подтверждения с кастомными текстами кнопок (старая версия - для обратной совместимости)
     */
    @Deprecated("Используйте showConfirmDialog с параметрами confirmButtonText и cancelButtonText",
        ReplaceWith("showConfirmDialog(context, title, message, confirmButtonText, cancelButtonText, onConfirm, onCancel)"))
    fun showConfirmDialogWithCustomButtons(
        context: Context,
        title: String,
        message: String,
        confirmButtonText: String,
        cancelButtonText: String,
        onConfirm: () -> Unit,
        onCancel: (() -> Unit)? = null
    ) {
        showConfirmDialog(
            context = context,
            title = title,
            message = message,
            confirmButtonText = confirmButtonText,
            cancelButtonText = cancelButtonText,
            onConfirm = onConfirm,
            onCancel = onCancel
        )
    }

    /**
     * Показывает простой диалог с сообщением
     */
    fun showMessageDialog(
        context: Context,
        title: String,
        message: String,
        buttonText: String = "OK"
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(buttonText) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    /**
     * Показывает диалог прогресса
     */
    fun showProgressDialog(context: Context, message: String): AlertDialog {
        return AlertDialog.Builder(context)
            .setMessage(message)
            .setCancelable(false)
            .create()
    }

    /**
     * Показывает Toast сообщение об ошибке
     */
    fun showError(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    /**
     * Показывает Toast сообщение об успехе
     */
    fun showSuccess(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Показывает диалог с ошибкой
     */
    fun showErrorDialog(
        context: Context,
        title: String = "Ошибка",
        message: String
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .setIcon(android.R.drawable.ic_dialog_alert)
            .create()
            .show()
    }

    /**
     * Показывает диалог выбора из списка
     */
    fun showListDialog(
        context: Context,
        title: String,
        items: List<String>,
        onItemSelected: (position: Int, item: String) -> Unit
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setItems(items.toTypedArray()) { dialog, which ->
                onItemSelected(which, items[which])
                dialog.dismiss()
            }
            .create()
            .show()
    }

    /**
     * Показывает диалог с одной текстовой кнопкой
     */
    fun showSingleButtonDialog(
        context: Context,
        title: String,
        message: String,
        buttonText: String = "OK",
        onButtonClick: (() -> Unit)? = null
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(buttonText) { dialog, _ ->
                onButtonClick?.invoke()
                dialog.dismiss()
            }
            .setCancelable(false)
            .create()
            .show()
    }
}