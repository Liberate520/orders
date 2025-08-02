package com.example.user_service.service;

import com.example.common.user.UserProto;
import com.example.common.user.UserServiceGrpc;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;

@GrpcService
@RequiredArgsConstructor
public class GrpcUserService extends UserServiceGrpc.UserServiceImplBase {

    private final UserService userService;

    @Override
    public void createUser(UserProto.UserCreatedEvent request,
                           StreamObserver<UserProto.UserRole> responseObserver) {
        UserProto.UserRole role = userService.createUser(request);
        responseObserver.onNext(role);
        responseObserver.onCompleted();
    }
}
