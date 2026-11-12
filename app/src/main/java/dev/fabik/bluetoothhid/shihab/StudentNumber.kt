package dev.fabik.bluetoothhid.shihab

/**
 * The Awqaf student number: 13 digits, the last one the EAN-13 check digit. It is printed as an EAN-13 barcode or as
 * a QR code holding the bare number (the sabr form and the student card), so a QR code is only taken when it holds a
 * valid number: any other QR code (a link, a Wi-Fi code) would otherwise be typed into the sabr form.
 */
object StudentNumber {
    fun isValid(s: String): Boolean {
        if (s.length != 13 || s.any { it !in '0'..'9' }) return false
        val sum = (0 until 12).sumOf { i -> (s[i] - '0') * if (i % 2 == 0) 1 else 3 }
        return (10 - sum % 10) % 10 == s[12] - '0'
    }

    /** With "student numbers only" on, what the camera passes on: a student number, or the PC pairing code. */
    fun accepts(value: String?): Boolean = value != null && (value.startsWith(PcLink.PREFIX) || isValid(value))
}
