package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class HayalComponentsNativePathTest {

    private fun createFakeApk(dir: File, name: String, abis: List<String>): File {
        val apk = File(dir, name)
        ZipOutputStream(apk.outputStream()).use { zip ->
            for (abi in abis) {
                zip.putNextEntry(ZipEntry("lib/$abi/libjnidispatch.so"))
                zip.write(byteArrayOf(0x7F, 'E'.code.toByte(), 'L'.code.toByte(), 'F'.code.toByte()))
                zip.closeEntry()
            }
        }
        return apk
    }

    @Test
    fun includesUncompressedApkAbiMatchingProcessBitnessWhenNativeDirIsEmpty() {
        val tempDir = java.nio.file.Files.createTempDirectory("hayal_native_test_").toFile()
        try {
            val apk = createFakeApk(tempDir, "speech.apk", listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64"))

            val x86Path = HayalComponents.buildNativeLibrarySearchPath(
                sourceDir = apk.absolutePath,
                splitSourceDirs = null,
                nativeLibraryDir = "",
                supportedAbis = arrayOf("x86_64", "x86"),
                is64Bit = false
            )
            assertEquals("${apk.absolutePath}!/lib/x86", x86Path)

            val x8664Path = HayalComponents.buildNativeLibrarySearchPath(
                sourceDir = apk.absolutePath,
                splitSourceDirs = null,
                nativeLibraryDir = null,
                supportedAbis = arrayOf("x86_64", "x86"),
                is64Bit = true
            )
            assertEquals("${apk.absolutePath}!/lib/x86_64", x8664Path)

            val arm64Path = HayalComponents.buildNativeLibrarySearchPath(
                sourceDir = apk.absolutePath,
                splitSourceDirs = null,
                nativeLibraryDir = "/data/app/speech/lib/arm64",
                supportedAbis = arrayOf("arm64-v8a", "armeabi-v7a"),
                is64Bit = true
            )
            assertEquals(
                "/data/app/speech/lib/arm64${File.pathSeparator}${apk.absolutePath}!/lib/arm64-v8a",
                arm64Path
            )

            val arm32Path = HayalComponents.buildNativeLibrarySearchPath(
                sourceDir = apk.absolutePath,
                splitSourceDirs = null,
                nativeLibraryDir = "",
                supportedAbis = arrayOf("arm64-v8a", "armeabi-v7a"),
                is64Bit = false
            )
            assertEquals("${apk.absolutePath}!/lib/armeabi-v7a", arm32Path)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun includesSplitApksAndSkipsMissingAbis() {
        val tempDir = java.nio.file.Files.createTempDirectory("hayal_split_test_").toFile()
        try {
            val baseApk = createFakeApk(tempDir, "base.apk", emptyList())
            val splitAbiApk = createFakeApk(tempDir, "split_x86.apk", listOf("x86"))

            val path = HayalComponents.buildNativeLibrarySearchPath(
                sourceDir = baseApk.absolutePath,
                splitSourceDirs = arrayOf(splitAbiApk.absolutePath),
                nativeLibraryDir = "",
                supportedAbis = arrayOf("x86"),
                is64Bit = false
            )
            assertEquals("${splitAbiApk.absolutePath}!/lib/x86", path)
            assertFalse(path.contains("base.apk"))

            val missingAbiPath = HayalComponents.buildNativeLibrarySearchPath(
                sourceDir = baseApk.absolutePath,
                splitSourceDirs = arrayOf(splitAbiApk.absolutePath),
                nativeLibraryDir = "/legacy/lib",
                supportedAbis = arrayOf("arm64-v8a"),
                is64Bit = true
            )
            assertEquals("/legacy/lib", missingAbiPath)
            assertTrue(missingAbiPath.isNotBlank())
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
