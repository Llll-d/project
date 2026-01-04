package com.museum.service;

import com.museum.entity.User;
import com.museum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public User login(String nickName, String password) {

        return userRepository.findByNickNameAndPassword(nickName, password);
    }

    public User register(User user) {
        if (userRepository.findByNickName(user.getNickName()) != null) {
            return null;
        }
        user.setCreateTime(LocalDateTime.now());
        user.setIsDelete(1);
        user.setStatus(1);
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findByIsDelete(1);
    }

    public User updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        return userRepository.save(user);
    }

    public boolean deleteUser(Integer id) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setIsDelete(0);
            user.setUpdateTime(LocalDateTime.now());
            userRepository.save(user);
            return true;
        }
        return false;
    }
}