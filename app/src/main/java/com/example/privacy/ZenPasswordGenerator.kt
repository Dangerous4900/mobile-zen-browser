package com.example.privacy

import com.example.data.PasswordEntity
import java.security.SecureRandom

object ZenPasswordGenerator {

    private const val LOWER = "abcdefghijkmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#\$%^&*-_=+"

    private val random = SecureRandom()

    fun generate(
        length: Int = 18,
        includeUppercase: Boolean = true,
        includeDigits: Boolean = true,
        includeSymbols: Boolean = true
    ): String {
        val targetLength = length.coerceIn(8, 48)
        val pools = mutableListOf(LOWER)
        if (includeUppercase) pools.add(UPPER)
        if (includeDigits) pools.add(DIGITS)
        if (includeSymbols) pools.add(SYMBOLS)

        val combined = pools.joinToString("")
        val chars = CharArray(targetLength)

        // Guarantee at least one character from each enabled pool
        pools.forEachIndexed { idx, pool ->
            if (idx < targetLength) {
                chars[idx] = pool[random.nextInt(pool.length)]
            }
        }
        for (i in pools.size until targetLength) {
            chars[i] = combined[random.nextInt(combined.length)]
        }

        // Fisher-Yates shuffle
        for (i in chars.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }

    fun exportPasswordsAsCsv(passwords: List<PasswordEntity>): String {
        fun csvCell(value: String): String {
            val escaped = value.replace("\"", "\"\"")
            return if (escaped.contains(',') || escaped.contains('"') || escaped.contains('\n')) {
                "\"$escaped\""
            } else {
                escaped
            }
        }
        return buildString {
            appendLine("name,url,username,password")
            passwords.forEach { pw ->
                append(csvCell(pw.domain))
                append(',')
                append(csvCell(pw.url.ifBlank { "https://${pw.domain}" }))
                append(',')
                append(csvCell(pw.username))
                append(',')
                appendLine(csvCell(pw.password))
            }
        }
    }
}
