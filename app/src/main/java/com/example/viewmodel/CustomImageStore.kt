package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSkinOption
import java.io.File
import java.io.FileOutputStream

object CustomImageStore {
    private const val MAX_DIM_PX = 256

    fun fileNameFor(slot: BlockCreationSlot, itemId: String): String {
        if (slot == BlockCreationSlot.BLOCK_SKIN && itemId == BlockSkinOption.BlockOfCreation.id) {
            return "custom_block.png"
        }
        val safeId = itemId.replace(Regex("[^A-Za-z0-9_]"), "_")
        return "creation_${slot.id}_$safeId.png"
    }

    fun loadAll(
        context: Context,
        overrides: Map<String, BlockCreationOverride>
    ): Map<String, ImageBitmap> = buildMap {
        val dir = context.filesDir ?: return@buildMap
        overrides.forEach { (key, override) ->
            if (!override.useCustomImage) return@forEach
            val file = File(dir, fileNameFor(override.slot, override.itemId))
            if (!file.exists()) return@forEach
            runCatching {
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()?.let { put(key, it) }
            }
        }
    }

    fun saveImageFromUri(
        context: Context,
        slot: BlockCreationSlot,
        itemId: String,
        uri: Uri
    ): ImageBitmap? = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@runCatching null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val maxSrc = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sample = 1
        while (maxSrc / (sample * 2) >= MAX_DIM_PX) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            ?: return@runCatching null
        val scaled = if (decoded.width > MAX_DIM_PX || decoded.height > MAX_DIM_PX) {
            val scale = MAX_DIM_PX.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }
        val outFile = File(context.filesDir, fileNameFor(slot, itemId))
        FileOutputStream(outFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        scaled.asImageBitmap()
    }.getOrNull()
}
