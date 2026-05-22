package com.campusops.tenant.controller;

import com.campusops.shared.constants.ApiPaths;
import com.campusops.shared.response.ApiResponse;
import com.campusops.tenant.dto.CollegeResponse;
import com.campusops.tenant.dto.CreateCollegeRequest;
import com.campusops.tenant.service.CollegeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/colleges")
public class CollegeController {

    private final CollegeService collegeService;

    public CollegeController(CollegeService collegeService) {
        this.collegeService = collegeService;
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<List<CollegeResponse>> list() {
        return ApiResponse.success(collegeService.list());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<CollegeResponse> create(@Valid @RequestBody CreateCollegeRequest request) {
        return ApiResponse.success("College created", collegeService.create(request));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<CollegeResponse> activate(@PathVariable UUID id) {
        return ApiResponse.success("College activated", collegeService.activate(id));
    }

    @PostMapping("/{id}/suspend")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<CollegeResponse> suspend(@PathVariable UUID id) {
        return ApiResponse.success("College suspended", collegeService.suspend(id));
    }
}
