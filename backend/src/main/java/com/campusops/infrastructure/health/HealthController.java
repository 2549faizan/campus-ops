package com.campusops.infrastructure.health;

import com.campusops.shared.response.ApiResponse;
import com.campusops.shared.tracing.TraceContext;
import com.campusops.shared.constants.ApiPaths;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/health")
public class HealthController {

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success(
                "Campus Operations API is running",
                Map.of(
                        "status", "UP",
                        "service", "campus-ops-api",
                        "traceId", TraceContext.getTraceId(),
                        "timestamp", Instant.now().toString()
                )
        );
    }
}
