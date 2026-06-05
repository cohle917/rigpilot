package com.pcdiy.dto;

import java.util.List;

public class PriceLinkRequest {
    private List<Long> componentIds;

    public List<Long> getComponentIds() { return componentIds; }
    public void setComponentIds(List<Long> componentIds) { this.componentIds = componentIds; }
}
