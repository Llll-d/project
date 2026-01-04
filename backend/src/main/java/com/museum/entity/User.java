package com.museum.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "nick_name")
    private String nickName;

    @Column(name = "role_name")
    private String roleName;

    private String password;
    private String phone;
    private Integer status;

    @Column(name = "is_delete")
    private Integer isDelete;

    @Column(name = "create_user")
    private String createUser;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_user")
    private Integer updateUser;

    @Column(name = "update_time")
    private LocalDateTime updateTime;
}