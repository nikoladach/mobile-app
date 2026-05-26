package com.foodis.recipies.data.model;

// one ingredient row ready for the ui — pairs a name with its measurement, e.g. "chicken" + "500g".
// not parsed directly from json. themealdb stores ingredients as 20 separate string fields
// so MealDetailsDto.getIngredients() builds these by zipping the two arrays and skipping empty slots.
// fields are final because once decoded we never need to change them.
public class Ingredient {

    private final String name;     // e.g. "Chicken"
    private final String measure;  // e.g. "500g", may be empty string but never null

    public Ingredient(String name, String measure) {
        this.name = name;
        this.measure = measure;
    }

    public String getName() {
        return name;
    }

    public String getMeasure() {
        return measure;
    }
}
