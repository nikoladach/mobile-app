package com.foodis.recipies.data.model;

/**
 * A single ingredient row, ready for the UI to render. Pairs the
 * ingredient name with its measurement, e.g. ("Chicken", "500g").
 *
 * This is NOT a class that Gson parses from JSON. TheMealDB stores
 * ingredients as 20 separate string fields plus 20 measure fields. The
 * "unpacking" happens in {@link MealDetailsDto#getIngredients()}, which
 * walks both arrays in parallel and produces a clean list of
 * {@code Ingredient} objects (skipping any pair where the ingredient
 * name is blank).
 *
 * Both fields are {@code final} because once we've decoded the data we
 * never need to mutate it — the UI just reads it.
 */
public class Ingredient {

    private final String name;     // e.g. "Chicken"
    private final String measure;  // e.g. "500g" — may be empty string, never null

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
