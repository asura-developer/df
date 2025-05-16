package com.backend.tl1system_fwf_logistics_spring.app.cargo.model;

import java.util.List;
import java.util.UUID;

public record CustomerCargoBillFilterDto(
        UUID cargoId,
        List<UUID> agentIds
) {}
