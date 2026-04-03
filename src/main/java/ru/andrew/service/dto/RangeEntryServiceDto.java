package ru.andrew.service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RangeEntryServiceDto {
    private String key;
    private byte[] value;
}
