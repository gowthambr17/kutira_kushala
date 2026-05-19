package com.kutirakushala.app.core.util

import com.kutirakushala.app.core.model.BusinessProfile
import com.kutirakushala.app.core.model.Inquiry
import com.kutirakushala.app.core.model.Product

object AppValidators {
    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !email.contains("@") -> "Enter a valid email"
        else -> null
    }

    fun validatePassword(password: String): String? = when {
        password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }

    fun validatePhone(phone: String): String? = when {
        phone.length < 10 -> "Enter a valid phone number"
        else -> null
    }

    fun validateProfile(profile: BusinessProfile): List<String> {
        return buildList {
            if (profile.businessName.isBlank()) add("Business name is required")
            if (profile.ownerName.isBlank()) add("Owner name is required")
            if (profile.story.length < 30) add("Business story should explain your capability")
            if (profile.location.city.isBlank()) add("City is required")
            if (profile.location.state.isBlank()) add("State is required")
            if (profile.phone.length < 10) add("Phone number is required")
            if (profile.categories.isEmpty()) add("Select at least one category")
        }
    }

    fun validateProduct(product: Product): List<String> {
        return buildList {
            if (product.name.isBlank()) add("Product name is required")
            if (product.description.length < 20) add("Describe the product in more detail")
            if (product.wholesalePrice <= 0) add("Wholesale price must be greater than zero")
            if (product.minimumOrderQuantity <= 0) add("Minimum order quantity must be greater than zero")
        }
    }

    fun validateInquiry(inquiry: Inquiry): List<String> {
        return buildList {
            if (inquiry.buyerName.isBlank()) add("Buyer name is required")
            if (inquiry.quantity <= 0) add("Quantity should be greater than zero")
            if (inquiry.message.length < 10) add("Inquiry message is too short")
        }
    }
}
