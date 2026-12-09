package com.demo.dao.impl;
import com.demo.dao.ProductDao;
import com.demo.entity.Product;
import com.demo.util.DBConnection;
import org.springframework.stereotype.Repository;
import java.sql.*; import java.util.*;
@Repository
public class ProductDaoImpl implements ProductDao {
    private final DBConnection db; public ProductDaoImpl(DBConnection db){this.db=db;}
    private Product map(ResultSet r)throws SQLException{Product p=new Product();p.setId(r.getLong("id"));p.setCategory(r.getString("category"));p.setName(r.getString("name"));p.setDescription(r.getString("description"));p.setPrice(r.getBigDecimal("price"));p.setImage(r.getString("image"));return p;}
    public Product findById(Long id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM product WHERE id=?")){p.setLong(1,id);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}}catch(SQLException e){throw new RuntimeException(e);}}
    public List<Product> findAll(){return query("SELECT * FROM product ORDER BY id",null);}
    public List<Product> findByCategory(String category){return query("SELECT * FROM product WHERE category=? ORDER BY id",category);}
    private List<Product> query(String sql,String category){List<Product> list=new ArrayList<>();try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)){if(category!=null)p.setString(1,category);try(ResultSet r=p.executeQuery()){while(r.next())list.add(map(r));}return list;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean add(Product p){String sql="INSERT INTO product(category,name,description,price,image) VALUES(?,?,?,?,?)";try(Connection c=db.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setString(1,p.getCategory());s.setString(2,p.getName());s.setString(3,p.getDescription());s.setBigDecimal(4,p.getPrice());s.setString(5,p.getImage());return s.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean update(Product p){String sql="UPDATE product SET category=?,name=?,description=?,price=?,image=? WHERE id=?";try(Connection c=db.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setString(1,p.getCategory());s.setString(2,p.getName());s.setString(3,p.getDescription());s.setBigDecimal(4,p.getPrice());s.setString(5,p.getImage());s.setLong(6,p.getId());return s.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
    public boolean delete(Long id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM product WHERE id=?")){p.setLong(1,id);return p.executeUpdate()>0;}catch(SQLException e){throw new RuntimeException(e);}}
}
