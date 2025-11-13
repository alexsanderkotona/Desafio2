package br.unisanta.appfirebase

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog // Import necessário para o diálogo de confirmação
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import br.unisanta.appfirebase.databinding.ActivityUserListBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore


class UserListActivity : AppCompatActivity() {

    // Usa ViewBinding para acessar as views do XML de forma segura
    private lateinit var binding: ActivityUserListBinding
    // Instância do banco de dados Firestore
    private lateinit var db: FirebaseFirestore
    // Adapter que vai gerenciar a lista de usuários
    private lateinit var userAdapter: UserAdapter
    /**
     * NOVA MUDANÇA: A lista de usuários agora é uma "MutableList" (lista mutável).
     * Isso nos permite remover itens da lista localmente depois de deletá-los
     * do banco de dados, fazendo com que a UI (Interface de Usuário) seja atualizada instantaneamente.
     */
    private var userList = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Infla o layout usando ViewBinding
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configura a Toolbar
        setSupportActionBar(binding.toolbarUserList)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Inicializa o Firestore
        db = Firebase.firestore

        // Configura o RecyclerView
        setupRecyclerView()

        // Busca os usuários no banco de dados
        fetchUsers()


    }

    // Função para o botão de voltar na Toolbar funcionar
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun setupRecyclerView() {
        /**
         * MUDANÇA PRINCIPAL: Ao inicializar o UserAdapter, agora passamos DUAS funções de clique.
         * A primeira, 'onItemClicked', será para a exclusão.
         * A segunda, 'onEditClicked', será para a atualização de senha.
         */
        userAdapter = UserAdapter(
            userList,
            // Ação nº 1: Clique no item inteiro (para deletar)
            onItemClicked = { user ->
                showDeleteConfirmationDialog(user)
            },
            // Ação nº 2: Clique no ícone de edição (para atualizar a senha)
            onEditClicked = { user ->
                showUpdatePasswordDialog(user)
            }
        )

        binding.rvUsers.apply {
            // Define o layout manager que organiza os itens (verticalmente)
            layoutManager = LinearLayoutManager(this@UserListActivity)
            // Define o adapter
            adapter = userAdapter
            // Adiciona uma linha divisória entre os itens (opcional)
            addItemDecoration(
                DividerItemDecoration(
                    this@UserListActivity,
                    DividerItemDecoration.VERTICAL
                )
            )
        }
    }

    private fun fetchUsers() {
        // Mostra o ProgressBar enquanto busca os dados
        binding.progressBar.visibility = View.VISIBLE

        db.collection("usuarios")
            .get()
            .addOnSuccessListener { result ->
                // Esconde o ProgressBar
                binding.progressBar.visibility = View.GONE

                if (result.isEmpty) {
                    Toast.makeText(this, "Nenhum usuário encontrado.", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                // Limpa a lista local para evitar duplicatas ao recarregar
                userList.clear()
                // Adiciona todos os usuários convertidos à nossa lista mutável
                userList.addAll(result.toObjects(User::class.java))

                // Notifica o adapter que o conjunto de dados mudou completamente
                userAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                // Esconde o ProgressBar e mostra uma mensagem de erro
                binding.progressBar.visibility = View.GONE
                Toast.makeText(
                    this,
                    "Erro ao buscar usuários: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    /**
     * NOVA FUNÇÃO: Cria e exibe um diálogo de alerta para confirmar a exclusão.
     * Isto é uma boa prática para evitar que o usuário delete algo por engano.
     */
    private fun showDeleteConfirmationDialog(user: User) {
        val currentUser = Firebase.auth.currentUser
        var message =
            "Tem certeza de que deseja remover os dados de ${user.email} do banco de dados?"

        // Personaliza a mensagem se o usuário estiver tentando se auto-deletar
        if (currentUser != null && currentUser.uid == user.uid) {
            message =
                "Tem certeza de que deseja EXCLUIR PERMANENTEMENTE sua própria conta (${user.email})? Esta ação não pode ser desfeita."
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Exclusão")
            .setMessage(message)
            .setPositiveButton("Excluir") { _, _ ->
                // Se o usuário confirmar, chamamos a nova função que tenta deletar tudo.
                deleteUserCompletely(user)
            }
            // O botão "Cancelar" não precisa de ação, ele simplesmente fecha o diálogo.
            .setNegativeButton("Cancelar", null)
            .show() // Mostra o diálogo na tela.
    }

    /**
     * FUNÇÃO ATUALIZADA: Executa a exclusão no Firestore e TENTA excluir do Authentication.
     */
    private fun deleteUserCompletely(userToDelete: User) {
        // Validação de segurança: garante que o UID do usuário não está vazio.
        if (userToDelete.uid.isEmpty()) {
            Toast.makeText(
                this,
                "UID do usuário inválido. Não é possível excluir.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // --- PASSO 1: Excluir os dados do Cloud Firestore ---
        db.collection("usuarios").document(userToDelete.uid)
            .delete()
            .addOnSuccessListener {
                // Se a exclusão no banco de dados foi bem-sucedida:
                Toast.makeText(
                    this,
                    "Dados de '${userToDelete.email}' removidos do Firestore.",
                    Toast.LENGTH_SHORT
                ).show()

                // Remove o usuário da lista na tela para dar feedback visual imediato.
                val position = userList.indexOf(userToDelete)
                if (position != -1) {
                    userList.removeAt(position)
                    userAdapter.notifyItemRemoved(position)
                }

                // --- PASSO 2: Tentar excluir do Firebase Authentication ---
                val loggedInUser = Firebase.auth.currentUser
                // Esta verificação é a mais importante:
                // SÓ podemos deletar a conta de autenticação se o usuário a ser deletado
                // for o MESMO que está atualmente logado no app.
                if (loggedInUser != null && loggedInUser.uid == userToDelete.uid) {
                    loggedInUser.delete()
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                // Se a exclusão do Auth deu certo
                                Toast.makeText(
                                    this,
                                    "Conta de autenticação excluída com sucesso.",
                                    Toast.LENGTH_LONG
                                ).show()
                                // O usuário foi deletado, então o ideal é fechar esta tela
                                // ou levar para a tela de login.
                                finish()
                            } else {
                                // Se falhou (pode exigir login recente)
                                Toast.makeText(
                                    this,
                                    "Falha ao excluir a conta de autenticação: ${task.exception?.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }

            }
            .addOnFailureListener { e ->
                // Se houve um erro ao tentar deletar do banco de dados:
                Toast.makeText(
                    this,
                    "Erro ao excluir dados do Firestore: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    /**
     * NOVA FUNÇÃO: Mostra um diálogo para o usuário inserir uma nova senha.
     */
    private fun showUpdatePasswordDialog(userToUpdate: User) {
        val loggedInUser = Firebase.auth.currentUser

        // VERIFICAÇÃO DE SEGURANÇA: A API do Firebase só permite que um usuário
        // altere a PRÓPRIA senha. Se o admin logado tentar alterar a senha de outro
        // usuário, a operação falhará.
        if (loggedInUser == null || loggedInUser.uid != userToUpdate.uid) {
            Toast.makeText(this, "Operação não permitida. Você só pode alterar a sua própria senha.", Toast.LENGTH_LONG).show()
            return
        }

        // Cria um campo de texto (EditText) que será inserido no diálogo
        val passwordInput = EditText(this).apply {
            hint = "Digite a nova senha"
            // Define o tipo de input para que a senha não fique visível
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        AlertDialog.Builder(this)
            .setTitle("Atualizar Senha")
            .setMessage("Para o usuário: ${userToUpdate.email}")
            .setView(passwordInput) // Adiciona o campo de texto ao corpo do diálogo
            .setPositiveButton("Atualizar") { _, _ ->
                val newPassword = passwordInput.text.toString().trim()

                // Validação para garantir que a senha não está vazia e tem um tamanho mínimo
                if (newPassword.length < 6) {
                    Toast.makeText(this, "A senha deve ter no mínimo 6 caracteres.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Chama a função do Firebase Authentication para atualizar a senha
                loggedInUser.updatePassword(newPassword)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this, "Senha atualizada com sucesso!", Toast.LENGTH_SHORT).show()
                        } else {
                            // Um erro comum aqui é "This operation is sensitive and requires recent authentication".
                            // Isso significa que o usuário precisa ter feito login há pouco tempo.
                            Toast.makeText(this, "Falha ao atualizar senha: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}