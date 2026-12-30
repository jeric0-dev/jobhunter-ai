package com.jobhunter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record JobImportRequest(
    @NotBlank @Pattern(regexp="(?i)LINKEDIN|NAUKRI|INDEED|GREENHOUSE|LEVER|MANUAL") String source,
    String externalId,
    @NotBlank String title,
    @NotBlank String company,
    String location,
    String workMode,
    @NotBlank String url,
    String description,
    String salary,
    String experience
) {}
