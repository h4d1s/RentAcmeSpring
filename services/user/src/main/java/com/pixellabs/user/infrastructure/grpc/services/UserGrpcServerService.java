package com.pixellabs.user.infrastructure.grpc.services;

import com.pixellabs.user.application.exceptions.NotFoundException;
import com.pixellabs.user.domain.userAggregate.User;
import com.pixellabs.user.domain.userAggregate.UserRepository;
import com.pixellabs.user.grpc.*;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class UserGrpcServerService
    extends UserProtoServiceGrpc.UserProtoServiceImplBase {
    private final UserRepository userRepository;

    @Override
    @PreAuthorize("@userAuthorization.canView(authentication, #request.getUserId())")
    public void userExists(
        UserExistsRequest request,
        StreamObserver<UserExistsResponse> responseObserver) {
        log.info("Checking user {}", request.getUserId());
        UUID userId = UUID.fromString(request.getUserId());
        boolean exists = userRepository.existsById(userId);

        UserExistsResponse response = UserExistsResponse.newBuilder()
            .setExists(exists)
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    @PreAuthorize("@userAuthorization.canView(authentication, #request.getUserId())")
    public void getUser(
        GetUserRequest request,
        StreamObserver<GetUserResponse> responseObserver) {
        log.info("Getting user {}", request.getUserId());

        UUID userId = UUID.fromString(request.getUserId());
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User (id: " + userId + "), not found."));

        GetUserResponse response = GetUserResponse.newBuilder()
                .setId(user.getId().toString())
                .setExternalId(user.getExternalId())
                .setEmail(user.getEmail())
                .setFirstName(user.getFirstName())
                .setLastName(user.getLastName())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    @PreAuthorize("@userAuthorization.canViewAny(authentication)")
    public void getUserByExternalId(
        GetUserByExternalIdRequest request,
        StreamObserver<GetUserByExternalIdResponse> responseObserver) {
        log.info("Getting user by external ID: {}", request.getUserExternalId());

        User user = userRepository.findByExternalId(request.getUserExternalId())
            .orElseThrow(() -> new NotFoundException("User not found."));

        GetUserByExternalIdResponse response =
            GetUserByExternalIdResponse.newBuilder()
                .setId(user.getId().toString())
                .setExternalId(user.getExternalId())
                .setEmail(user.getEmail())
                .setFirstName(user.getFirstName())
                .setLastName(user.getLastName())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
