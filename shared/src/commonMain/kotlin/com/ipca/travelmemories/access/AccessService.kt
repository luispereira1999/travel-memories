/**
 * Pedidos de acesso à conta. É aqui que o Firebase se vai ligar.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

/** Cada pedido devolve o que falhou, ou `null` se correu bem. */
interface AccessService {
    suspend fun signIn(email: String, password: String): AccessFailure?

    suspend fun signUp(name: String, email: String, password: String): AccessFailure?

    /** Se não houver conta com este email, responde como se tivesse corrido bem. */
    suspend fun sendRecovery(email: String): AccessFailure?

    /**
     * Apaga a conta e tudo o que está na internet: textos, despesas e a cópia no Drive. Só responde que correu bem
     * quando já não resta nada. Sem palavra-passe, a pessoa confirma com o Google.
     */
    suspend fun deleteAccount(password: String?): AccessFailure?
}
