package com.example.data.model

data class RefFood(
    val name: String,
    val category: String,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fibrePer100g: Double,
    val defaultServingG: Double,
    val source: FoodSourceType = FoodSourceType.VERIFIED
)

/**
 * Curated everyday & bodybuilding nutrition reference values (USDA / IFCT averages per 100g).
 * Items with preparation variance are clearly marked ESTIMATE.
 */
object NutritionDatabase {
    val foods: List<RefFood> = listOf(
        // Proteins
        RefFood("Chicken Breast (Cooked)", "Protein", 165.0, 31.0, 0.0, 3.6, 0.0, 150.0),
        RefFood("Whole Egg (Boiled)", "Protein", 155.0, 12.6, 1.1, 10.6, 0.0, 50.0),
        RefFood("Egg Whites", "Protein", 52.0, 10.9, 0.7, 0.2, 0.0, 120.0),
        RefFood("Whey Protein Isolate", "Protein", 370.0, 82.0, 4.0, 1.5, 0.0, 30.0),
        RefFood("Whey Protein Concentrate", "Protein", 390.0, 74.0, 9.0, 5.5, 0.5, 32.0),
        RefFood("Paneer (Low Fat)", "Protein", 195.0, 20.0, 3.5, 11.0, 0.0, 100.0, FoodSourceType.ESTIMATE),
        RefFood("Paneer (Full Fat)", "Protein", 265.0, 18.3, 1.2, 20.8, 0.0, 100.0),
        RefFood("Tofu (Firm)", "Protein", 144.0, 17.3, 2.8, 8.7, 2.3, 120.0),
        RefFood("Salmon Fillet (Cooked)", "Protein", 206.0, 22.1, 0.0, 12.4, 0.0, 150.0),
        RefFood("Tuna (Canned in Water)", "Protein", 116.0, 25.5, 0.0, 0.8, 0.0, 100.0),
        RefFood("Greek Yogurt (Plain 0%)", "Protein", 59.0, 10.2, 3.6, 0.4, 0.0, 170.0),
        RefFood("Curd / Dahi (Low Fat)", "Protein", 61.0, 4.0, 4.7, 2.5, 0.0, 150.0),
        RefFood("Soy Chunks (Dry)", "Protein", 345.0, 52.0, 33.0, 0.5, 13.0, 50.0),
        RefFood("Lean Ground Beef (90/10)", "Protein", 217.0, 26.1, 0.0, 11.8, 0.0, 150.0),
        RefFood("Turkey Breast (Cooked)", "Protein", 135.0, 30.1, 0.0, 1.0, 0.0, 150.0),
        RefFood("Prawns / Shrimp (Cooked)", "Protein", 99.0, 24.0, 0.2, 0.3, 0.0, 120.0),
        RefFood("Cottage Cheese (Low Fat)", "Protein", 98.0, 11.1, 3.4, 4.3, 0.0, 150.0),
        RefFood("Milk (Toned)", "Dairy", 58.0, 3.1, 4.8, 3.0, 0.0, 250.0),
        RefFood("Milk (Skim)", "Dairy", 34.0, 3.4, 5.0, 0.1, 0.0, 250.0),

        // Carbs & Grains
        RefFood("White Rice (Cooked)", "Carbs", 130.0, 2.7, 28.2, 0.3, 0.4, 200.0),
        RefFood("Brown Rice (Cooked)", "Carbs", 123.0, 2.7, 25.6, 1.0, 1.6, 200.0),
        RefFood("Rolled Oats (Dry)", "Carbs", 389.0, 16.9, 66.3, 6.9, 10.6, 60.0),
        RefFood("Whole Wheat Roti / Chapati", "Carbs", 297.0, 9.5, 51.0, 5.5, 7.2, 40.0, FoodSourceType.ESTIMATE),
        RefFood("Sweet Potato (Boiled)", "Carbs", 86.0, 1.6, 20.1, 0.1, 3.0, 150.0),
        RefFood("White Potato (Boiled)", "Carbs", 87.0, 1.9, 20.1, 0.1, 1.8, 150.0),
        RefFood("Whole Wheat Bread", "Carbs", 247.0, 13.0, 41.3, 3.4, 7.0, 60.0),
        RefFood("Pasta (Cooked)", "Carbs", 158.0, 5.8, 30.9, 0.9, 1.8, 180.0),
        RefFood("Quinoa (Cooked)", "Carbs", 120.0, 4.4, 21.3, 1.9, 2.8, 180.0),
        RefFood("Idli (Steamed)", "Carbs", 150.0, 4.5, 30.0, 0.5, 1.5, 120.0, FoodSourceType.ESTIMATE),
        RefFood("Dosa (Plain)", "Carbs", 168.0, 3.9, 29.0, 3.7, 1.2, 100.0, FoodSourceType.ESTIMATE),
        RefFood("Poha (Cooked)", "Carbs", 130.0, 2.5, 23.0, 3.0, 1.6, 150.0, FoodSourceType.ESTIMATE),
        RefFood("Upma (Cooked)", "Carbs", 142.0, 3.5, 22.0, 4.2, 2.0, 160.0, FoodSourceType.ESTIMATE),

        // Legumes
        RefFood("Dal / Lentils (Cooked)", "Legumes", 116.0, 9.0, 20.1, 0.4, 7.9, 200.0, FoodSourceType.ESTIMATE),
        RefFood("Chickpeas / Chana (Cooked)", "Legumes", 164.0, 8.9, 27.4, 2.6, 7.6, 150.0),
        RefFood("Rajma / Kidney Beans (Cooked)", "Legumes", 127.0, 8.7, 22.8, 0.5, 6.4, 150.0),
        RefFood("Black Beans (Cooked)", "Legumes", 132.0, 8.9, 23.7, 0.5, 8.7, 150.0),
        RefFood("Roasted Chana", "Snacks", 369.0, 19.0, 58.0, 6.0, 12.0, 40.0),

        // Fruits & Veggies
        RefFood("Banana", "Fruit", 89.0, 1.1, 22.8, 0.3, 2.6, 120.0),
        RefFood("Apple", "Fruit", 52.0, 0.3, 13.8, 0.2, 2.4, 180.0),
        RefFood("Blueberries", "Fruit", 57.0, 0.7, 14.5, 0.3, 2.4, 100.0),
        RefFood("Orange", "Fruit", 47.0, 0.9, 11.8, 0.1, 2.4, 150.0),
        RefFood("Mango", "Fruit", 60.0, 0.8, 15.0, 0.4, 1.6, 150.0),
        RefFood("Dates (Medjool)", "Fruit", 277.0, 1.8, 75.0, 0.2, 6.7, 40.0),
        RefFood("Broccoli (Steamed)", "Vegetable", 35.0, 2.4, 7.2, 0.4, 3.3, 120.0),
        RefFood("Spinach (Raw)", "Vegetable", 23.0, 2.9, 3.6, 0.4, 2.2, 80.0),
        RefFood("Mixed Salad Greens", "Vegetable", 20.0, 1.4, 3.2, 0.2, 1.8, 100.0),
        RefFood("Cucumber", "Vegetable", 15.0, 0.7, 3.6, 0.1, 0.5, 100.0),

        // Fats, Nuts & Extras
        RefFood("Peanut Butter", "Fats", 588.0, 25.1, 20.0, 50.4, 6.0, 32.0),
        RefFood("Almonds", "Fats", 579.0, 21.2, 21.6, 49.9, 12.5, 28.0),
        RefFood("Walnuts", "Fats", 654.0, 15.2, 13.7, 65.2, 6.7, 28.0),
        RefFood("Avocado", "Fats", 160.0, 2.0, 8.5, 14.7, 6.7, 80.0),
        RefFood("Olive Oil", "Fats", 884.0, 0.0, 0.0, 100.0, 0.0, 10.0),
        RefFood("Ghee", "Fats", 900.0, 0.0, 0.0, 99.5, 0.0, 10.0),
        RefFood("Chia Seeds", "Fats", 486.0, 16.5, 42.1, 30.7, 34.4, 15.0),
        RefFood("Honey", "Extras", 304.0, 0.3, 82.4, 0.0, 0.2, 15.0),
        RefFood("Dark Chocolate (70%)", "Snacks", 598.0, 7.8, 45.9, 42.6, 10.9, 25.0),
        RefFood("Protein Bar", "Snacks", 350.0, 32.0, 38.0, 10.0, 6.0, 60.0, FoodSourceType.ESTIMATE),
        RefFood("Creatine Monohydrate", "Supplement", 0.0, 0.0, 0.0, 0.0, 0.0, 5.0),
        RefFood("Black Coffee", "Beverage", 2.0, 0.1, 0.0, 0.0, 0.0, 240.0)
    )

    fun estimateCardioCalories(
        type: CardioType,
        durationMin: Double,
        intensity: IntensityLevel,
        bodyweightKg: Double
    ): Double {
        val met = when (intensity) {
            IntensityLevel.LOW -> type.metLow
            IntensityLevel.MODERATE -> type.metMod
            IntensityLevel.HIGH -> type.metHigh
        }
        val weight = bodyweightKg.coerceIn(35.0, 200.0)
        // Standard MET energy equation: kcal = MET * weight(kg) * hours
        return (met * weight * (durationMin / 60.0)).coerceAtLeast(0.0)
    }

    fun estimateTdee(
        weightKg: Double,
        heightCm: Double,
        ageYears: Long,
        activityLevel: ActivityLevel
    ): Double {
        // Mifflin-St Jeor baseline estimate (unisex neutral midpoint -80 constant)
        val bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears) - 78.0
        val mult = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 1.2
            ActivityLevel.LIGHT -> 1.375
            ActivityLevel.MODERATE -> 1.55
            ActivityLevel.ACTIVE -> 1.725
            ActivityLevel.VERY_ACTIVE -> 1.9
        }
        return (bmr * mult).coerceAtLeast(1200.0)
    }
}
