package com.liam.takeout.engine

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.File

class PartReaderTest {
    private val a = "A".repeat(1000)
    private val b = "B".repeat(3000)

    /** Tar a.txt + b.txt, cut the raw tar mid-b.txt, gzip each slice independently. */
    private fun parts(dir: File): List<File> {
        val bos = ByteArrayOutputStream()
        TarArchiveOutputStream(bos).use { t ->
            for ((n, c) in listOf("a.txt" to a, "b.txt" to b)) {
                t.putArchiveEntry(TarArchiveEntry(n).apply { size = c.length.toLong() })
                t.write(c.toByteArray()); t.closeArchiveEntry()
            }
        }
        val tar = bos.toByteArray()
        val cut = 512 + 1024 + 512 + 1000 // inside b.txt's data
        return listOf(0 until cut, cut until tar.size).mapIndexed { i, r ->
            File(dir, "part$i.tgz").also { f ->
                GzipCompressorOutputStream(f.outputStream()).use { it.write(tar, r.first, r.last + 1 - r.first) }
            }
        }
    }

    @Test fun reads_entries_in_order_across_parts(@TempDir dir: File) {
        val got = mutableListOf<Pair<String, String>>()
        readParts(parts(dir)) { path, _, s -> got += path to s.readBytes().decodeToString() }
        assertEquals(listOf("a.txt" to a, "b.txt" to b), got)
    }

    @Test fun signals_part_consumed_in_order(@TempDir dir: File) {
        val consumed = mutableListOf<String>()
        readParts(parts(dir), onPartConsumed = { consumed += it.name }) { _, _, s -> s.readBytes() }
        assertEquals(listOf("part0.tgz", "part1.tgz"), consumed)
    }
}
