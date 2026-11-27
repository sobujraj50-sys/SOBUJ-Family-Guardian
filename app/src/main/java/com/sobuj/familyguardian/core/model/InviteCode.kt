package com.sobuj.familyguardian.core.model

import java.security.SecureRandom
import java.util.Locale
import java.util.Random

/**
 * Invite codes: 8 characters from a 32-symbol alphabet without look-alikes (no 0/O, 1/I).
 * 32^8 ≈ 1.1 trillion combinations; codes also expire and work only once.
 * The alphabet must match the regex in firebase/database.rules.json.
 */
object InviteCode {
    const val LENGTH = 8
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val QR_PREFIX = "SFG1:"

    private val secureRandom = SecureRandom()

    fun generate(random: Random = secureRandom): String = buildString(LENGTH) {
        repeat(LENGTH) { append(ALPHABET[random.nextInt(ALPHABET.length)]) }
    }

    /** Uppercases and drops spaces, dashes and other separators the user may type. */
    fun normalize(input: String): String =
        input.uppercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    fun isValid(code: String): Boolean = code.length == LENGTH && code.all { it in ALPHABET }

    /** Groups the code for display, e.g. ABCD-2345. */
    fun format(code: String): String = code.chunked(4).joinToString("-")

    fun toQrPayload(code: String): String = QR_PREFIX + code

    /** Accepts our QR payload or a bare code. Returns null for anything else. */
    fun fromScannedText(text: String): String? {
        val trimmed = text.trim()
        val body = if (trimmed.startsWith(QR_PREFIX, ignoreCase = true)) {
            trimmed.substring(QR_PREFIX.length)
        } else {
            trimmed
        }
        return normalize(body).takeIf(::isValid)
    }
}
