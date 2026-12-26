package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.repository.HabitoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitoViewModel(application: Application) :
    AndroidViewModel(application) {

    private val banco = AppDatabase.getDatabase(application)
    private val repository = HabitoRepository(banco)

    // Lista de hábitos observada pela interface
    val habitos = repository.listar().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Estado das operações
    private val _ocupado = MutableStateFlow(false)
    val ocupado = _ocupado.asStateFlow()

    // Mensagens de erro
    private val _erro = MutableStateFlow<String?>(null)
    val erro = _erro.asStateFlow()

    // Cadastrar hábito
    fun criar(
        habito: Habito,
        dias: List<Int>,
        aoConcluir: () -> Unit = {}
    ) {
        executar(aoConcluir) {
            repository.criar(habito, dias)
        }
    }

    // Atualizar hábito
    fun atualizar(
        habito: Habito,
        dias: List<Int>,
        aoConcluir: () -> Unit = {}
    ) {
        executar(aoConcluir) {
            repository.atualizar(habito, dias)
        }
    }

    // Excluir hábito
    fun excluir(
        habito: Habito,
        aoConcluir: () -> Unit = {}
    ) {
        executar(aoConcluir) {
            repository.excluir(habito)
        }
    }

    // Consultar os dias relacionados ao hábito
    suspend fun listarDias(idHabito: Long): List<Int> {
        return repository.listarDias(idHabito).map {
            it.diaSemana
        }
    }

    // Limpar mensagem de erro
    fun limparErro() {
        _erro.value = null
    }

    // Executar operações de forma assíncrona
    private fun executar(
        aoConcluir: () -> Unit,
        acao: suspend () -> Unit
    ) {

        if (_ocupado.value) return

        _ocupado.value = true
        _erro.value = null

        viewModelScope.launch {

            try {
                acao()
                aoConcluir()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _erro.value = e.message
                    ?: "Ocorreu um erro inesperado."

            } finally {
                _ocupado.value = false
            }
        }
    }
}