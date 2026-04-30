package com.location.event.service;

import com.location.event.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> getAll();
    Category save(Category category);
    Category getById(Long id);
    void delete(Long id);
}