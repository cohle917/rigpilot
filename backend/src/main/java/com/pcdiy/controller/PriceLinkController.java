package com.pcdiy.controller;

import com.pcdiy.dto.ComponentLinkDto;
import com.pcdiy.dto.PriceLinkRequest;
import com.pcdiy.service.PriceLinkService;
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
    public List<ComponentLinkDto> generateLinks(@RequestBody PriceLinkRequest request) {
        return priceLinkService.generateLinks(request.getComponentIds());
    }
}
