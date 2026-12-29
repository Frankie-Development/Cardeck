package com.hectorzaga.tarjeterodigital.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.hectorzaga.tarjeterodigital.data.CardGroupEntity

data class GroupIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object GroupIconCatalog {
    val options: List<GroupIconOption> = listOf(
        // General y negocios
        GroupIconOption("work", "Trabajo", Icons.Rounded.Work),
        GroupIconOption("business", "Empresas", Icons.Rounded.Business),
        GroupIconOption("clients", "Clientes", Icons.Rounded.Groups),
        GroupIconOption("personal", "Personal", Icons.Rounded.Person),
        GroupIconOption("star", "VIP", Icons.Rounded.Star),
        GroupIconOption("favorite", "Favoritos", Icons.Rounded.Favorite),
        GroupIconOption("store", "Proveedores", Icons.Rounded.Storefront),
        GroupIconOption("shop", "Comercio", Icons.Rounded.ShoppingBag),
        GroupIconOption("badge", "Networking", Icons.Rounded.Badge),
        // Tecnología, computadoras y dispositivos
        GroupIconOption("computer", "Computadoras", Icons.Rounded.Computer),
        GroupIconOption("desktop", "PC / Monitor", Icons.Rounded.DesktopWindows),
        GroupIconOption("laptop", "Laptops", Icons.Rounded.LaptopMac),
        GroupIconOption("smartphone", "Celulares", Icons.Rounded.Smartphone),
        GroupIconOption("tablet", "Tablets", Icons.Rounded.TabletMac),
        GroupIconOption("print", "Impresoras", Icons.Rounded.Print),
        GroupIconOption("devices", "Dispositivos", Icons.Rounded.Devices),
        GroupIconOption("memory", "Hardware", Icons.Rounded.Memory),
        GroupIconOption("router", "Redes / Wi-Fi", Icons.Rounded.Router),
        GroupIconOption("storage", "Servidores", Icons.Rounded.Storage),
        GroupIconOption("code", "Software", Icons.Rounded.Code),
        GroupIconOption("headphones", "Audio", Icons.Rounded.Headphones),
        GroupIconOption("tv", "Pantallas / TV", Icons.Rounded.Tv),
        GroupIconOption("watch", "Accesorios", Icons.Rounded.Watch),
        GroupIconOption("camera", "Fotografía", Icons.Rounded.PhotoCamera),
        GroupIconOption("gaming", "Gaming", Icons.Rounded.SportsEsports),
        // Servicios técnicos y rubros
        GroupIconOption("tools", "Servicios", Icons.Rounded.Build),
        GroupIconOption("handyman", "Soporte técnico", Icons.Rounded.Handyman),
        GroupIconOption("electrical", "Electricidad", Icons.Rounded.ElectricalServices),
        GroupIconOption("support", "Atención", Icons.Rounded.SupportAgent),
        GroupIconOption("shipping", "Envíos", Icons.Rounded.LocalShipping),
        GroupIconOption("car", "Automotriz", Icons.Rounded.DirectionsCar),
        GroupIconOption("design", "Diseño", Icons.Rounded.Palette),
        GroupIconOption("finance", "Finanzas", Icons.Rounded.AccountBalance),
        GroupIconOption("legal", "Legal", Icons.Rounded.Gavel),
        GroupIconOption("health", "Salud", Icons.Rounded.LocalHospital),
        GroupIconOption("realestate", "Inmobiliaria", Icons.Rounded.HomeWork),
        GroupIconOption("architecture", "Arquitectura", Icons.Rounded.Architecture),
        GroupIconOption("marketing", "Marketing", Icons.Rounded.Campaign),
        GroupIconOption("events", "Eventos", Icons.Rounded.Event),
        GroupIconOption("travel", "Viajes", Icons.Rounded.Flight),
        GroupIconOption("food", "Gastronomía", Icons.Rounded.Restaurant),
        GroupIconOption("education", "Educación", Icons.Rounded.School),
        GroupIconOption("music", "Música", Icons.Rounded.MusicNote),
        GroupIconOption("pets", "Mascotas", Icons.Rounded.Pets)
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

    fun iconFor(key: String): ImageVector {
        if (key == CardGroupEntity.UNCATEGORIZED_ICON_KEY) {
            return Icons.Rounded.FolderOff
        }
        return options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.Work
    }

    fun parseColor(hex: String, fallback: Color = Color(0xFF14B8A6)): Color = runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
