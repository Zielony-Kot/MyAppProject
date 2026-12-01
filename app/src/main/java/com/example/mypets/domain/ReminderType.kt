package com.example.mypets.domain

/** Rodzaj zaplanowanego działania. Room zapisuje enum jako tekst (nazwę stałej). */
enum class ReminderType(val label: String) {
    VACCINATION("Szczepienie"),
    CHECKUP("Badanie kontrolne"),
    FOOD("Zakup karmy"),
    MEDICINE("Leki"),
    OTHER("Inne")
}
