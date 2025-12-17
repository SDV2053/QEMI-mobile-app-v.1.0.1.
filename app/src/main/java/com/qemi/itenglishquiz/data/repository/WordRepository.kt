package com.qemi.itenglishquiz.data.repository

import android.content.Context
import com.qemi.itenglishquiz.data.local.DatabaseHelper
import com.qemi.itenglishquiz.data.local.entities.Word

class WordRepository(private val context: Context) {

    private val dbHelper: DatabaseHelper by lazy {
        DatabaseHelper(context)
    }

    fun addWord(word: Word): Long {
        return try {
            dbHelper.addWord(word)
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }

    fun updateWord(word: Word): Boolean {
        return try {
            dbHelper.updateWord(word) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deleteWord(wordId: Int): Boolean {
        return try {
            dbHelper.deleteWord(wordId) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getAllWords(): List<Word> {
        return try {
            dbHelper.getAllWords()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getWordsByCategory(category: String): List<Word> {
        return try {
            getAllWords().filter { it.category == category }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun close() {
        dbHelper.close()
    }
}