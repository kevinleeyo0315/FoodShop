package com.demo.dao.impl;
import com.demo.dao.OrderDao;
import com.demo.entity.*;
import com.demo.util.DBConnection;
import org.springframework.stereotype.Repository;
import java.sql.*; import java.util.*;
@Repository
public class OrderDaoImpl implements OrderDao {
    private final DBConnection db; public OrderDaoImpl(DBConnection db){this.db=db;}
    public Long createOrder(Order order,List<CartItem> items){
        Connection c=null; try{c=db.getConnection();c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO orders(user_id,order_time,total_price,status) VALUES(?,NOW(),?,?)",Statement.RETURN_GENERATED_KEYS)){
                p.setLong(1,order.getUserId());p.setBigDecimal(2,order.getTotalPrice());p.setString(3,order.getStatus());p.executeUpdate();
                try(ResultSet keys=p.getGeneratedKeys()){if(!keys.next())throw new SQLException("無法取得訂單編號");long oid=keys.getLong(1);
                    try(PreparedStatement ip=c.prepareStatement("INSERT INTO order_item(order_id,product_id,product_name,product_price,quantity) VALUES(?,?,?,?,?)")){
                        for(CartItem ci:items){ip.setLong(1,oid);ip.setLong(2,ci.getProduct().getId());ip.setString(3,ci.getProduct().getName());ip.setBigDecimal(4,ci.getProduct().getPrice());ip.setInt(5,ci.getQuantity());ip.addBatch();}ip.executeBatch();}
                    c.commit();return oid;}}
        }catch(SQLException e){if(c!=null)try{c.rollback();}catch(SQLException ignored){}throw new RuntimeException("建立訂單失敗，交易已回滾",e);}finally{if(c!=null)try{c.close();}catch(SQLException ignored){}}
    }
    public List<Order> findByUserId(Long userId){List<Order> list=new ArrayList<>();try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM orders WHERE user_id=? ORDER BY order_time DESC")){p.setLong(1,userId);try(ResultSet r=p.executeQuery()){while(r.next()){Order o=new Order();o.setId(r.getLong("id"));o.setUserId(r.getLong("user_id"));o.setOrderTime(r.getTimestamp("order_time").toLocalDateTime());o.setTotalPrice(r.getBigDecimal("total_price"));o.setStatus(r.getString("status"));list.add(o);}}return list;}catch(SQLException e){throw new RuntimeException(e);}}
    public List<OrderItem> findItemsByOrderId(Long orderId){List<OrderItem> list=new ArrayList<>();try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM order_item WHERE order_id=? ORDER BY id")){p.setLong(1,orderId);try(ResultSet r=p.executeQuery()){while(r.next()){OrderItem i=new OrderItem();i.setId(r.getLong("id"));i.setOrderId(r.getLong("order_id"));i.setProductId(r.getLong("product_id"));i.setProductName(r.getString("product_name"));i.setProductPrice(r.getBigDecimal("product_price"));i.setQuantity(r.getInt("quantity"));list.add(i);}}return list;}catch(SQLException e){throw new RuntimeException(e);}}
}
