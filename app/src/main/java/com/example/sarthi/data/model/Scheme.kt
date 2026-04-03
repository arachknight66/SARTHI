package com.example.sarthi.data.model

data class Scheme(
    val id: String,
    val name: String,
    val description: String,
    val benefit: String,
    val category: String,
    val eligibilityCriteria: EligibilityCriteria,
    val documents: List<String>,
    val steps: List<String>,
    val matchScore: Int = 0 // 0-100
)

data class EligibilityCriteria(
    val minAge: Int = 0,
    val maxAge: Int = 150,
    val gender: List<String> = listOf("Male", "Female", "Other"),
    val maxIncome: Double = Double.MAX_VALUE,
    val states: List<String> = emptyList(),
    val occupations: List<String> = emptyList()
)

data class UserProfile(
    val name: String = "",
    val guardianName: String = "",
    val phoneNumber: String = "",
    val adharNumber: String = "",
    val age: Int = 0,
    val gender: String = "",
    val category: String = "",
    val occupation: String = "",
    val income: Double = 0.0,
    val state: String = "",
    val district: String = ""
)
