package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Top-level JSON wrapper for {@code categories.php}. TheMealDB returns:
 *
 * <pre>
 * { "categories": [ { ... }, { ... } ] }
 * </pre>
 *
 * Retrofit + Gson parse the outer object into this wrapper, then we pull
 * the inner list out via {@link #getCategories()}.
 *
 * Why a wrapper class instead of asking Gson for a List directly?
 * Because the JSON has a named outer object. Without the wrapper, Gson
 * wouldn't know where the list lives in the response.
 */
public class CategoriesResponse {

    @SerializedName("categories")
    private List<CategoryDto> categories;

    public List<CategoryDto> getCategories() {
        return categories;
    }
}
