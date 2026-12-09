package com.demo.dao.impl;

import com.demo.dao.UserDao;
import com.demo.entity.User;
import com.demo.util.DBConnection;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class UserDaoImpl implements UserDao {
    private final DBConnection db;
    public UserDaoImpl(DBConnection db){this.db=db;}
    private User map(ResultSet rs) throws SQLException {
        User m=new User(); m.setId(rs.getLong("id")); m.setUsername(rs.getString("username"));
        m.setPassword(rs.getString("password")); m.setName(rs.getString("name")); m.setAddress(rs.getString("address"));
        m.setPhone(rs.getString("phone")); return m;
    }
    public boolean add(User m){
        String sql="INSERT INTO user(username,password,name,address,phone) VALUES(?,?,?,?,?)";
        try(Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,m.getUsername());p.setString(2,m.getPassword());p.setString(3,m.getName());p.setString(4,m.getAddress());p.setString(5,m.getPhone()); return p.executeUpdate()>0;
        }catch(SQLException e){throw new RuntimeException("新增會員失敗",e);}
    }
    public User findById(Long id){
        try(Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM user WHERE id=?")){p.setLong(1,id);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}}catch(SQLException e){throw new RuntimeException(e);}
    }
    public User findByUsername(String username){
        try(Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM user WHERE username=?")){p.setString(1,username);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}}catch(SQLException e){throw new RuntimeException(e);}
    }
    public boolean existsByUsername(String username){return findByUsername(username)!=null;}
    public List<User> findAll(){List<User> list=new ArrayList<>();try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM user ORDER BY id");ResultSet r=p.executeQuery()){while(r.next())list.add(map(r));return list;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean update(User m){String sql="UPDATE user SET name=?,address=?,phone=? WHERE id=?";try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,m.getName());p.setString(2,m.getAddress());p.setString(3,m.getPhone());p.setLong(4,m.getId());return p.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean delete(Long id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM user WHERE id=?")){p.setLong(1,id);return p.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
}
