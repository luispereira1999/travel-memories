/**
 * A conta de quem está a usar a app, como aparece no perfil.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

enum class SignInMethod { Email, Google }

data class Account(val name: String, val email: String, val method: SignInMethod) {

    /** Letra que faz de retrato. Com o Google, o nome pode vir vazio. */
    val initial: String get() = name.trim().ifEmpty { email.trim() }.take(1).uppercase()
}
