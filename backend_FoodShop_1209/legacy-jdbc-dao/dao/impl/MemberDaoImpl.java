package com.restaurant.app.dao.impl;

import com.restaurant.app.dao.MemberDao;
import com.restaurant.app.entity.Member;
import com.restaurant.app.util.DBConnection;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class MemberDaoImpl implements MemberDao {
    private final DBConnection db;
    public MemberDaoImpl(DBConnection db){this.db=db;}
    private Member map(ResultSet rs) throws SQLException {
        Member m=new Member(); m.setId(rs.getLong("id")); m.setUsername(rs.getString("username"));
        m.setPassword(rs.getString("password")); m.setName(rs.getString("name")); m.setAddress(rs.getString("address"));
        m.setPhone(rs.getString("phone")); return m;
    }
    public boolean add(Member m){
        String sql="INSERT INTO member(username,password,name,address,phone) VALUES(?,?,?,?,?)";
        try(Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,m.getUsername());p.setString(2,m.getPassword());p.setString(3,m.getName());p.setString(4,m.getAddress());p.setString(5,m.getPhone()); return p.executeUpdate()>0;
        }catch(SQLException e){throw new RuntimeException("新增會員失敗",e);}
    }
    public Member findById(Long id){
        try(Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM member WHERE id=?")){p.setLong(1,id);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}}catch(SQLException e){throw new RuntimeException(e);}
    }
    public Member findByUsername(String username){
        try(Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM member WHERE username=?")){p.setString(1,username);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}}catch(SQLException e){throw new RuntimeException(e);}
    }
    public boolean existsByUsername(String username){return findByUsername(username)!=null;}
    public List<Member> findAll(){List<Member> list=new ArrayList<>();try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM member ORDER BY id");ResultSet r=p.executeQuery()){while(r.next())list.add(map(r));return list;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean update(Member m){String sql="UPDATE member SET name=?,address=?,phone=? WHERE id=?";try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,m.getName());p.setString(2,m.getAddress());p.setString(3,m.getPhone());p.setLong(4,m.getId());return p.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean delete(Long id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM member WHERE id=?")){p.setLong(1,id);return p.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
}
