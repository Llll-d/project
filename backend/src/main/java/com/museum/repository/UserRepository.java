package com.museum.repository;

import com.museum.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
//Spring Data JPA 会根据方法名自动生成对应的 SQL语句来执行数据库操作
public interface UserRepository extends JpaRepository<User, Integer> {
    User findByNickNameAndPassword(String nickName, String password);
    User findByNickName(String nickName);
    List<User> findByIsDelete(Integer isDelete);
}