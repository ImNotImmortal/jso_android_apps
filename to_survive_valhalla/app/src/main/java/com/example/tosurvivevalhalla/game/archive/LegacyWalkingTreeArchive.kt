package com.example.tosurvivevalhalla.game.archive

import android.graphics.Bitmap

/**
 * Archivovaný pôvodný dizajn nepriateľa WalkingTree (16x16 pixel-art mŕtvy pník s červenými očami).
 * Uchovaný pre spätnú referenciu alebo budúce využitie.
 */
@Suppress("unused")
object LegacyWalkingTreeArchive {

    fun createLegacyDeadTreePixelArtBitmap(): Bitmap {
        val size = 16
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

        val _0 = 0x00000000.toInt()
        val W = 0xFF5D3A1A.toInt()
        val D = 0xFF3D2410.toInt()
        val L = 0xFF7D522A.toInt()
        val R = 0xFFFF1A1A.toInt()
        val Y = 0xFFFFD700.toInt()
        val M = 0xFF2A5A35.toInt()

        val pixels = intArrayOf(
            _0, _0, D, W, _0, _0, W, D, _0, W, D, _0, _0, _0, _0, _0,
            _0, D, W, L, L, W, L, L, W, L, W, D, _0, _0, _0, _0,
            _0, W, L, D, D, L, D, D, L, D, W, D, _0, _0, _0, _0,
            _0, D, W, W, W, W, W, W, W, W, W, D, _0, _0, _0, _0,
            _0, W, D, R, Y, R, D, D, R, Y, R, W, _0, _0, _0, _0,
            _0, W, D, R, R, R, D, D, R, R, R, W, _0, _0, _0, _0,
            _0, D, W, W, D, D, D, D, D, W, W, D, _0, _0, _0, _0,
            _0, W, D, W, W, M, M, W, W, D, W, D, _0, _0, _0, _0,
            _0, W, D, M, W, W, W, W, M, D, W, D, _0, _0, _0, _0,
            _0, D, W, W, D, W, W, D, W, W, W, D, _0, _0, _0, _0,
            _0, W, D, W, W, W, W, W, W, D, W, D, _0, _0, _0, _0,
            _0, D, W, W, D, W, W, D, W, W, W, D, _0, _0, _0, _0,
            D, W, D, _0, W, D, _0, D, W, _0, D, W, D, _0, _0, _0,
            W, D, _0, _0, D, W, _0, W, D, _0, _0, D, W, _0, _0, _0,
            W, D, _0, _0, _0, D, _0, D, _0, _0, _0, _0, D, _0, _0, _0,
            _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0
        )

        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        return bitmap
    }
}
