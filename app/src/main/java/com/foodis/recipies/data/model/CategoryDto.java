package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

// one meal category from categories.php — id, name, thumbnail and description.
// the browse screen only shows name + thumbnail. the description field is kept here
// because gson parses it anyway and it costs nothing to hold onto.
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
