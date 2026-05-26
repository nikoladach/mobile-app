package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

// wrapper for the categories.php response. the api returns:
// { "categories": [ { ... }, { ... } ] }
// without this wrapper class gson wouldn't know where to find the list
// because its nested inside a named outer object.
public class CategoriesResponse {

    @SerializedName("categories")
    private List<CategoryDto> categories;

    public List<CategoryDto> getCategories() {
        return categories;
    }
}
