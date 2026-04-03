package com.example.sarthi.data.repository

import com.example.sarthi.data.model.EligibilityCriteria
import com.example.sarthi.data.model.Scheme
import com.example.sarthi.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class EligibilityResult(
    val scheme: Scheme,
    val score: Int,
    val reasons: List<String>
)

class SchemeRepository {
    private val mockSchemes = listOf(
        Scheme(
            id = "1",
            name = "PM-Kisan Samman Nidhi",
            description = "Financial assistance to small and marginal farmers.",
            benefit = "₹6,000 per year in three installments",
            category = "Agriculture",
            eligibilityCriteria = EligibilityCriteria(
                occupations = listOf("Farmer"),
                maxIncome = 200000.0
            ),
            documents = listOf("Aadhaar Card", "Land Records", "Bank Account Details"),
            steps = listOf("Register on PM-Kisan portal", "Upload land documents", "Wait for verification")
        ),
        Scheme(
            id = "2",
            name = "Pradhan Mantri Awas Yojana (PMAY)",
            description = "Affordable housing for urban and rural poor.",
            benefit = "Subsidy on home loan interest or direct financial assistance",
            category = "Housing",
            eligibilityCriteria = EligibilityCriteria(
                maxIncome = 300000.0
            ),
            documents = listOf("Aadhaar Card", "Income Certificate", "Address Proof"),
            steps = listOf("Apply online", "Verification by local authorities", "Sanction of funds")
        ),
        Scheme(
            id = "3",
            name = "Ayushman Bharat (PM-JAY)",
            description = "Health insurance coverage for secondary and tertiary care hospitalization.",
            benefit = "₹5 Lakh health cover per family per year",
            category = "Health",
            eligibilityCriteria = EligibilityCriteria(
                maxIncome = 250000.0
            ),
            documents = listOf("Aadhaar Card", "Ration Card"),
            steps = listOf("Check eligibility at empanelled hospital", "Get Ayushman Card", "Avail cashless treatment")
        ),
        Scheme(
            id = "4",
            name = "Beti Bachao Beti Padhao",
            description = "Ensuring survival, protection, and education of the girl child.",
            benefit = "Educational support and social security",
            category = "Education",
            eligibilityCriteria = EligibilityCriteria(
                gender = listOf("Female"),
                maxAge = 18
            ),
            documents = listOf("Birth Certificate", "Aadhaar Card"),
            steps = listOf("Visit nearest Anganwadi or Women & Child Development office", "Fill application", "Submit documents")
        ),
        Scheme(
            id = "5",
            name = "Pradhan Mantri Mudra Yojana",
            description = "Providing loans up to 10 lakh to non-corporate, non-farm small/micro enterprises.",
            benefit = "Collateral-free loans for small businesses",
            category = "Finance",
            eligibilityCriteria = EligibilityCriteria(
                occupations = listOf("Business Owner", "Self-Employed", "Entrepreneur"),
                minAge = 18
            ),
            documents = listOf("Identity Proof", "Address Proof", "Business Plan"),
            steps = listOf("Apply to Commercial Banks/RRBs", "Submit business proposal", "Loan disbursal")
        )
    )

    fun getSchemes(): Flow<List<Scheme>> = flow {
        emit(mockSchemes)
    }

    fun findEligibleSchemes(profile: UserProfile): Flow<List<EligibilityResult>> = flow {
        val results = mockSchemes.map { scheme ->
            val reasons = mutableListOf<String>()
            var score = 0
            val criteria = scheme.eligibilityCriteria
            
            // Age Check
            if (profile.age in criteria.minAge..criteria.maxAge) {
                score += 20
                reasons.add("Your age (${profile.age}) is within the required range (${criteria.minAge}-${criteria.maxAge}).")
            } else {
                reasons.add("Age criteria: ${criteria.minAge}-${criteria.maxAge} years.")
            }
            
            // Gender Check
            if (criteria.gender.contains(profile.gender)) {
                score += 20
                reasons.add("The scheme is open to your gender (${profile.gender}).")
            } else if (criteria.gender.size >= 3) {
                 score += 20
                 reasons.add("This scheme is open to all genders.")
            }
            
            // Income Check
            if (profile.income <= criteria.maxIncome) {
                score += 30
                reasons.add("Your annual income (₹${profile.income}) is below the limit (₹${criteria.maxIncome}).")
            } else {
                reasons.add("Income should be below ₹${criteria.maxIncome}.")
            }
            
            // Occupation Check
            if (criteria.occupations.isEmpty() || criteria.occupations.contains(profile.occupation)) {
                score += 30
                if (criteria.occupations.isNotEmpty()) {
                    reasons.add("Your occupation (${profile.occupation}) matches the target group.")
                } else {
                    reasons.add("The scheme is open to all occupations.")
                }
            } else {
                reasons.add("Targeted at: ${criteria.occupations.joinToString()}.")
            }
            
            EligibilityResult(scheme, score.coerceIn(0, 100), reasons)
        }.filter { it.score >= 50 } 
        .sortedByDescending { it.score }
        
        emit(results)
    }
}
