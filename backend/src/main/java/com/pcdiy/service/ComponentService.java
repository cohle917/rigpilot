package com.pcdiy.service;

import com.pcdiy.entity.Component;
import com.pcdiy.repository.ComponentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComponentService {

    private final ComponentRepository componentRepository;

    public ComponentService(ComponentRepository componentRepository) {
        this.componentRepository = componentRepository;
    }

    public List<Component> getComponentsByCategory(Integer categoryId) {
        return componentRepository.findByCategoryIdAndStatusOrderByNameAsc(categoryId, 1);
    }

    public Component getComponentById(Long id) {
        return componentRepository.findById(id).orElse(null);
    }

    public List<Component> searchComponents(Integer categoryId, String keyword) {
        return componentRepository
                .findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(categoryId, keyword, 1);
    }
}
