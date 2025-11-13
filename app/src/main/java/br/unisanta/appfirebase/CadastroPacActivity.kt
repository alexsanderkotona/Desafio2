package br.unisanta.appfirebase

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.unisanta.appfirebase.databinding.ActivityCadastroBinding
import br.unisanta.appfirebase.databinding.ActivityCadastropacBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore

class CadastroPacActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastropacBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore // Variável para o banco de dados Firestore

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityCadastropacBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Inicializa o Firebase Authentication e o Firestore
            auth = Firebase.auth
            db = FirebaseFirestore.getInstance()

            // Configura a Toolbar com o botão de voltar
            supportActionBar?.setDisplayHomeAsUpEnabled(true)

            binding.btnCadastroPac.setOnClickListener {
                val email = binding.edtEmailCadastro.text.toString().trim()
                val senha = binding.edtSenhaCadastro.text.toString().trim()
                val consulta = binding.edtDia.text.toString().trim()
                val nome = binding.edtNome.toString().trim()
                val role = "paciente"

                // Validações dos campos
                if (email.isEmpty() || senha.isEmpty()) {
                    Toast.makeText(this, "Por favor, preencha todos os campos.", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnClickListener
                }
                if (senha.length < 6) {
                    Toast.makeText(
                        this,
                        "A senha deve ter no mínimo 6 caracteres.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }


                // 1. Cria o usuário no Firebase Authentication
                auth.createUserWithEmailAndPassword(email, senha)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            // Se a criação no Auth deu certo, pega o ID do usuário
                            val userId = auth.currentUser?.uid

                            if (userId != null) {
                                // 2. Cria um mapa com os dados para salvar no Firestore
                                val userMap = hashMapOf(
                                    "uid" to userId,
                                    "email" to email,
                                    "nome" to nome,
                                    "role" to role,
                                    "consulta" to consulta
                                    // Você pode adicionar outros campos aqui se precisar
                                )

                                // 3. Salva os dados do usuário no Firestore
                                db.collection("usuarios").document(userId)
                                    .set(userMap)
                                    .addOnSuccessListener {
                                        // SUCESSO: Auth e Firestore concluídos
                                        Toast.makeText(
                                            this,
                                            "Cadastro realizado com sucesso!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .addOnFailureListener { e ->
                                        // Erro ao salvar no Firestore
                                        Toast.makeText(
                                            this,
                                            "Erro ao salvar dados: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            } else {
                                // Caso raro onde o usuário é nulo mesmo com sucesso
                                Toast.makeText(
                                    this,
                                    "Erro ao obter ID do usuário.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } else {
                            // Se o cadastro no Auth falhar, mostra a mensagem de erro específica
                            val errorMessage = task.exception?.message ?: "Falha no cadastro."
                            Toast.makeText(this, "Erro: $errorMessage", Toast.LENGTH_LONG).show()
                        }
                    }

            }
        }

}
