package com.universalconverter.core.model

enum class Category(val label: String) {
    PDF("PDF & Document Tools"), IMAGE("Image & Form Tools"),
    OCR("Smart OCR & Scanner"), UTILITY("Daily Utilities"),
    FILE("Smart File Tools"), WORKSPACE("Smart Workspace")
}
enum class Processing(val label: String) { OFFLINE("100% Offline"), OPEN_SOURCE("Free Online / Open-Source Pipeline") }
data class Tool(val id: String, val name: String, val description: String,
                val category: Category, val processing: Processing,
                val status: String = "Planned")
