package com.pcdiy.controller;

import com.pcdiy.entity.Component;
import com.pcdiy.service.ComponentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
public class ComponentController {

    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @GetMapping
    public List<Component> getComponents(@RequestParam Integer categoryId) {
        return componentService.getComponentsByCategory(categoryId);
    }

    @GetMapping("/search")
    public List<Component> searchComponents(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer categoryId) {
        return componentService.searchComponents(categoryId, keyword);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Component> getComponent(@PathVariable Long id) {
        Component component = componentService.getComponentById(id);
        if (component == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(component);
    }
}
