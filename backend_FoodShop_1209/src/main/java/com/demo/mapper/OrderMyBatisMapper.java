package com.demo.mapper;
import com.demo.entity.Order;
import java.util.*;
import org.apache.ibatis.annotations.*;
/** MyBatis 的 Order SQL 對應介面；方法名稱必須與 XML 的 id 相同。 */
@Mapper
public interface OrderMyBatisMapper {
 /** 查詢資料表中的全部資料。 */
  List<Order> findAll();
 /** 依主鍵 ID 查詢一筆資料。 */
  Optional<Order> findById(@Param("id") Long id);
 /** 計算資料表總筆數。 */
  long count();
 /** 查詢全部訂單，依下單時間由舊到新排列。 */
  List<Order> findAllByOrderByOrderTimeAsc();
 /** 查詢指定使用者訂單，依時間由舊到新排列。 */
  List<Order> findByUserIdOrderByOrderTimeAsc(@Param("userId") Long userId);
 /** 查詢指定使用者的全部訂單。 */
  List<Order> findByUserId(@Param("userId") Long userId);
 /** DAO 會把 keyword、offset、size 帶到 XML 的 findAdminPage SQL。 */
 List<Order> findAdminPage(@Param("keyword") String keyword,
      @Param("offset") int offset, @Param("size") int size);
 /** DAO 會把 keyword 帶到 XML 的 countAdminPage SQL。 */
 long countAdminPage(@Param("keyword") String keyword);
 /** 執行 INSERT，並將自動產生的 ID 回填至物件。 */
 int insert(Order value);
 /** 依物件 ID 執行 UPDATE。 */
 int update(Order value);
 /** 依主鍵 ID 刪除資料。 */
  int deleteById(@Param("id") Long id);
 Optional<Order> findByIdAndUserId(Long orderId, Long userId);
}
