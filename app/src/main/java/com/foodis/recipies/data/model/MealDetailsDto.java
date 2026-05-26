package com.foodis.recipies.data.model;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Full recipe details, returned by {@code lookup.php?i={id}}. This is the
 * richest model in the app and the one with the most awkward JSON shape.
 *
 * The basic metadata fields (id, name, image, category, area, instructions,
 * source URL, YouTube URL) are straightforward.
 *
 * Where it gets unusual is the ingredients. TheMealDB doesn't store
 * ingredients as a list — it stores them as 20 separate string fields
 * called {@code strIngredient1} through {@code strIngredient20}, plus 20
 * matching {@code strMeasure1} through {@code strMeasure20} fields. When
 * a recipe needs fewer than 20 ingredients, the unused slots are either
 * {@code null} or empty strings.
 *
 * We can't fix the API, so we deal with it here: {@link #getIngredients()}
 * walks the two arrays in parallel, skips any pair whose ingredient name
 * is blank, and returns a clean {@code List<Ingredient>} ready for the UI.
 * The Fragment never has to think about the 20-field thing.
 */
public class MealDetailsDto {

    // ------------------------------------------------------------------ //
    // Basic metadata fields — these match the JSON keys 1-to-1.          //
    // ------------------------------------------------------------------ //

    @SerializedName("idMeal")
    private String idMeal;
    @SerializedName("strMeal")
    private String strMeal;
    @SerializedName("strMealThumb")
    private String strMealThumb;
    @SerializedName("strCategory")
    private String strCategory;
    @SerializedName("strArea")
    private String strArea;
    @SerializedName("strInstructions")
    private String strInstructions;
    /** Public recipe page if the original recipe was sourced from a website. */
    @SerializedName("strSource")
    private String strSource;
    /** YouTube video link, if any — we don't currently render this. */
    @SerializedName("strYoutube")
    private String strYoutube;

    // ------------------------------------------------------------------ //
    // The 20 ingredient names. Gson will populate every field that has a //
    // matching JSON key; unused slots get null.                          //
    // ------------------------------------------------------------------ //

    @SerializedName("strIngredient1")  private String strIngredient1;
    @SerializedName("strIngredient2")  private String strIngredient2;
    @SerializedName("strIngredient3")  private String strIngredient3;
    @SerializedName("strIngredient4")  private String strIngredient4;
    @SerializedName("strIngredient5")  private String strIngredient5;
    @SerializedName("strIngredient6")  private String strIngredient6;
    @SerializedName("strIngredient7")  private String strIngredient7;
    @SerializedName("strIngredient8")  private String strIngredient8;
    @SerializedName("strIngredient9")  private String strIngredient9;
    @SerializedName("strIngredient10") private String strIngredient10;
    @SerializedName("strIngredient11") private String strIngredient11;
    @SerializedName("strIngredient12") private String strIngredient12;
    @SerializedName("strIngredient13") private String strIngredient13;
    @SerializedName("strIngredient14") private String strIngredient14;
    @SerializedName("strIngredient15") private String strIngredient15;
    @SerializedName("strIngredient16") private String strIngredient16;
    @SerializedName("strIngredient17") private String strIngredient17;
    @SerializedName("strIngredient18") private String strIngredient18;
    @SerializedName("strIngredient19") private String strIngredient19;
    @SerializedName("strIngredient20") private String strIngredient20;

    // ------------------------------------------------------------------ //
    // The 20 measurement fields, paired by index with the ingredients    //
    // above (strIngredient1 ↔ strMeasure1, strIngredient2 ↔ strMeasure2, //
    // and so on).                                                        //
    // ------------------------------------------------------------------ //

    @SerializedName("strMeasure1")  private String strMeasure1;
    @SerializedName("strMeasure2")  private String strMeasure2;
    @SerializedName("strMeasure3")  private String strMeasure3;
    @SerializedName("strMeasure4")  private String strMeasure4;
    @SerializedName("strMeasure5")  private String strMeasure5;
    @SerializedName("strMeasure6")  private String strMeasure6;
    @SerializedName("strMeasure7")  private String strMeasure7;
    @SerializedName("strMeasure8")  private String strMeasure8;
    @SerializedName("strMeasure9")  private String strMeasure9;
    @SerializedName("strMeasure10") private String strMeasure10;
    @SerializedName("strMeasure11") private String strMeasure11;
    @SerializedName("strMeasure12") private String strMeasure12;
    @SerializedName("strMeasure13") private String strMeasure13;
    @SerializedName("strMeasure14") private String strMeasure14;
    @SerializedName("strMeasure15") private String strMeasure15;
    @SerializedName("strMeasure16") private String strMeasure16;
    @SerializedName("strMeasure17") private String strMeasure17;
    @SerializedName("strMeasure18") private String strMeasure18;
    @SerializedName("strMeasure19") private String strMeasure19;
    @SerializedName("strMeasure20") private String strMeasure20;

    // ------------------------------------------------------------------ //
    // Basic-metadata getters used by DetailFragment.                     //
    // ------------------------------------------------------------------ //

    public String getIdMeal() {
        return idMeal;
    }

    public String getStrMeal() {
        return strMeal;
    }

    public String getStrMealThumb() {
        return strMealThumb;
    }

    public String getStrCategory() {
        return strCategory;
    }

    public String getStrArea() {
        return strArea;
    }

    public String getStrInstructions() {
        return strInstructions;
    }

    public String getStrSource() {
        return strSource;
    }

    public String getStrYoutube() {
        return strYoutube;
    }

    /**
     * Folds the 20 (ingredient, measure) field pairs into a clean
     * {@code List<Ingredient>}.
     *
     * Rules:
     *   - Skip any pair whose ingredient name is null OR blank after
     *     trimming whitespace. That's how TheMealDB represents "unused".
     *   - If the ingredient is present but the measure is null, store an
     *     empty string so the UI can show the ingredient without showing
     *     "null" next to it.
     *
     * @return a non-null list (possibly empty if the recipe has no ingredients).
     */
    @NonNull
    public List<Ingredient> getIngredients() {
        // Two parallel arrays so we can loop them by index.
        String[] names = {
                strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
                strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
                strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15,
                strIngredient16, strIngredient17, strIngredient18, strIngredient19, strIngredient20
        };
        String[] measures = {
                strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
                strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
                strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15,
                strMeasure16, strMeasure17, strMeasure18, strMeasure19, strMeasure20
        };

        List<Ingredient> result = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            // Normalise null → "" then trim — saves a separate null check below.
            String name = names[i] == null ? "" : names[i].trim();
            if (name.isEmpty()) {
                // Empty slot — skip it. This is how TheMealDB encodes
                // "this recipe only needs 7 ingredients, not 20".
                continue;
            }
            String measure = (i < measures.length && measures[i] != null) ? measures[i].trim() : "";
            result.add(new Ingredient(name, measure));
        }
        return result;
    }
}
