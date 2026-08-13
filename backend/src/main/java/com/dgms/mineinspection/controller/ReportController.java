package com.dgms.mineinspection.controller;

import com.dgms.mineinspection.dto.InspectionSummaryResponse;
import com.dgms.mineinspection.service.InspectionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final InspectionService inspectionService;

    public ReportController(InspectionService inspectionService) {
        this.inspectionService = inspectionService;
    }

    @GetMapping("/history.csv")
    public ResponseEntity<byte[]> historyCsv() {
        List<InspectionSummaryResponse> all = inspectionService.listAll();
        String header = "id,mine,inspector,timestamp,risk_score,criticality,priority,worst_category,stage";
        String rows = all.stream()
                .map(i -> String.join(",",
                        String.valueOf(i.getId()),
                        csvEscape(i.getMine()),
                        csvEscape(i.getInspector()),
                        String.valueOf(i.getTimestamp()),
                        String.valueOf(i.getRiskScore()),
                        i.getCriticality(),
                        i.getPriority() == null ? "" : i.getPriority(),
                        i.getWorstCategory() == null ? "" : i.getWorstCategory(),
                        i.getStage()))
                .collect(Collectors.joining("\n"));
        String csv = header + "\n" + rows;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "inspection_history.csv");
        return ResponseEntity.ok().headers(headers).body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private String csvEscape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
