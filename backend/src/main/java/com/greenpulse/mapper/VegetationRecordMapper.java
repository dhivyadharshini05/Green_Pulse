package com.greenpulse.mapper;

import com.greenpulse.dto.VegetationRecordDTO;
import com.greenpulse.entity.VegetationRecord;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VegetationRecordMapper {

    VegetationRecordDTO toDto(VegetationRecord record);
}
