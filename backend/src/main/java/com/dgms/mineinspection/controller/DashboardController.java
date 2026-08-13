package com.dgms.mineinspection.controller;

import com.dgms.mineinspection.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // Every endpoint below now accepts an OPTIONAL ?mineType=UNDERGROUND|OPENCAST query param
    // (added for the new Opencast module). Omitting it — exactly what every existing caller
    // does — behaves identically to before: DashboardService's mineType-less overloads are
    // unchanged, and the mineType-aware overloads treat null/blank/"ALL" as "no filter".

    @GetMapping("/stats")
    public Map<String, Object> stats(@RequestParam(required = false) String mineType) {
        return dashboardService.stats(mineType);
    }

    @GetMapping("/mine-wise")
    public List<Map<String, Object>> mineWise(@RequestParam(required = false) String mineType) {
        return dashboardService.mineWise(mineType);
    }

    @GetMapping("/category-wise")
    public List<Map<String, Object>> categoryWise(@RequestParam(required = false) String mineType) {
        return dashboardService.categoryWise(mineType);
    }

    @GetMapping("/monthly")
    public List<Map<String, Object>> monthly(@RequestParam(required = false) String mineType) {
        return dashboardService.monthly(mineType);
    }

    @GetMapping("/heatmap")
    public List<Map<String, Object>> heatmap(@RequestParam(required = false) String mineType) {
        return dashboardService.heatmap(mineType);
    }

    // New endpoint added for the enterprise dashboard's Daily Inspection Trend chart.
    // Does not modify or replace any existing route.
    @GetMapping("/daily")
    public List<Map<String, Object>> daily(@RequestParam(required = false) String mineType) {
        return dashboardService.daily(mineType);
    }

    // New endpoint added for Phase 2B's Gas Analysis chart. Does not modify any existing route.
    @GetMapping("/gas-analysis")
    public List<Map<String, Object>> gasAnalysis(@RequestParam(required = false) String mineType) {
        return dashboardService.gasAnalysis(mineType);
    }
}
