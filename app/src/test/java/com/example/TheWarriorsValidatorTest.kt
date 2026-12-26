package com.example

import com.example.data.TheWarriorsCheck
import com.example.data.TheWarriorsValidator
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.Deflater

class TheWarriorsValidatorTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun acceptsValidUlus10213IsoEvenWithRandomName() {
        val iso = buildSyntheticIso("ULUS-10213|0818000000000000|0001|G", "ULUS-10213", "The Warriors")
        val f = tmp.newFile("renamed_game.iso")
        f.writeBytes(iso)

        val res = TheWarriorsValidator.validateFile(f, f.name)
        assertTrue("Expected Valid but got $res", res is TheWarriorsCheck.Valid)
    }

    @Test
    fun acceptsValidUles00483Iso() {
        val iso = buildSyntheticIso("ULES-00483|0000000000000000|0001|G", "ULES-00483", "The Warriors")
        val f = tmp.newFile("eu_copy.iso")
        f.writeBytes(iso)

        val res = TheWarriorsValidator.validateFile(f, f.name)
        assertTrue("Expected Valid but got $res", res is TheWarriorsCheck.Valid)
    }

    @Test
    fun blocksOtherGameIsoEvenIfRenamedToTheWarriors() {
        val iso = buildSyntheticIso("ULUS-10380|0000000000000000|0001|G", "ULUS-10380", "LEGO Batman: The Videogame")
        val f = tmp.newFile("The_Warriors.iso")
        f.writeBytes(iso)

        val res = TheWarriorsValidator.validateFile(f, f.name)
        assertTrue("Expected Rejected but got $res", res is TheWarriorsCheck.Rejected)
    }

    @Test
    fun blocksOtherWarriorsFranchiseTitles() {
        val dynasty = buildSyntheticIso("ULUS-10004|0000000000000000|0001|G", "ULUS-10004", "Dynasty Warriors")
        val f1 = tmp.newFile("dynasty.iso")
        f1.writeBytes(dynasty)
        assertTrue(TheWarriorsValidator.validateFile(f1, f1.name) is TheWarriorsCheck.Rejected)

        val orochi = buildSyntheticIso("ULUS-10340|0000000000000000|0001|G", "ULUS-10340", "Warriors Orochi")
        val f2 = tmp.newFile("orochi.iso")
        f2.writeBytes(orochi)
        assertTrue(TheWarriorsValidator.validateFile(f2, f2.name) is TheWarriorsCheck.Rejected)

        val samurai = buildSyntheticIso("ULES-00999|0000000000000000|0001|G", "ULES-00999", "The Warriors of Samurai")
        val f3 = tmp.newFile("samurai.iso")
        f3.writeBytes(samurai)
        assertTrue(TheWarriorsValidator.validateFile(f3, f3.name) is TheWarriorsCheck.Rejected)
    }

    @Test
    fun acceptsValidCompressedCsoAndBlocksOtherCso() {
        val goodIso = buildSyntheticIso("ULUS-10213|0818000000000000|0001|G", "ULUS-10213", "The Warriors")
        val goodCso = tmp.newFile("good.cso")
        goodCso.writeBytes(compressToCso(goodIso))
        assertTrue(TheWarriorsValidator.validateFile(goodCso, goodCso.name) is TheWarriorsCheck.Valid)

        val badIso = buildSyntheticIso("ULUS-10565|0000000000000000|0001|G", "ULUS-10565", "God of War: Ghost of Sparta")
        val badCso = tmp.newFile("The_Warriors.cso")
        badCso.writeBytes(compressToCso(badIso))
        assertTrue(TheWarriorsValidator.validateFile(badCso, badCso.name) is TheWarriorsCheck.Rejected)
    }

    @Test
    fun validatesPbpParamSfo() {
        val goodPbp = tmp.newFile("eboot_good.pbp")
        goodPbp.writeBytes(buildSyntheticPbp("ULUS10213", "The Warriors"))
        assertTrue(TheWarriorsValidator.validateFile(goodPbp, goodPbp.name) is TheWarriorsCheck.Valid)

        val badPbp = tmp.newFile("The_Warriors.pbp")
        badPbp.writeBytes(buildSyntheticPbp("ULUS10160", "Grand Theft Auto: Vice City Stories"))
        assertTrue(TheWarriorsValidator.validateFile(badPbp, badPbp.name) is TheWarriorsCheck.Rejected)
    }

    @Test
    fun blocksRandomNonPspFile() {
        val junk = tmp.newFile("The_Warriors.iso")
        junk.writeBytes(ByteArray(4096) { 0x42 })
        assertTrue(TheWarriorsValidator.validateFile(junk, junk.name) is TheWarriorsCheck.Rejected)
    }

    private fun buildSyntheticIso(umdData: String, discId: String, title: String): ByteArray {
        val sectorSize = 2048
        val totalSectors = 21
        val disc = ByteArray(totalSectors * sectorSize)

        val pvd = 16 * sectorSize
        disc[pvd] = 1
        "CD001".toByteArray(Charsets.ISO_8859_1).copyInto(disc, pvd + 1)
        putLe32(disc, pvd + 158, 17)
        putLe32(disc, pvd + 166, sectorSize)

        var pos = 17 * sectorSize
        val umdBytes = umdData.toByteArray(Charsets.ISO_8859_1)
        pos += writeDirRecord(disc, pos, "UMD_DATA.BIN;1", 18, umdBytes.size, false)
        writeDirRecord(disc, pos, "PSP_GAME", 19, sectorSize, true)

        umdBytes.copyInto(disc, 18 * sectorSize)

        val sfo = buildParamSfo(discId, title)
        writeDirRecord(disc, 19 * sectorSize, "PARAM.SFO;1", 20, sfo.size, false)
        sfo.copyInto(disc, 20 * sectorSize)
        return disc
    }

    private fun writeDirRecord(buf: ByteArray, off: Int, name: String, lba: Int, size: Int, isDir: Boolean): Int {
        val nameBytes = name.toByteArray(Charsets.ISO_8859_1)
        var recLen = 33 + nameBytes.size
        if (recLen % 2 != 0) recLen++
        buf[off] = recLen.toByte()
        putLe32(buf, off + 2, lba)
        putLe32(buf, off + 10, size)
        buf[off + 25] = if (isDir) 0x02 else 0x00
        buf[off + 32] = nameBytes.size.toByte()
        nameBytes.copyInto(buf, off + 33)
        return recLen
    }

    private fun buildParamSfo(discId: String, title: String): ByteArray {
        val keys = "DISC_ID\u0000TITLE\u0000".toByteArray(Charsets.UTF_8)
        val idBytes = (discId + "\u0000").toByteArray(Charsets.UTF_8)
        val titleBytes = (title + "\u0000").toByteArray(Charsets.UTF_8)
        val keyStart = 20 + 2 * 16
        val dataStart = keyStart + keys.size
        val out = ByteArray(dataStart + idBytes.size + titleBytes.size)
        out[0] = 0
        out[1] = 'P'.code.toByte()
        out[2] = 'S'.code.toByte()
        out[3] = 'F'.code.toByte()
        putLe32(out, 8, keyStart)
        putLe32(out, 12, dataStart)
        putLe32(out, 16, 2)

        putLe16(out, 20, 0)
        putLe32(out, 24, idBytes.size)
        putLe32(out, 28, idBytes.size)
        putLe32(out, 32, 0)

        putLe16(out, 36, 8)
        putLe32(out, 40, titleBytes.size)
        putLe32(out, 44, titleBytes.size)
        putLe32(out, 48, idBytes.size)

        keys.copyInto(out, keyStart)
        idBytes.copyInto(out, dataStart)
        titleBytes.copyInto(out, dataStart + idBytes.size)
        return out
    }

    private fun buildSyntheticPbp(discId: String, title: String): ByteArray {
        val sfo = buildParamSfo(discId, title)
        val out = ByteArray(40 + sfo.size)
        out[0] = 0
        out[1] = 'P'.code.toByte()
        out[2] = 'B'.code.toByte()
        out[3] = 'P'.code.toByte()
        putLe32(out, 8, 40)
        putLe32(out, 12, 40 + sfo.size)
        sfo.copyInto(out, 40)
        return out
    }

    private fun compressToCso(iso: ByteArray): ByteArray {
        val blockSize = 2048
        val totalBlocks = iso.size / blockSize
        val index = IntArray(totalBlocks + 1)
        val dataOut = ByteArrayOutputStream()
        val dataBase = 24 + (totalBlocks + 1) * 4
        val deflater = Deflater(Deflater.DEFAULT_COMPRESSION, true)
        val tmpBuf = ByteArray(blockSize * 2)

        for (i in 0 until totalBlocks) {
            index[i] = dataBase + dataOut.size()
            deflater.reset()
            deflater.setInput(iso, i * blockSize, blockSize)
            deflater.finish()
            while (!deflater.finished()) {
                val n = deflater.deflate(tmpBuf)
                if (n > 0) dataOut.write(tmpBuf, 0, n)
            }
        }
        deflater.end()
        index[totalBlocks] = dataBase + dataOut.size()

        val payload = dataOut.toByteArray()
        val out = ByteArray(dataBase + payload.size)
        "CISO".toByteArray(Charsets.ISO_8859_1).copyInto(out, 0)
        putLe32(out, 4, 24)
        putLe64(out, 8, iso.size.toLong())
        putLe32(out, 16, blockSize)
        out[20] = 1
        out[21] = 0
        val bb = ByteBuffer.wrap(out, 24, (totalBlocks + 1) * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (idx in index) bb.putInt(idx)
        payload.copyInto(out, dataBase)
        return out
    }

    private fun putLe16(b: ByteArray, off: Int, v: Int) {
        b[off] = (v and 0xFF).toByte()
        b[off + 1] = ((v ushr 8) and 0xFF).toByte()
    }

    private fun putLe32(b: ByteArray, off: Int, v: Int) {
        b[off] = (v and 0xFF).toByte()
        b[off + 1] = ((v ushr 8) and 0xFF).toByte()
        b[off + 2] = ((v ushr 16) and 0xFF).toByte()
        b[off + 3] = ((v ushr 24) and 0xFF).toByte()
    }

    private fun putLe64(b: ByteArray, off: Int, v: Long) {
        for (i in 0 until 8) {
            b[off + i] = ((v ushr (i * 8)) and 0xFFL).toByte()
        }
    }
}
