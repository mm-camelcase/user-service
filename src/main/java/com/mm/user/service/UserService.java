package com.mm.user.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.mm.user.model.User;
import com.mm.user.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public Optional<UserResponse> findById(Long id) {
        return userRepository.findById(id).map(UserResponse::from);
    }

    public UserResponse create(UserRequest request) {
        return save(new User(), request);
    }

    public Optional<UserResponse> update(Long id, UserRequest request) {
        return userRepository.findById(id).map(user -> save(user, request));
    }

    /** Returns false when there is no user with this id. */
    public boolean delete(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }

    private UserResponse save(User user, UserRequest request) {
        user.setName(request.name());
        user.setEmail(request.email());
        return UserResponse.from(userRepository.save(user));
    }
}
