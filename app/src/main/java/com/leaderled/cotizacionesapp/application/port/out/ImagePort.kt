package com.leaderled.cotizacionesapp.application.port.out

import android.net.Uri

interface ImagePort {
    fun store(uri: Uri, ownerId: String): String
    fun load(path: String): Uri?
}