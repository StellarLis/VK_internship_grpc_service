package ru.andrew.controller;

import com.google.protobuf.ByteString;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.andrew.grpc.*;
import ru.andrew.service.KvStoreService;
import ru.andrew.service.dto.RangeEntryServiceDto;

import java.util.Collection;

@GrpcService
@AllArgsConstructor
@Slf4j
public class KvStoreController extends KvStoreGrpc.KvStoreImplBase {
    private final KvStoreService kvStoreService;

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver) {
        kvStoreService.put(request.getKey(), request.getValue().toByteArray());
        responseObserver.onNext(PutResponse.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void get(GetRequest request, StreamObserver<GetResponse> responseObserver) {
        byte[] value;
        try {
            value = kvStoreService.get(request.getKey());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException()
            );
            return;
        }
        responseObserver.onNext(
                GetResponse.newBuilder()
                        .setValue(ByteString.copyFrom(value))
                        .build()
        );
        responseObserver.onCompleted();
    }

    @Override
    public void delete(DeleteRequest request, StreamObserver<DeleteResponse> responseObserver) {
        try {
            kvStoreService.delete(request.getKey());
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException()
            );
            return;
        }
        responseObserver.onNext(DeleteResponse.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void range(RangeRequest request, StreamObserver<RangeEntry> responseObserver) {
        Collection<RangeEntryServiceDto> entries = kvStoreService.range(
                request.getKeySince(),
                request.getKeyTo()
        );
        entries.forEach(entry -> {
            responseObserver.onNext(
                    RangeEntry.newBuilder()
                            .setKey(entry.getKey())
                            .setValue(ByteString.copyFrom(entry.getValue()))
                            .build()
            );
        });
        responseObserver.onCompleted();
    }

    @Override
    public void count(CountRequest request, StreamObserver<CountResponse> responseObserver) {
        long counter = kvStoreService.count();
        responseObserver.onNext(
                CountResponse.newBuilder()
                .setCount(counter)
                .build()
        );
        responseObserver.onCompleted();
    }
}
