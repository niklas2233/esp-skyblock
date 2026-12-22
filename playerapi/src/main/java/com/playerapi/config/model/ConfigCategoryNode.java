package com.playerapi.config.model;

import java.util.List;

public record ConfigCategoryNode(String name, String desc, List<ConfigElement> elements, int color, List<ConfigSubCategory> subcategories) {
}
