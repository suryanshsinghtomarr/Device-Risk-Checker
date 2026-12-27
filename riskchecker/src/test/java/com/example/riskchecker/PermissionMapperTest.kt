package com.example.riskchecker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionMapperTest {

    @Test
    fun testNormalize() {
        assertEquals("Camera", PermissionMapper.normalize("   Camera   "))
        assertEquals("Draw over other apps", PermissionMapper.normalize("  Draw   over   other  apps "))
    }

    @Test
    fun testTableMapping() {
        val input = listOf("Camera", "  microphone  ", "LOCATION")
        val result = PermissionMapper.parseInputLabels(input)

        assertEquals(3, result.targets.size)
        assertTrue(result.unknownLabels.isEmpty())

        assertEquals("Camera", result.targets[0].displayLabel)
        assertEquals(listOf("android.permission.CAMERA"), result.targets[0].permissions)

        assertEquals("Microphone", result.targets[1].displayLabel)
        assertEquals(listOf("android.permission.RECORD_AUDIO"), result.targets[1].permissions)

        assertEquals("Location", result.targets[2].displayLabel)
        assertEquals(
            listOf("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"),
            result.targets[2].permissions
        )
    }

    @Test
    fun testFullPermissionNameWithDot() {
        val input = listOf("android.permission.camera", "com.custom.MY_PERMISSION")
        val result = PermissionMapper.parseInputLabels(input)

        assertEquals(2, result.targets.size)
        assertTrue(result.unknownLabels.isEmpty())

        assertEquals("android.permission.CAMERA", result.targets[0].displayLabel)
        assertEquals(listOf("android.permission.CAMERA"), result.targets[0].permissions)

        assertEquals("com.custom.MY_PERMISSION", result.targets[1].displayLabel)
        assertEquals(listOf("com.custom.MY_PERMISSION"), result.targets[1].permissions)
    }

    @Test
    fun testUnknownLabels() {
        val input = listOf("Bluetooth", "  storage  ", "Camera")
        val result = PermissionMapper.parseInputLabels(input)

        assertEquals(1, result.targets.size)
        assertEquals("Camera", result.targets[0].displayLabel)

        assertEquals(listOf("Bluetooth", "storage"), result.unknownLabels)
    }

    @Test
    fun testDuplicatesAndBlankEntries() {
        val input = listOf("Camera", "camera", "   ", "  CAMERA  ", "")
        val result = PermissionMapper.parseInputLabels(input)

        assertEquals(1, result.targets.size)
        assertEquals("Camera", result.targets[0].displayLabel)
        assertTrue(result.unknownLabels.isEmpty())
    }
}
