package com.greenpulse.mapper;

import com.greenpulse.dto.DistrictDTO;
import com.greenpulse.entity.District;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface DistrictMapper {

    DistrictDTO toDto(District district);

    @Mapping(target = "createdAt", ignore = true)
    District toEntity(DistrictDTO dto);
}
