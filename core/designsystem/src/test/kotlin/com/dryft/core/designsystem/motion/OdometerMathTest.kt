package com.dryft.core.designsystem.motion

import org.junit.Test
import kotlin.test.assertEquals

class OdometerMathTest {

    @Test fun `digitsOf splits most-significant-first`() {
        assertEquals(listOf(0), OdometerMath.digitsOf(0))
        assertEquals(listOf(7), OdometerMath.digitsOf(7))
        assertEquals(listOf(8, 6, 4, 0, 0), OdometerMath.digitsOf(86_400))
    }

    @Test fun `digitsOf left-pads to minDigits without truncating`() {
        assertEquals(listOf(0, 0, 5), OdometerMath.digitsOf(5, minDigits = 3))
        assertEquals(listOf(1, 2, 3, 4), OdometerMath.digitsOf(1234, minDigits = 2))
    }

    @Test fun `direction comes from the whole number, not the ones digit`() {
        // 319 -> 320: ones digit 9 -> 0 (drops), but the number rolls UP
        assertEquals(RollDirection.UP, OdometerMath.direction(319, 320))
        assertEquals(RollDirection.DOWN, OdometerMath.direction(320, 319))
        assertEquals(RollDirection.NONE, OdometerMath.direction(5, 5))
        assertEquals(RollDirection.UP, OdometerMath.direction(0, 86_400))
    }
}
