package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

/**
 * One meal category, as returned by {@code categories.php}. Each category
 * has an id, a name, a thumbnail image and a description.
 *
 * The Browse screen only renders the name + thumbnail. The description is
 * kept here for completeness (and in case a future screen wants to use
 * it) — it costs us nothing in memory because Gson would parse it
 * anyway.
 */
public class CategoryDto {

    @SerializedName("idCategory")
    private String idCategory;

    @SerializedName("strCategory")
    private String strCategory;

    @SerializedName("strCategoryThumb")
    private String strCategoryThumb;

    @SerializedName("strCategoryDescription")
    private String strCategoryDescription;

    public String getIdCategory() {
        return idCategory;
    }

    public String getStrCategory() {
        return strCategory;
    }

    public String getStrCategoryThumb() {
        return strCategoryThumb;
    }

    public String getStrCategoryDescription() {
        return strCategoryDescription;
    }
}
