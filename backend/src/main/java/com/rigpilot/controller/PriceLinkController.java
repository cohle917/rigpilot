package com.rigpilot.controller;

import com.rigpilot.dto.ApiResponse;
import com.rigpilot.dto.ComponentLinkDto;
import com.rigpilot.dto.PriceLinkRequest;
import com.rigpilot.service.PriceLinkService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/price")
public class PriceLinkController {

    private final PriceLinkService priceLinkService;

    public PriceLinkController(PriceLinkService priceLinkService) {
        this.priceLinkService = priceLinkService;
    }

    @PostMapping("/links")
    public ApiResponse<List<ComponentLinkDto>> generateLinks(@Valid @RequestBody PriceLinkRequest request) {
        return ApiResponse.success(priceLinkService.generateLinks(request.getComponentIds()));
    }
}
