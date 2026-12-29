package com.hectorzaga.tarjeterodigital.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(
    tableName = "business_cards",
    foreignKeys = [
        ForeignKey(
            entity = CardGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"])]
)
data class BusinessCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val groupId: Long,
    val frontImagePath: String? = null,
    val backImagePath: String? = null,
    val accentColorHex: String = "#0F766E",
    val fullName: String = "",
    val jobTitle: String = "",
    val company: String = "",
    val phonesJson: String = "[]",
    val emailsJson: String = "[]",
    val websitesJson: String = "[]",
    val socialsJson: String = "[]",
    val address: String = "",
    val notes: String = "",
    val rawFrontText: String = "",
    val rawBackText: String = "",
    val isFavorite: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val phones: List<String> get() = decodeStringList(phonesJson)
    val emails: List<String> get() = decodeStringList(emailsJson)
    val websites: List<String> get() = decodeStringList(websitesJson)
    val socials: List<String> get() = decodeStringList(socialsJson)

    val displayTitle: String
        get() = when {
            fullName.isNotBlank() -> fullName
            company.isNotBlank() -> company
            emails.isNotEmpty() -> emails.first()
            phones.isNotEmpty() -> phones.first()
            else -> "Tarjeta sin nombre"
        }

    val displaySubtitle: String
        get() = listOf(jobTitle, company)
            .filter { it.isNotBlank() }
            .joinToString(" · ")

    fun toPlainContactText(): String {
        val lines = mutableListOf<String>()
        if (fullName.isNotBlank()) lines += "Nombre: $fullName"
        if (jobTitle.isNotBlank()) lines += "Cargo: $jobTitle"
        if (company.isNotBlank()) lines += "Empresa: $company"
        phones.forEach { lines += "Teléfono: $it" }
        emails.forEach { lines += "Correo: $it" }
        websites.forEach { lines += "Web: $it" }
        socials.forEach { lines += "Red social: $it" }
        if (address.isNotBlank()) lines += "Dirección: $address"
        if (notes.isNotBlank()) lines += "Notas: $notes"
        return lines.joinToString("\n")
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun encodeStringList(items: List<String>): String =
            json.encodeToString(items.map { it.trim() }.filter { it.isNotEmpty() }.distinct())

        fun decodeStringList(raw: String): List<String> = try {
            json.decodeFromString<List<String>>(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }
}
