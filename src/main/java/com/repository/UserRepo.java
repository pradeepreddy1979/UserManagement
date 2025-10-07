package com.repository;

import com.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<UserEntity, Integer> {
    public UserEntity findByEmail(String email);
    public UserEntity findByEmailAndPwd(String email, String pwd);
}