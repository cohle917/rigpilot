package com.rigpilot.controller;

import com.rigpilot.dto.ApiResponse;
import com.rigpilot.entity.Component;
import com.rigpilot.service.ComponentService;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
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
    public ApiResponse<List<Component>> getComponents(
            @RequestParam @Positive(message = "品类 ID 必须为正数") Integer categoryId) {
        return ApiResponse.success(componentService.getComponentsByCategory(categoryId));
    }

    @GetMapping("/search")
    public ApiResponse<List<Component>> searchComponents(
            @RequestParam @Size(max = 100, message = "搜索关键词不能超过 100 个字符") String keyword,
            @RequestParam(required = false) @Positive(message = "品类 ID 必须为正数") Integer categoryId) {
        return ApiResponse.success(componentService.searchComponents(categoryId, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Component>> getComponent(
            @PathVariable @Positive(message = "配件 ID 必须为正数") Long id) {
        Component component = componentService.getComponentById(id);
        if (component == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.failure(404, "配件不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(component));
    }
}
