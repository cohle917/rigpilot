package com.rigpilot.controller;

import com.rigpilot.entity.Component;
import com.rigpilot.service.ComponentService;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
@Validated
public class ComponentController {

    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @GetMapping
    public List<Component> getComponents(
            @RequestParam @Positive(message = "品类 ID 必须为正数") Integer categoryId) {
        return componentService.getComponentsByCategory(categoryId);
    }

    @GetMapping("/search")
    public List<Component> searchComponents(
            @RequestParam @Size(max = 100, message = "搜索关键词不能超过 100 个字符") String keyword,
            @RequestParam(required = false) @Positive(message = "品类 ID 必须为正数") Integer categoryId) {
        return componentService.searchComponents(categoryId, keyword);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Component> getComponent(
            @PathVariable @Positive(message = "配件 ID 必须为正数") Long id) {
        Component component = componentService.getComponentById(id);
        if (component == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(component);
    }
}
