package com.example.data

import java.io.Closeable
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.util.zip.Inflater

sealed interface TheWarriorsCheck {
    data class Valid(val discId: String, val title: String) : TheWarriorsCheck
    data class Rejected(val reason: String, val detectedId: String? = null, val detectedTitle: String? = null) : TheWarriorsCheck
    data object Unknown : TheWarriorsCheck
}

/**
 * Strict PSP disc validator locked exclusively to Rockstar Games' "The Warriors":
 * - ULUS-10213 (North America / USA)
 * - ULES-00483 (Europe / PAL)
 *
 * Parses ISO-9660 PVD, UMD_DATA.BIN, PSP_GAME/PARAM.SFO, CSO compressed blocks,
 * and PBP EBOOT packages so renamed or unrelated PSP games are immediately blocked.
 */
object TheWarriorsValidator {

    private val ALLOWED_ID_PREFIXES = listOf("ULUS10213", "ULES00483")
    private val BLOCKED_TITLE_KEYWORDS = listOf(
        "dynasty", "samurai", "orochi", "musou", "undead", "gundam",
        "strikeforce", "warriors of", "street", "koei", "legends", "all-stars"
    )
    private const val SECTOR_SIZE = 2048

    fun isTheWarriorsFile(file: File, originalName: String = file.name): Boolean {
        return validateFile(file, originalName) is TheWarriorsCheck.Valid
    }

    fun validateFile(file: File, originalName: String = file.name): TheWarriorsCheck {
        if (!file.exists() || file.length() < 64L) {
            return TheWarriorsCheck.Rejected("File rusak atau terlalu kecil.")
        }
        return try {
            RandomAccessFile(file, "r").use { raf ->
                validateChannel(raf.channel, file.length(), originalName)
            }
        } catch (_: Exception) {
            TheWarriorsCheck.Rejected("Tidak dapat membaca header file game.")
        }
    }

    /**
     * Fast pre-flight check directly on a seekable FileChannel (e.g. from SAF ContentResolver)
     * so wrong games are blocked in milliseconds before copying gigabytes of data.
     */
    fun validateChannel(ch: FileChannel, fileLength: Long, originalName: String): TheWarriorsCheck {
        val ext = originalName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "iso" -> validateIsoOrCso(RandomAccessIsoReader(ch, fileLength))
            "cso" -> {
                val csoReader = CsoSectorReader.open(ch, fileLength)
                    ?: return TheWarriorsCheck.Rejected("Header file .cso tidak valid atau bukan game PSP.")
                csoReader.use { validateIsoOrCso(it) }
            }
            "pbp" -> validatePbp(ch, fileLength)
            "chd" -> validateByNameFallback(originalName, "Format .chd")
            else -> TheWarriorsCheck.Rejected(
                "Format .$ext tidak didukung. Hanya file PSP The Warriors (.iso / .cso)."
            )
        }
    }

    private fun validateIsoOrCso(reader: SectorReader): TheWarriorsCheck {
        val pvd = reader.readSector(16L)
            ?: return TheWarriorsCheck.Rejected("Struktur disc ISO/CSO PSP tidak valid.")
        val type = pvd[0].toInt() and 0xFF
        val magic = ascii(pvd, 1, 5)
        if (type != 1 || magic != "CD001") {
            return TheWarriorsCheck.Rejected("File ini bukan image disc PSP (ISO-9660) yang sah.")
        }

        val rootLba = readLeUInt32(pvd, 158)
        val rootLen = readLeUInt32(pvd, 166).coerceAtMost(512L * 1024L).toInt()
        if (rootLba <= 0L || rootLen <= 0) {
            return TheWarriorsCheck.Rejected("Direktori root disc PSP tidak ditemukan.")
        }

        val rootEntries = readDirectory(reader, rootLba, rootLen)
        var detectedId: String? = null
        var detectedTitle: String? = null

        // 1. Check UMD_DATA.BIN (fastest & definitive PSP serial ID)
        val umdDataEntry = rootEntries.firstOrNull { !it.isDir && it.name.equals("UMD_DATA.BIN", ignoreCase = true) }
        if (umdDataEntry != null) {
            val data = readFileSlice(reader, umdDataEntry.lba, umdDataEntry.size.coerceAtMost(128))
            if (data != null && data.isNotEmpty()) {
                val raw = ascii(data, 0, data.size).substringBefore('|').trim()
                if (raw.isNotEmpty()) {
                    detectedId = raw
                }
            }
        }

        // 2. Check PSP_GAME/PARAM.SFO (contains both DISC_ID and TITLE)
        val pspGameDir = rootEntries.firstOrNull { it.isDir && it.name.equals("PSP_GAME", ignoreCase = true) }
        if (pspGameDir != null) {
            val pspEntries = readDirectory(reader, pspGameDir.lba, pspGameDir.size.coerceAtMost(256 * 1024))
            val sfoEntry = pspEntries.firstOrNull { !it.isDir && it.name.equals("PARAM.SFO", ignoreCase = true) }
            if (sfoEntry != null && sfoEntry.size in 20..(256 * 1024)) {
                val sfoBytes = readFileSlice(reader, sfoEntry.lba, sfoEntry.size)
                if (sfoBytes != null) {
                    val info = parseParamSfo(sfoBytes)
                    if (detectedId.isNullOrBlank()) detectedId = info.discId
                    detectedTitle = info.title
                }
            }
        }

        return evaluateMetadata(detectedId, detectedTitle)
    }

    private fun validatePbp(ch: FileChannel, fileLength: Long): TheWarriorsCheck {
        if (fileLength < 40L) return TheWarriorsCheck.Rejected("Header file .pbp tidak valid.")
        val header = readBytesAt(ch, 0L, 40) ?: return TheWarriorsCheck.Unknown
        if (header[0] != 0.toByte() || ascii(header, 1, 3) != "PBP") {
            return TheWarriorsCheck.Rejected("File ini bukan paket PSP (.pbp) yang sah.")
        }
        val sfoStart = readLeUInt32(header, 8)
        val sfoEnd = readLeUInt32(header, 12)
        val sfoLen = (sfoEnd - sfoStart).toInt()
        if (sfoStart < 40L || sfoLen < 20 || sfoLen > 256 * 1024 || sfoEnd > fileLength) {
            return TheWarriorsCheck.Rejected("Metadata PARAM.SFO tidak ditemukan di dalam file .pbp.")
        }
        val sfoBytes = readBytesAt(ch, sfoStart, sfoLen) ?: return TheWarriorsCheck.Unknown
        val info = parseParamSfo(sfoBytes)
        return evaluateMetadata(info.discId, info.title)
    }

    private fun validateByNameFallback(originalName: String, sourceLabel: String): TheWarriorsCheck {
        val lowerRaw = originalName.lowercase()
        val norm = lowerRaw.replace(Regex("[^a-z0-9]"), "")
        val hasBlockedKeyword = BLOCKED_TITLE_KEYWORDS.any { lowerRaw.contains(it) }
        val idMatch = ALLOWED_ID_PREFIXES.any { norm.contains(it.lowercase()) }
        val titleMatch = norm.contains("thewarriors") && !hasBlockedKeyword
        return if (idMatch || titleMatch) {
            val discId = when {
                norm.contains("ules00483") -> "ULES-00483"
                else -> "ULUS-10213"
            }
            TheWarriorsCheck.Valid(discId = discId, title = "The Warriors")
        } else {
            TheWarriorsCheck.Rejected(
                reason = "$sourceLabel bukan The Warriors. Launcher ini hanya menerima The Warriors PSP (ULUS-10213 / ULES-00483)."
            )
        }
    }

    private fun evaluateMetadata(rawId: String?, rawTitle: String?): TheWarriorsCheck {
        val cleanId = rawId?.uppercase()?.replace(Regex("[^A-Z0-9]"), "").orEmpty()
        val idMatched = cleanId.isNotEmpty() && ALLOWED_ID_PREFIXES.any { cleanId.startsWith(it) }

        val cleanTitle = rawTitle?.trim().orEmpty()
        val lowerTitle = cleanTitle.lowercase().replace(Regex("\\s+"), " ")
        val hasBlockedKeyword = BLOCKED_TITLE_KEYWORDS.any { lowerTitle.contains(it) }
        val titleMatched = !hasBlockedKeyword && (
            lowerTitle == "the warriors" ||
                lowerTitle.startsWith("the warriors ") ||
                lowerTitle.startsWith("the warriors:") ||
                lowerTitle.startsWith("the warriors(") ||
                lowerTitle.startsWith("the warriors -")
            )

        if (idMatched || titleMatched) {
            val displayId = when {
                cleanId.startsWith("ULES00483") -> "ULES-00483"
                cleanId.startsWith("ULUS10213") -> "ULUS-10213"
                !rawId.isNullOrBlank() -> rawId.trim()
                else -> "ULUS-10213"
            }
            val displayTitle = cleanTitle.ifBlank { "The Warriors" }
            return TheWarriorsCheck.Valid(discId = displayId, title = displayTitle)
        }

        val detectedLabel = buildString {
            if (cleanTitle.isNotBlank()) append(cleanTitle)
            if (!rawId.isNullOrBlank()) {
                if (isNotEmpty()) append(" ")
                append("[${rawId.trim()}]")
            }
        }
        val detail = if (detectedLabel.isNotBlank()) {
            "Diblokir: '$detectedLabel' bukan The Warriors. Launcher ini khusus The Warriors PSP (ULUS-10213 / ULES-00483)."
        } else {
            "Diblokir: Identitas game PSP tidak cocok. Launcher ini khusus The Warriors PSP (ULUS-10213 / ULES-00483)."
        }
        return TheWarriorsCheck.Rejected(reason = detail, detectedId = rawId, detectedTitle = rawTitle)
    }

    private data class DirEntry(val name: String, val lba: Long, val size: Int, val isDir: Boolean)
    private data class SfoInfo(val discId: String?, val title: String?)

    private fun readDirectory(reader: SectorReader, startLba: Long, totalBytes: Int): List<DirEntry> {
        val result = ArrayList<DirEntry>(16)
        val sectors = ((totalBytes + SECTOR_SIZE - 1) / SECTOR_SIZE).coerceIn(1, 32)
        for (s in 0 until sectors) {
            val buf = reader.readSector(startLba + s) ?: break
            var pos = 0
            while (pos < SECTOR_SIZE) {
                val recLen = buf[pos].toInt() and 0xFF
                if (recLen == 0) break
                if (pos + recLen > SECTOR_SIZE || recLen < 34) break
                val idLen = buf[pos + 32].toInt() and 0xFF
                if (pos + 33 + idLen <= SECTOR_SIZE && idLen > 0) {
                    val rawName = ascii(buf, pos + 33, idLen).substringBefore(';')
                    val lba = readLeUInt32(buf, pos + 2)
                    val size = readLeUInt32(buf, pos + 10).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                    val flags = buf[pos + 25].toInt() and 0xFF
                    val isDir = (flags and 0x02) != 0
                    if (rawName != "\u0000" && rawName != "\u0001") {
                        result.add(DirEntry(rawName, lba, size, isDir))
                    }
                }
                pos += recLen
            }
        }
        return result
    }

    private fun readFileSlice(reader: SectorReader, startLba: Long, byteLen: Int): ByteArray? {
        if (byteLen <= 0) return null
        val out = ByteArray(byteLen)
        var written = 0
        var lba = startLba
        while (written < byteLen) {
            val sec = reader.readSector(lba++) ?: return if (written > 0) out.copyOf(written) else null
            val copy = (byteLen - written).coerceAtMost(SECTOR_SIZE)
            System.arraycopy(sec, 0, out, written, copy)
            written += copy
        }
        return out
    }

    private fun parseParamSfo(data: ByteArray): SfoInfo {
        if (data.size < 20) return SfoInfo(null, null)
        if (data[0] != 0.toByte() || data[1] != 'P'.code.toByte() || data[2] != 'S'.code.toByte() || data[3] != 'F'.code.toByte()) {
            return SfoInfo(null, null)
        }
        val keyTableStart = readLeUInt32(data, 8).toInt()
        val dataTableStart = readLeUInt32(data, 12).toInt()
        val count = readLeUInt32(data, 16).toInt().coerceIn(0, 128)
        var discId: String? = null
        var title: String? = null

        for (i in 0 until count) {
            val base = 20 + i * 16
            if (base + 16 > data.size) break
            val keyOff = readLeUInt16(data, base)
            val dataLen = readLeUInt32(data, base + 4).toInt()
            val dataOff = readLeUInt32(data, base + 12).toInt()
            val kPos = keyTableStart + keyOff
            val dPos = dataTableStart + dataOff
            if (kPos < 0 || kPos >= data.size || dPos < 0 || dPos >= data.size) continue
            val key = readCString(data, kPos)
            if (key == "DISC_ID" || key == "TITLE") {
                val end = (dPos + dataLen).coerceAtMost(data.size)
                val value = String(data, dPos, (end - dPos).coerceAtLeast(0), Charsets.UTF_8)
                    .substringBefore('\u0000')
                    .trim()
                if (key == "DISC_ID") discId = value
                if (key == "TITLE") title = value
            }
        }
        return SfoInfo(discId, title)
    }

    private interface SectorReader : Closeable {
        fun readSector(lba: Long): ByteArray?
        override fun close() {}
    }

    private class RandomAccessIsoReader(
        private val ch: FileChannel,
        private val fileLength: Long
    ) : SectorReader {
        override fun readSector(lba: Long): ByteArray? {
            val offset = lba * SECTOR_SIZE
            if (offset < 0L || offset + 64L > fileLength) return null
            return readBytesAt(ch, offset, SECTOR_SIZE.coerceAtMost((fileLength - offset).toInt()))
                ?.let { if (it.size == SECTOR_SIZE) it else it.copyOf(SECTOR_SIZE) }
        }
    }

    private class CsoSectorReader(
        private val ch: FileChannel,
        private val fileLength: Long,
        private val blockSize: Int,
        private val align: Int,
        private val indexTable: LongArray
    ) : SectorReader {
        private val inflater = Inflater(true)

        override fun readSector(lba: Long): ByteArray? {
            if (blockSize != SECTOR_SIZE && blockSize > 0) {
                val byteOffset = lba * SECTOR_SIZE
                val blockIdx = (byteOffset / blockSize).toInt()
                val innerOff = (byteOffset % blockSize).toInt()
                val block = readBlock(blockIdx) ?: return null
                if (innerOff + SECTOR_SIZE <= block.size) {
                    return block.copyOfRange(innerOff, innerOff + SECTOR_SIZE)
                }
                return null
            }
            return readBlock(lba.toInt())
        }

        private fun readBlock(blockIdx: Int): ByteArray? {
            if (blockIdx < 0 || blockIdx + 1 >= indexTable.size) return null
            val raw = indexTable[blockIdx]
            val nextRaw = indexTable[blockIdx + 1]
            val uncompressed = (raw and 0x80000000L) != 0L
            val offset = (raw and 0x7FFFFFFFL) shl align
            val nextOffset = (nextRaw and 0x7FFFFFFFL) shl align
            val compLen = (nextOffset - offset).toInt()
            if (offset < 0L || offset >= fileLength || compLen <= 0 || compLen > 4 * 1024 * 1024) return null

            val readLen = compLen.coerceAtMost((fileLength - offset).toInt())
            val src = readBytesAt(ch, offset, readLen) ?: return null
            if (uncompressed) {
                return if (src.size >= blockSize) src.copyOf(blockSize) else src.copyOf(blockSize)
            }
            return try {
                inflater.reset()
                inflater.setInput(src)
                val out = ByteArray(blockSize)
                var total = 0
                while (total < blockSize && !inflater.finished()) {
                    val n = inflater.inflate(out, total, blockSize - total)
                    if (n == 0) {
                        if (inflater.needsInput() || inflater.needsDictionary()) break
                    } else {
                        total += n
                    }
                }
                if (total > 0) out else null
            } catch (_: Exception) {
                null
            }
        }

        override fun close() {
            inflater.end()
        }

        companion object {
            fun open(ch: FileChannel, fileLength: Long): CsoSectorReader? {
                if (fileLength < 32L) return null
                val hdr = readBytesAt(ch, 0L, 24) ?: return null
                if (ascii(hdr, 0, 4) != "CISO") return null
                val totalBytes = readLeInt64(hdr, 8)
                val blockSize = readLeUInt32(hdr, 16).toInt()
                val align = hdr[21].toInt() and 0xFF
                if (blockSize < 2048 || blockSize > 65536 || totalBytes <= 0L) return null
                val totalBlocks = (totalBytes / blockSize).toInt()
                val tableEntries = totalBlocks + 1
                if (tableEntries <= 1 || tableEntries > 1_300_000) return null
                val tableBytesLen = tableEntries * 4
                if (24L + tableBytesLen > fileLength) return null
                val rawTable = readBytesAt(ch, 24L, tableBytesLen) ?: return null
                val bb = ByteBuffer.wrap(rawTable).order(ByteOrder.LITTLE_ENDIAN)
                val table = LongArray(tableEntries) { bb.int.toLong() and 0xFFFFFFFFL }
                return CsoSectorReader(ch, fileLength, blockSize, align, table)
            }
        }
    }

    private fun readBytesAt(ch: FileChannel, offset: Long, len: Int): ByteArray? {
        if (offset < 0L || len <= 0) return null
        return try {
            val buf = ByteBuffer.allocate(len)
            var total = 0
            while (total < len) {
                val n = ch.read(buf, offset + total)
                if (n <= 0) break
                total += n
            }
            if (total == 0) null
            else if (total == len) buf.array()
            else buf.array().copyOf(total)
        } catch (_: Exception) {
            null
        }
    }

    private fun readLeUInt16(b: ByteArray, off: Int): Int {
        return (b[off].toInt() and 0xFF) or ((b[off + 1].toInt() and 0xFF) shl 8)
    }

    private fun readLeUInt32(b: ByteArray, off: Int): Long {
        return (b[off].toLong() and 0xFFL) or
            ((b[off + 1].toLong() and 0xFFL) shl 8) or
            ((b[off + 2].toLong() and 0xFFL) shl 16) or
            ((b[off + 3].toLong() and 0xFFL) shl 24)
    }

    private fun readLeInt64(b: ByteArray, off: Int): Long {
        var v = 0L
        for (i in 0 until 8) {
            v = v or ((b[off + i].toLong() and 0xFFL) shl (i * 8))
        }
        return v
    }

    private fun ascii(b: ByteArray, off: Int, len: Int): String {
        val end = (off + len).coerceAtMost(b.size)
        return String(b, off, (end - off).coerceAtLeast(0), Charsets.ISO_8859_1)
    }

    private fun readCString(b: ByteArray, off: Int): String {
        var end = off
        while (end < b.size && b[end] != 0.toByte()) end++
        return String(b, off, end - off, Charsets.UTF_8)
    }
}
