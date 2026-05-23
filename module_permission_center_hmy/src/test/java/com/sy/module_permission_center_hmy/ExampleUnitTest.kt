package com.sy.module_permission_center_hmy

import org.junit.Test

import org.junit.Assert.*
import java.io.File

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun reNameFile() {
        val files = File("C:\\Users\\86157\\Downloads\\test")
        files?.listFiles()?.forEachIndexed { index, file ->
            val newFile = File(file.parent, "module_permission_${file.name}")
            file.renameTo(newFile)
            println("新文件名：${newFile.absolutePath}")
        }
    }
}