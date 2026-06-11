package com.empresa.listatarefas.interfaces

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.empresa.listatarefas.model.Contact
import com.empresa.listatarefas.repository.ContactRepository
import kotlinx.coroutines.launch

@Composable
fun PhonebookScreen(repository: ContactRepository) {

    // Guarda o texto digitado no campo Nome
    var name by remember { mutableStateOf(value = "") }

    // Guarda o texto digitado no campo Telefone
    var phone by remember { mutableStateOf(value = "") }

    // Necessário para executar funções suspend
    val coroutineScope = rememberCoroutineScope()

    /**
     * Carrega a lista de contatos do DataStore e
     * faz com que a tela seja atualizada automaticamente
     * sempre que essa lista mudar.
     */
    val contacts by repository
        .getContacts()
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )
    /** Desenha a tela principal da Agenda Telefônica. */

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Agenda Telefônica",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))
        // Campo Nome
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nome") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))
        // Campo Telefone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Telefone") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botão Salvar
        Button(
            onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {

                    coroutineScope.launch {

                        // Salva dados do contato
                        repository.addContact(
                            name = name,
                            phone = phone
                        )

                        // Limpa os campos
                        name = ""
                        phone = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Adicionar Contato")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Contatos Salvos",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        if(contacts.isEmpty()){
            Text("Nenhum contato cadastrado")
        }else{
            // Classifica os contatos existentes por nome
            // Salva em sortedContacts
            val sortedContacts = contacts.sortedBy { it.name }

            // lISTA OS CONTATOS existentes
            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(sortedContacts){ contact ->
                    // para cada contato da lista cria uma linha na tela
                    Row(
                        modifier=Modifier.fillMaxWidth().padding(8.dp)
                    ){
                        Text(
                            text="${contact.name} - ${contact.phone}",
                            style=MaterialTheme.typography.bodyLarge
                        )
                    }
                    // Desenha uma linha horizontal
                    HorizontalDivider()
                }
            }
        }
    }
}
