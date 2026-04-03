package ru.andrew.service;

import ru.andrew.service.dto.RangeEntryServiceDto;

import java.util.Collection;

public interface KvStoreService {
    void put(String key, byte[] value);
    byte[] get(String key) throws Exception;
    void delete(String key) throws Exception;
    Collection<RangeEntryServiceDto> range(String key_since, String key_to);
    long count();
}
