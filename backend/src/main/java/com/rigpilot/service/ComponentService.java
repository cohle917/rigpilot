package com.rigpilot.service;

import com.rigpilot.entity.Component;
import com.rigpilot.repository.ComponentRepository;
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
        return componentRepository.findByIdAndStatus(id, 1).orElse(null);
    }

    public List<Component> searchComponents(Integer categoryId, String keyword) {
        return componentRepository
                .findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(categoryId, keyword, 1);
    }
}
