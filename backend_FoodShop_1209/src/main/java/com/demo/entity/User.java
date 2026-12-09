package com.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "`user`")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(length = 100)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(length = 30)
    private String phone;

    /** USER：一般會員；ADMIN：管理者。 */
    @Column(name = "`role`", nullable = false, length = 20,
            columnDefinition = "varchar(20) default 'USER'")
    private String role = "USER";

    public User() {}
    public User(Long id, String username, String password, String name, String address, String phone) {
        this.id=id; this.username=username; this.password=password; this.name=name;
        this.address=address; this.phone=phone;
    }
    public User(String username, String password, String name, String address, String phone) {
        this(null, username, password, name, address, phone);
    }
    // 功能：取得並回傳需要的資料。
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getUsername(){return username;} public void setUsername(String username){this.username=username;}
    public String getPassword(){return password;} public void setPassword(String password){this.password=password;}
    // 功能：取得並回傳需要的資料。
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getAddress(){return address;} public void setAddress(String address){this.address=address;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public String getRole(){return role;} public void setRole(String role){this.role=role;}
}
