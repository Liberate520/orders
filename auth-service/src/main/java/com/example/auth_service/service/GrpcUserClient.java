package com.example.auth_service.service;

import com.example.common.user.UserProto;
import com.example.common.user.UserServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.stereotype.Component;

@Component
public class GrpcUserClient {

    private final UserServiceGrpc.UserServiceBlockingStub stub;

    public GrpcUserClient() {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 8082)
                .usePlaintext()
                .build();
        this.stub = UserServiceGrpc.newBlockingStub(channel);
    }

    public String createUser(UserProto.UserCreatedEvent dto) {

        UserProto.UserRole role = stub.createUser(dto);
        return role.getRole();
    }
}
