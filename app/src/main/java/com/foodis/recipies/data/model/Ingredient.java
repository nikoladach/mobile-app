package com.foodis.recipies.data.model;

/** A combined ingredient + measurement pair, e.g. "Chicken" / "500g". */
public class Ingredient {

    private final String name;
    private final String measure;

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
