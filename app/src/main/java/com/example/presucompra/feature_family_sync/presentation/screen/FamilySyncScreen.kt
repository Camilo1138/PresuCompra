package com.example.presucompra.feature_family_sync.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.presucompra.feature_family_sync.presentation.viewmodel.FamilySyncViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilySyncScreen(
    viewModel: FamilySyncViewModel = hiltViewModel()
) {
    val familyLists by viewModel.familyLists.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listas Compartidas (Familia)") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(familyLists) { list ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(text = list.name, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Miembros: ${list.memberIds.size}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
