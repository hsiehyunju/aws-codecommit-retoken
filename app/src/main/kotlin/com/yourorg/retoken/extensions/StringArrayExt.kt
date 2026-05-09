package com.yourorg.retoken.extensions

/**
 * Converts an array of command-line arguments into a mutable key-value map.
 *
 * The array must contain arguments in pairs, where each key starts with `--`
 * followed by its value, for example: `--profile default`.
 *
 * @return a map containing argument names without the `--` prefix as keys.
 * @throws IllegalArgumentException if an argument key is invalid or a value is missing.
 */
fun Array<String>.toMap(): Map<String, String> {
    val result = mutableMapOf<String, String>()
    var index = 0

    while (index < this.size) {
        val keyName = this[index]
        if (keyName.startsWith("--").not()) {
            throw IllegalArgumentException("Unexpected argument: $keyName")
        }

        val value = this.getOrNull(index + 1)
        if (value == null || value.startsWith("--")) {
            throw IllegalArgumentException("Missing value for $keyName")
        }

        result[keyName.removePrefix("--")] = value
        index += 2
    }
    return result.toMap()
}
