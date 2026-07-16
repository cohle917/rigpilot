package com.rigpilot.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class PriceLinkRequest {
    @NotEmpty(message = "至少选择一个配件")
    @Size(max = 8, message = "一次最多处理 8 个配件")
    private List<@Positive(message = "配件 ID 必须为正数") Long> componentIds;

    public List<Long> getComponentIds() { return componentIds; }
    public void setComponentIds(List<Long> componentIds) { this.componentIds = componentIds; }
}
