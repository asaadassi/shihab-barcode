package dev.fabik.bluetoothhid.shihab

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentNumberTest {
    @Test
    fun validNumbersPass() {
        assertTrue(StudentNumber.isValid("2000000000015"))
        assertTrue(StudentNumber.isValid("4006381333931"))
    }

    @Test
    fun wrongCheckDigitLengthOrCharactersFail() {
        assertFalse(StudentNumber.isValid("2000000000016"))
        assertFalse(StudentNumber.isValid("200000000001"))
        assertFalse(StudentNumber.isValid("20000000000155"))
        assertFalse(StudentNumber.isValid("200000000001٥"))
        assertFalse(StudentNumber.isValid("2000000000015\n"))
    }

    @Test
    fun cameraTakesNumbersAndThePairingCodeOnly() {
        assertTrue(StudentNumber.accepts("2000000000015"))
        assertTrue(StudentNumber.accepts(PcLink.PREFIX + "v=1&n=PC"))
        assertFalse(StudentNumber.accepts("https://example.com/2000000000015"))
        assertFalse(StudentNumber.accepts("WIFI:S:home;T:WPA;P:secret;;"))
        assertFalse(StudentNumber.accepts(null))
    }
}
