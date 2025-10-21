package App.GymRats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ---------------------------------------------------------------- //
// ViewModel para a TelaPrincipal (Atividades)
class AtividadeViewModel(application: Application) : AndroidViewModel(application) {

    // MODEL
    private val dao = AppDatabase.getDatabase(application).atividadeDao()

    // STATE
    val atividades: StateFlow<List<Atividade>> = dao.getTodasAtividades()
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Estado dos dialogs
    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _editState = MutableStateFlow(EditState())
    val editState: StateFlow<EditState> = _editState.asStateFlow()

    // Parte de "lógica de negócios"
    fun onShowAddDialog() {
        _showAddDialog.value = true
    }

    fun onDismissAddDialog() {
        _showAddDialog.value = false
    }

    fun onShowEditDialog(atividade: Atividade) {
        _editState.value = EditState(show = true, atividade = atividade)
    }

    fun onDismissEditDialog() {
        _editState.value = EditState(show = false)
    }

    fun addAtividade(titulo: String) {
        viewModelScope.launch {
            val novaAtividade = Atividade(titulo = titulo, autor = "Arthur Niwa", imagem = R.drawable.arthur)
            dao.insert(novaAtividade)
            _showAddDialog.value = false
        }
    }

    fun updateAtividade(atividade: Atividade) {
        viewModelScope.launch {
            dao.update(atividade)
            onDismissEditDialog()
        }
    }

    fun deleteAtividade(atividade: Atividade) {
        viewModelScope.launch {
            dao.delete(atividade)
        }
    }
}


// ---------------------------------------------------------------- //
// ViewModel para a TelaChat
class ChatViewModel(application: Application) : AndroidViewModel(application) {

    // MODEL
    private val dao = ChatDatabase.getDatabase(application).mensagemDao()

    // STATE
    val mensagens: StateFlow<List<MensagemChat>> = dao.getTodasMensagens()
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _textoInput = MutableStateFlow("")
    val textoInput: StateFlow<String> = _textoInput.asStateFlow()

    private val _editDialogState = MutableStateFlow(DialogState())
    val editDialogState: StateFlow<DialogState> = _editDialogState.asStateFlow()

    // Parte de "lógica do negócio"
    fun onTextInputChanged(novoTexto: String) {
        _textoInput.value = novoTexto
    }

    fun onShowEditDialog(mensagem: MensagemChat) {
        _editDialogState.value = DialogState(show = true, mensagem = mensagem)
    }

    fun onDismissDialog() {
        _editDialogState.value = DialogState(show = false)
    }

    fun sendMessage() {
        if (_textoInput.value.isNotBlank()) {
            val novaMensagem = MensagemChat(
                autor = "Eduardo Rech",
                texto = _textoInput.value
            )
            viewModelScope.launch {
                dao.insert(novaMensagem)
                _textoInput.value = ""
            }
        }
    }

    fun updateMessage(mensagem: MensagemChat) {
        viewModelScope.launch {
            dao.update(mensagem)
            onDismissDialog()
        }
    }

    fun deleteMessage(mensagem: MensagemChat) {
        viewModelScope.launch {
            dao.delete(mensagem)
            onDismissDialog()
        }
    }
}