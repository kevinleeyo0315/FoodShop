package com.demo.mapper;
import com.demo.entity.OrderItem;
import java.util.*;
import org.apache.ibatis.annotations.*;
/** MyBatis 的 OrderItem SQL 對應介面；方法名稱必須與 XML 的 id 相同。 */
@Mapper
public interface OrderItemMyBatisMapper {
 /** 查詢資料表中的全部資料。 */
  List<OrderItem> findAll();
 /** 依主鍵 ID 查詢一筆資料。 */
  Optional<OrderItem> findById(@Param("id") Long id);
 /** 計算資料表總筆數。 */
  long count();
 /** 依訂單編號查詢該訂單的所有商品明細。 */
  List<OrderItem> findByOrderId(@Param("orderId") Long orderId);
 /** 執行 INSERT，並將自動產生的 ID 回填至物件。 */
 int insert(OrderItem value);
 /** 依物件 ID 執行 UPDATE。 */
 int update(OrderItem value);
 /** 依主鍵 ID 刪除資料。 */
  int deleteById(@Param("id") Long id);
}