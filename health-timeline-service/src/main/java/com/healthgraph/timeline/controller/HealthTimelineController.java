package com.healthgraph.timeline.controller;

import com.healthgraph.timeline.dto.HealthTimelineResponse;
import com.healthgraph.timeline.dto.TimelineEventDto;
import com.healthgraph.timeline.service.HealthTimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/timeline")
@RequiredArgsConstructor
public class HealthTimelineController {

    private final HealthTimelineService healthTimelineService;

    @GetMapping("/{patientId}")
    public ResponseEntity<HealthTimelineResponse> getPatientTimeline(@PathVariable String patientId) {
        return ResponseEntity.ok(healthTimelineService.getPatientTimeline(patientId));
    }

    @GetMapping("/{patientId}/type/{eventType}")
    public ResponseEntity<List<TimelineEventDto>> getTimelineByType(
            @PathVariable String patientId, @PathVariable String eventType) {
        return ResponseEntity.ok(healthTimelineService.getTimelineByType(patientId, eventType));
    }

    @GetMapping("/{patientId}/high-severity")
    public ResponseEntity<List<TimelineEventDto>> getHighSeverityEvents(
            @PathVariable String patientId,
            @RequestParam(defaultValue = "4") int minSeverity) {
        return ResponseEntity.ok(healthTimelineService.getHighSeverityEvents(patientId, minSeverity));
    }
}
