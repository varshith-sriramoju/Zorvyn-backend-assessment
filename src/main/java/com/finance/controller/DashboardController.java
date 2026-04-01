package com.finance.controller;

import com.finance.dto.DashboardDTO;
import com.finance.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardDTO> getDashboardSummary() {
        DashboardDTO summary = dashboardService.getDashboardSummary();
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }

    @GetMapping("/category-totals")
    public ResponseEntity<Map<String, java.math.BigDecimal>> getCategoryWiseTotals() {
        Map<String, java.math.BigDecimal> totals = dashboardService.getCategoryWiseTotals();
        return new ResponseEntity<>(totals, HttpStatus.OK);
    }

    @GetMapping("/monthly/{month}")
    public ResponseEntity<DashboardDTO.MonthlySummary> getMonthlySummary(@PathVariable String month) {
        DashboardDTO.MonthlySummary summary = dashboardService.getMonthlySummary(month);
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }
}
