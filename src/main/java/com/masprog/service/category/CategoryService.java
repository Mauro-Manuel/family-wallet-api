package com.masprog.service.category;

import com.masprog.payload.category.CategoryDTO;
import com.masprog.payload.category.CategoryResponse;

public interface CategoryService {

    CategoryDTO createCategory(CategoryDTO categoryDTO);
    CategoryResponse getAllCategories(Integer pageNumber,
                                      Integer pageSize,
                                      String sortBy,
                                      String sortOrder);

    CategoryDTO deleteCategory(Long categoryId);
    CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId);

}
