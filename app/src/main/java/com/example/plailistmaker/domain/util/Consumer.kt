

package com.example.plailistmaker.domain.util

interface Consumer<T> {
    fun accept(data: T)
    fun onError(error: Exception)
}