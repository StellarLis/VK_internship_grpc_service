package ru.andrew.service.implementation;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.andrew.repository.KvStoreRepository;
import ru.andrew.service.KvStoreService;
import ru.andrew.service.dto.RangeEntryServiceDto;

import java.util.Collection;
import java.util.List;

@Service
@AllArgsConstructor
public class KvStoreServiceImplementation implements KvStoreService {
    private final KvStoreRepository kvStoreRepository;

    @Override
    public void put(String key, byte[] value) {
        kvStoreRepository.insert(key, value);
    }

    @Override
    public byte[] get(String key) throws Exception {
        return kvStoreRepository.get(key);
    }

    @Override
    public void delete(String key) throws Exception {
        kvStoreRepository.delete(key);
    }

    @Override
    public Collection<RangeEntryServiceDto> range(String key_since, String key_to) {
        return kvStoreRepository.range(key_since, key_to);
    }

    @Override
    public long count() {
        return kvStoreRepository.count();
    }
}
