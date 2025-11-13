package br.unisanta.appfirebase

/**
 * Data class para representar um usuário.
 * Os nomes das variáveis (uid, email) devem ser EXATAMENTE IGUAIS
 * aos nomes dos campos que você salvou no documento do Firestore.
 * Os valores padrão (ex: = "") são importantes para que o Firestore consiga
 * converter o documento em um objeto automaticamente.
 */
data class User(
    val uid: String = "",
    val email: String = "",
    val role: String = "",
    val consulta: String = "",
    val nome: String = ""
)