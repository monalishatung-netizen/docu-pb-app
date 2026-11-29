package com.universalconverter.core.archive

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ArchiveEngine {
    fun zip(files: List<File>, output: File) {
        require(files.isNotEmpty()) { "Select at least one file" }
        ZipOutputStream(FileOutputStream(output)).use { zip ->
            files.forEach { file ->
                require(file.isFile) { "Only regular files are supported in this batch" }
                zip.putNextEntry(ZipEntry(file.name))
                FileInputStream(file).use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    fun unzip(input: File, destination: File): List<File> {
        destination.mkdirs()
        val root = destination.canonicalFile
        val extracted = mutableListOf<File>()
        ZipInputStream(FileInputStream(input)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val out = File(root, entry.name).canonicalFile
                require(out.path.startsWith(root.path + File.separator) || out == root) { "Unsafe ZIP path rejected" }
                if (entry.isDirectory) out.mkdirs() else {
                    out.parentFile?.mkdirs()
                    FileOutputStream(out).use { zip.copyTo(it) }
                    extracted += out
                }
                zip.closeEntry()
            }
        }
        return extracted
    }
}
