package com.hectorzaga.tarjeterodigital.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class GroupIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object GroupIconCatalog {
    val options: List<GroupIconOption> = listOf(
        GroupIconOption("work", "Trabajo", Icons.Rounded.Work),
        GroupIconOption("business", "Empresas", Icons.Rounded.Business),
        GroupIconOption("clients", "Clientes", Icons.Rounded.Groups),
        GroupIconOption("personal", "Personal", Icons.Rounded.Person),
        GroupIconOption("star", "VIP", Icons.Rounded.Star),
        GroupIconOption("favorite", "Favoritos", Icons.Rounded.Favorite),
        GroupIconOption("code", "Tech", Icons.Rounded.Code),
        GroupIconOption("design", "Diseño", Icons.Rounded.Palette),
        GroupIconOption("store", "Proveedores", Icons.Rounded.Storefront),
        GroupIconOption("shop", "Comercio", Icons.Rounded.ShoppingBag),
        GroupIconOption("finance", "Finanzas", Icons.Rounded.AccountBalance),
        GroupIconOption("legal", "Legal", Icons.Rounded.Gavel),
        GroupIconOption("health", "Salud", Icons.Rounded.LocalHospital),
        GroupIconOption("realestate", "Inmobiliaria", Icons.Rounded.HomeWork),
        GroupIconOption("architecture", "Arquitectura", Icons.Rounded.Architecture),
        GroupIconOption("tools", "Servicios", Icons.Rounded.Build),
        GroupIconOption("marketing", "Marketing", Icons.Rounded.Campaign),
        GroupIconOption("events", "Eventos", Icons.Rounded.Event),
        GroupIconOption("travel", "Viajes", Icons.Rounded.Flight),
        GroupIconOption("food", "Gastronomía", Icons.Rounded.Restaurant),
        GroupIconOption("education", "Educación", Icons.Rounded.School),
        GroupIconOption("badge", "Networking", Icons.Rounded.Badge)
    )

    val accentColors: List<String> = listOf(
        "#14B8A6", // Teal
        "#38BDF8", // Sky
        "#6366F1", // Indigo
        "#A855F7", // Purple
        "#EC4899", // Pink
        "#F43F5E", // Rose
        "#F97316", // Orange
        "#EAB308", // Amber
        "#22C55E", // Emerald
        "#64748B"  // Slate
    )

    fun iconFor(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Work

    fun parseColor(hex: String, fallback: Color = Color(0xFF14B8A6)): Color = runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
