package com.smartshelf.service;

import com.smartshelf.dao.CategoryDAO;
import com.smartshelf.dao.ProductDAO;
import com.smartshelf.model.Category;
import java.util.List;

public class CategoryService {

    private final CategoryDAO categoryDAO;
    private final ProductDAO productDAO;

    public CategoryService() {
        categoryDAO = new CategoryDAO();
        productDAO = new ProductDAO();
    }

    public CategoryService(CategoryDAO categoryDAO, ProductDAO productDAO) {
        this.categoryDAO = categoryDAO;
        this.productDAO = productDAO;
    }

    public boolean addCategory(String name) {
        validateName(name);

        for (Category category : categoryDAO.findAll()) {
            if (category.getCategoryName().equalsIgnoreCase(name.trim())) {
                throw new IllegalArgumentException("Category name already exists.");
            }
        }

        Category category = new Category();
        category.setCategoryName(name.trim());

        return categoryDAO.insert(category);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    public boolean updateCategory(int categoryId, String name) {
        validateName(name);

        Category category = categoryDAO.findById(categoryId);

        if (category == null) {
            throw new IllegalArgumentException("Category not found.");
        }

        for (Category existing : categoryDAO.findAll()) {
            if (existing.getCategoryId() != categoryId
                    && existing.getCategoryName().equalsIgnoreCase(name.trim())) {
                throw new IllegalArgumentException("Category name already exists.");
            }
        }

        category.setCategoryName(name.trim());

        return categoryDAO.update(category);
    }

    public boolean deleteCategory(int categoryId) {
        if (categoryDAO.findById(categoryId) == null) {
            throw new IllegalArgumentException("Category not found.");
        }

        if (!productDAO.findByCategory(categoryId).isEmpty()) {
            throw new IllegalStateException("Cannot delete a category that has products.");
        }

        return categoryDAO.delete(categoryId);
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
    }
}
