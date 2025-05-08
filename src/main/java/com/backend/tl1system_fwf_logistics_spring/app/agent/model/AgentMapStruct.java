package com.backend.tl1system_fwf_logistics_spring.app.agent.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AgentMapStruct {

     Agent agentCreateDtoToAgent(AgentCreateDto createDto);

     Agent agentUpdateDtoToAgent(AgentUpdateDto updateDto);

}
