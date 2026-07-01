package com.ministeriosalud.encuestas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "municipios")
data class MunicipioEntity(
    @PrimaryKey
    val codigo: String,
    val nombre: String,
    val departamento: String
)
