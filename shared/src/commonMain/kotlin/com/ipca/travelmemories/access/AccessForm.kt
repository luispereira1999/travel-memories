/**
 * Regras dos formulários de entrar, criar conta, recuperar o acesso, editar e apagar a conta.
 * As mensagens de cada caso estão no docs/design.md.
 *
 * @author Luís Pereira
 * @updatedAt 02-01-2027
 */
package com.ipca.travelmemories.access

/** Mínimo ao escolher uma palavra-passe. Ao entrar não se verifica, porque a conta pode ter regras mais antigas. */
const val MIN_PASSWORD_LENGTH = 8

enum class AccessForm(val fields: List<AccessField>) {
    SignIn(listOf(AccessField.Email, AccessField.Password)),
    SignUp(listOf(AccessField.Name, AccessField.Email, AccessField.Password)),
    Recover(listOf(AccessField.Email)),

    /** Mudar só o nome não pede a palavra-passe. */
    EditName(listOf(AccessField.Name)),
    EditAccount(listOf(AccessField.Name, AccessField.Email, AccessField.Password)),

    /** Enviar outra vez o link que confirma o email novo. */
    ResendEmailChange(listOf(AccessField.Email)),
    ChangePassword(listOf(AccessField.Password, AccessField.NewPassword)),
    DeleteAccount(listOf(AccessField.Password)),

    /** Quem entrou com Google não tem palavra-passe: confirma do lado do Google. */
    DeleteGoogleAccount(emptyList()),
}

enum class AccessField { Name, Email, Password, NewPassword }

/** O que está errado num campo. */
enum class AccessIssue {
    NameEmpty,
    EmailEmpty,
    EmailInvalid,
    EmailInUse,
    PasswordEmpty,
    PasswordShort,
    WrongCredentials,

    /** Com a sessão aberta só se escreve a palavra-passe, e a mensagem não fala do email. */
    WrongPassword,
}

/** Porque é que o pedido falhou. */
enum class AccessFailure { WrongCredentials, EmailInUse, Offline, Server, TooManyAttempts }

/**
 * O que está escrito no formulário. Não é uma "data class" para a palavra-passe nunca aparecer num
 * registo de erros. Os espaços à volta do nome e do email não contam.
 */
class AccessInput(name: String = "", email: String = "", val password: String = "", val newPassword: String = "") {
    val name = name.trim()
    val email = email.trim()
}

/**
 * Uma tentativa de enviar o formulário. Cada erro fica ligado ao texto que o causou: quando a pessoa
 * corrige o campo, o erro sai.
 */
class AccessAttempt(
    private val form: AccessForm,
    private val input: AccessInput,
    val failure: AccessFailure? = null,
) {
    private val issues: Map<AccessField, AccessIssue> = findIssues()

    /** Primeiro campo com erro, de cima para baixo. */
    val firstWrongField: AccessField? get() = form.fields.firstOrNull { it in issues }

    fun issueAt(field: AccessField, now: AccessInput): AccessIssue? {
        val issue = issues[field] ?: return null
        val unchanged = when (field) {
            AccessField.Name -> now.name == input.name
            AccessField.Email -> now.email == input.email
            AccessField.Password -> now.password == input.password &&
                (issue != AccessIssue.WrongCredentials || now.email == input.email)
            AccessField.NewPassword -> now.newPassword == input.newPassword
        }
        return issue.takeIf { unchanged }
    }

    private fun findIssues() = buildMap {
        form.fields.forEach { field ->
            val issue = when (field) {
                AccessField.Name -> AccessIssue.NameEmpty.takeIf { input.name.isEmpty() }
                AccessField.Email -> emailIssue()
                AccessField.Password -> passwordIssue()
                AccessField.NewPassword -> AccessIssue.PasswordShort.takeIf { input.newPassword.length < MIN_PASSWORD_LENGTH }
            }
            if (issue != null) put(field, issue)
        }
    }

    private fun emailIssue() = when {
        input.email.isEmpty() -> AccessIssue.EmailEmpty
        !looksLikeEmail(input.email) -> AccessIssue.EmailInvalid
        failure == AccessFailure.EmailInUse -> AccessIssue.EmailInUse
        else -> null
    }

    private fun passwordIssue() = when {
        form == AccessForm.SignUp && input.password.length < MIN_PASSWORD_LENGTH -> AccessIssue.PasswordShort
        input.password.isEmpty() -> AccessIssue.PasswordEmpty
        failure != AccessFailure.WrongCredentials -> null
        form == AccessForm.SignIn -> AccessIssue.WrongCredentials
        else -> AccessIssue.WrongPassword
    }
}

/** O que é preciso pedir ao editar a conta. Só mudar o email pede a palavra-passe, e com o Google ele não muda. */
fun editForm(account: Account, now: AccessInput): AccessForm =
    if (account.method == SignInMethod.Email && now.email != account.email) AccessForm.EditAccount else AccessForm.EditName

/** Apanha só os enganos óbvios. Se o email existe mesmo, só o servidor sabe. */
internal fun looksLikeEmail(text: String): Boolean {
    val parts = text.split('@')
    if (parts.size != 2 || text.any { it.isWhitespace() }) return false
    val (user, domain) = parts
    val labels = domain.split('.')
    return user.isNotEmpty() && labels.size > 1 && labels.none { it.isEmpty() }
}
