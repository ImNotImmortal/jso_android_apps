package com.example.tosurvivevalhalla.game.archive

import android.graphics.Bitmap

/**
 * Archivovaný pôvodný dizajn postavičky hráča (16x16 pixel-art Viking so sekerou a štítom).
 * Uchovaný pre spätnú referenciu alebo budúce využitie ako voliteľný hrdina / skin.
 */
@Suppress("unused")
object LegacyVikingHeroArchive {

    fun createLegacyVikingPixelArtBitmap(): Bitmap {
        val size = 16
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

        val _0 = 0x00000000.toInt()
        val H = 0xFF8B9BB4.toInt()
        val G = 0xFFD4AF37.toInt()
        val F = 0xFFFFC896.toInt()
        val E = 0xFF1A1A1A.toInt()
        val B = 0xFFD9572B.toInt()
        val T = 0xFFA82B2B.toInt()
        val L = 0xFF593822.toInt()
        val S = 0xFF4A5468.toInt()
        val A = 0xFFC0D0E0.toInt()

        val pixels = intArrayOf(
            _0, _0, _0, G, _0, _0, _0, _0, _0, _0, _0, G, _0, _0, _0, _0,
            _0, _0, G, H, H, _0, _0, _0, _0, H, H, G, _0, _0, _0, _0,
            _0, _0, _0, H, H, H, G, G, H, H, H, _0, _0, _0, _0, _0,
            _0, _0, _0, H, F, F, F, F, F, F, H, _0, _0, _0, _0, _0,
            _0, _0, _0, H, E, F, F, F, E, F, H, _0, _0, _0, _0, _0,
            _0, _0, _0, B, B, B, B, B, B, B, B, _0, _0, _0, _0, _0,
            _0, _0, B, B, B, B, B, B, B, B, B, B, _0, _0, _0, _0,
            _0, _0, _0, B, B, B, B, B, B, B, B, _0, _0, _0, _0, _0,
            _0, S, S, T, T, T, T, T, T, T, T, A, A, _0, _0, _0,
            S, S, S, S, T, T, T, T, T, T, T, A, A, A, _0, _0,
            S, S, S, S, T, T, L, L, T, T, T, _0, A, _0, _0, _0,
            _0, S, S, T, T, L, G, G, L, T, T, _0, _0, _0, _0, _0,
            _0, _0, _0, T, T, T, T, T, T, T, T, _0, _0, _0, _0, _0,
            _0, _0, _0, L, L, _0, _0, _0, _0, L, L, _0, _0, _0, _0, _0,
            _0, _0, _0, L, L, _0, _0, _0, _0, L, L, _0, _0, _0, _0, _0,
            _0, _0, _0, L, L, _0, _0, _0, _0, L, L, _0, _0, _0, _0, _0
        )

        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        return bitmap
    }
}
