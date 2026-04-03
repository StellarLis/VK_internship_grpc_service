package ru.andrew.repository.implementation;

import io.tarantool.client.box.TarantoolBoxClient;
import io.tarantool.client.box.TarantoolBoxSpace;
import io.tarantool.client.factory.TarantoolFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import ru.andrew.repository.KvStoreRepository;
import ru.andrew.service.dto.RangeEntryServiceDto;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Repository
@Slf4j
public class KvStoreRepositoryImplementation implements KvStoreRepository {
    @Value("${tarantool_host}")
    private String tarantoolHost;
    @Value("${tarantool_port}")
    private String tarantoolPort;

    private final TarantoolBoxClient client = TarantoolFactory.box()
            .withHost("tarantool")
            .withPort(Integer.parseInt("3301"))
            .build();
    private final TarantoolBoxSpace KVspace;

    public KvStoreRepositoryImplementation() throws Exception {
        client.eval("""
                box.schema.space.create('KV', { if_not_exists = true, format = {
                    {name='key', type='string'},
                    {name='value', type='varbinary', is_nullable=true}
                } })
        """).join();
        client.eval("box.space.KV:create_index('primary', { parts = { 'key' }, if_not_exists = true, type = 'TREE' })").join();
        KVspace = client.space("KV");
    }

    @Override
    public void insert(String key, byte[] value) {
        var selectResult = KVspace.select(key).join().get();
        if (!selectResult.isEmpty()) {
            KVspace.replace(Arrays.asList(key, value)).join();
        } else {
            KVspace.insert(Arrays.asList(key, value)).join();
        }
    }

    @Override
    public byte[] get(String key) throws Exception {
        var selectResult = KVspace.select(key).join().get();
        if (selectResult.isEmpty()) throw new Exception("There is no record with this key to get");
        return (byte[]) selectResult.getFirst().get().get(1);
    }

    @Override
    public void delete(String key) throws Exception {
        var selectResult = KVspace.select(key).join().get();
        if (selectResult.isEmpty()) throw new Exception("There is no record with this key to delete");
        client.eval("box.space.KV:delete(\"" + key + "\")").join();
    }

    @Override
    public Collection<RangeEntryServiceDto> range(String key_since, String key_to) {
        var rangeEntries = client.eval("""
                local result = {}
                local key_since = "%s"
                local key_to = "%s"
                for _, tuple in box.space.KV.index.primary:pairs(key_since, {iterator = 'GE'}) do
                    if tuple.key > key_to then
                        break
                    end
                    table.insert(result, tuple)
                end
                return result
                """.formatted(key_since, key_to)).join().get();
        return ((List<?>)rangeEntries.get(0)).stream().map(entry -> {
            return RangeEntryServiceDto.builder()
                    .key((String)((List<?>)entry).get(0))
                    .value((byte[])((List<?>)entry).get(1))
                    .build();
        }).toList();
    }

    @Override
    public long count() {
        return ((Integer) client.eval("return box.space.KV:len()").join().get().getFirst()).longValue();
    }

}
