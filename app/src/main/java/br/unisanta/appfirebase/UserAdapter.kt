package br.unisanta.appfirebase

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * MUDANÇA 1: O construtor do Adapter agora recebe DOIS parâmetros de função.
 * "onItemClicked": para o clique no item inteiro (usaremos para deletar).
 * "onEditClicked": uma NOVA função para o clique no ícone de edição (para atualizar a senha).
 */
class UserAdapter(
    private val userList: List<User>,
    private val onItemClicked: (User) -> Unit,
    private val onEditClicked: (User) -> Unit // NOVA FUNÇÃO DE CLIQUE
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    /**
     * ViewHolder: Representa uma única linha (item) na lista.
     * MUDANÇA: Agora ele também guarda a referência para o novo ícone de edição.
     * Você precisará adicionar um ImageView com o id 'iv_edit_password' no seu layout 'item_user.xml'.
     */
    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emailTextView: TextView = itemView.findViewById(R.id.tv_user_nome)
        val uidTextView: TextView = itemView.findViewById(R.id.tv_user_consulta)
        // NOVA REFERÊNCIA: Aponta para o ícone de lápis no layout.
        val editIcon: ImageView = itemView.findViewById(R.id.iv_edit_password)
    }

    /**
     * Chamado quando o RecyclerView precisa de um novo ViewHolder (uma nova linha).
     * Ele infla o layout do item (item_user.xml).
     * Nenhuma mudança é necessária aqui.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    /**
     * Retorna o número total de itens na lista.
     * Nenhuma mudança é necessária aqui.
     */
    override fun getItemCount(): Int {
        return userList.size
    }

    /**
     * Chamado pelo RecyclerView para exibir os dados em uma posição específica.
     * Ele pega o usuário da lista na 'position' e preenche as Views do ViewHolder.
     */
    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        // Pega o usuário correspondente a esta posição na lista.
        val currentUser = userList[position]

        // Preenche os TextViews com os dados do usuário.
        holder.emailTextView.text = currentUser.email
        holder.uidTextView.text = currentUser.consulta

        /**
         * Listener de clique na view principal do item (para DELETAR).
         * 'holder.itemView' representa toda a área clicável da linha.
         * Quando o usuário clica nesta linha...
         */
        holder.itemView.setOnClickListener {
            // ...chamamos a função 'onItemClicked' que recebemos no construtor...
            onItemClicked(currentUser)
        }

        /**
         * NOVO LISTENER: Adicionamos um listener de clique APENAS no ícone de edição.
         * Quando o usuário clica neste ícone...
         */
        holder.editIcon.setOnClickListener {
            // ...chamamos a NOVA função 'onEditClicked' que recebemos no construtor...
            // ...e passamos o 'currentUser' para ela.
            onEditClicked(currentUser)
        }
    }
}