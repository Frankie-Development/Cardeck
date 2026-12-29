package com.hectorzaga.tarjeterodigital.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hectorzaga.tarjeterodigital.data.BusinessCardEntity
import com.hectorzaga.tarjeterodigital.data.CardGroupEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCardDialog(
    card: BusinessCardEntity,
    groups: List<CardGroupEntity>,
    onDismiss: () -> Unit,
    onSave: (BusinessCardEntity) -> Unit
) {
    var fullName by remember(card) { mutableStateOf(card.fullName) }
    var jobTitle by remember(card) { mutableStateOf(card.jobTitle) }
    var company by remember(card) { mutableStateOf(card.company) }
    var phonesText by remember(card) { mutableStateOf(card.phones.joinToString("\n")) }
    var emailsText by remember(card) { mutableStateOf(card.emails.joinToString("\n")) }
    var websitesText by remember(card) { mutableStateOf(card.websites.joinToString("\n")) }
    var socialsText by remember(card) { mutableStateOf(card.socials.joinToString("\n")) }
    var address by remember(card) { mutableStateOf(card.address) }
    var notes by remember(card) { mutableStateOf(card.notes) }
    var selectedGroupId by remember(card) { mutableLongStateOf(card.groupId) }
    var groupMenuExpanded by remember { mutableStateOf(false) }

    val selectedGroupName = groups.firstOrNull { it.id == selectedGroupId }?.name ?: "Grupo"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Editar contacto",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = groupMenuExpanded,
                    onExpandedChange = { groupMenuExpanded = !groupMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedGroupName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grupo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupMenuExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = groupMenuExpanded,
                        onDismissRequest = { groupMenuExpanded = false }
                    ) {
                        groups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = {
                                    selectedGroupId = group.id
                                    groupMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("Cargo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Empresa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phonesText,
                    onValueChange = { phonesText = it },
                    label = { Text("Teléfonos (uno por línea)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emailsText,
                    onValueChange = { emailsText = it },
                    label = { Text("Correos (uno por línea)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = websitesText,
                    onValueChange = { websitesText = it },
                    label = { Text("Sitios web (uno por línea)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = socialsText,
                    onValueChange = { socialsText = it },
                    label = { Text("Redes sociales (una por línea)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        card.copy(
                            groupId = selectedGroupId,
                            fullName = fullName.trim(),
                            jobTitle = jobTitle.trim(),
                            company = company.trim(),
                            phonesJson = BusinessCardEntity.encodeStringList(phonesText.lines()),
                            emailsJson = BusinessCardEntity.encodeStringList(emailsText.lines()),
                            websitesJson = BusinessCardEntity.encodeStringList(websitesText.lines()),
                            socialsJson = BusinessCardEntity.encodeStringList(socialsText.lines()),
                            address = address.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
