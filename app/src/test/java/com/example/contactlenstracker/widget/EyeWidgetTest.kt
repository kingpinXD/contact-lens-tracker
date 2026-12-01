package com.example.contactlenstracker.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.contactlenstracker.data.Eye
import org.junit.Assert.assertEquals
import org.junit.Test

class EyeWidgetTest {

    @Test
    fun `short wide widget - eyes fill the height`() {
        assertEquals(DpSize(75.dp, 100.dp), eyeSize(DpSize(300.dp, 100.dp)))
    }

    @Test
    fun `tall narrow widget - two eyes and the gap fill the width`() {
        assertEquals(DpSize(48.dp, 64.dp), eyeSize(DpSize(100.dp, 300.dp)))
    }

    @Test
    fun `description names the eye and its day`() {
        assertEquals("Left lens, day 3", eyeDescription(Eye.LEFT, 3))
        assertEquals("Right lens, nothing logged", eyeDescription(Eye.RIGHT, null))
    }
}
