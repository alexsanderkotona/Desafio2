package br.unisanta.appfirebase

import android.content.Intent
import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.unisanta.appfirebase.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Inicializao Firebase Auth e o Firestore
        auth = Firebase.auth
        db = Firebase.firestore

        // Verifica se o usuário já está logado ao abrir o app
        if (auth.currentUser != null) {
            // Se sim, já tenta redirecioná-lo para a tela corretafetchProfileAndRedirect(auth.currentUser!!.uid)
        }

        // --- LÓGICA DE LOGIN ---
        binding.btnLogin.setOnClickListener {
            val email = binding.edtEmail.text.toString().trim()
            val senha = binding.edtSenha.text.toString().trim()

            if (email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Por favor, preencha e-mail e senha.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Tenta fazer o login com e-mail e senha
            auth.signInWithEmailAndPassword(email, senha)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // 3. Se o login for bem-sucedido, pega o UID do usuário
                        val user = auth.currentUser
                        if (user != null) {
                            // 4. Busca o perfil no Firestore e redireciona
                            fetchProfileAndRedirect(user.uid)
                        } else {
                            // Caso raro, mas seguro de tratar
                            Toast.makeText(this, "Não foi possível obter osdados do usuário.", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        // Se o login falhar (usuário não existe, senha errada, etc.)
                        val errorMessage = task.exception?.message ?: "Falha na autenticação."
                        Toast.makeText(this,"Login inválido: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                }
        }

        // --- LÓGICA DOS OUTROS BOTÕES ---
        binding.btnGoToCadastro.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }

        binding.btnClearFields.setOnClickListener {
            binding.edtEmail.text?.clear()
            binding.edtSenha.text?.clear()
            binding.root.requestFocus()
        }
    }

    fun <T> navigateTo(activityClass: Class<T>){
        val intent = Intent(this, activityClass)
        // Limpa a pilha para que o usuário não possa voltar para a tela de login
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent) // Fecha a LoginActivity
    }

    private fun fetchProfileAndRedirect(uid: String) {
        // Busca o documento do usuário na coleção "usuarios"
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    // Pega o valor do campo "perfil"
                    val perfil = document.getString("role")

                    Toast.makeText(this, "Login bem-sucedido! Perfil: $perfil", Toast.LENGTH_SHORT).show()

                    // Redireciona com base no perfil
                    when (perfil) {
                        "paciente" -> navigateTo(CadastroPacActivity::class.java)
                        "medico" -> navigateTo(UserListActivity::class.java)
                        else -> {
                            // Caso o perfil não esteja definido no banco de dados
                            Toast.makeText(this, "Perfil de usuário indefinido. Contate o suporte.", Toast.LENGTH_LONG).show()
                            auth.signOut() // Desloga para segurança
                        }
                    }} else {
                    // Se o usuário existe no Auth mas não no Firestore (caso de erro de cadastro)
                    Toast.makeText(this, "Dados do usuário não encontrados no banco de dados.", Toast.LENGTH_LONG).show()
                    auth.signOut() // Desloga para segurança}
                }
            }

    }
    }
