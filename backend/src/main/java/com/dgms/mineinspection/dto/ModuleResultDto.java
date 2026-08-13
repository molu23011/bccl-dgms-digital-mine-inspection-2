package com.dgms.mineinspection.dto;

import java.util.List;

public class ModuleResultDto {

    private String moduleId;
    private List<ItemResultDto> items;
    private List<GasReadingDto> gas;

    public String getModuleId() {
        return moduleId;
    }

    public void setModuleId(String moduleId) {
        this.moduleId = moduleId;
    }

    public List<ItemResultDto> getItems() {
        return items;
    }

    public void setItems(List<ItemResultDto> items) {
        this.items = items;
    }

    public List<GasReadingDto> getGas() {
        return gas;
    }

    public void setGas(List<GasReadingDto> gas) {
        this.gas = gas;
    }
}
