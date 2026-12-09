package com.demo.mapper;
import com.demo.entity.Product;
import java.util.*;
import org.apache.ibatis.annotations.*;
/** MyBatis 的 Product SQL 對應介面；方法名稱必須與 XML 的 id 相同。 */
@Mapper
public interface ProductMyBatisMapper {
 /** 查詢資料表中的全部資料。 */
  List<Product> findAll();
 /** 依主鍵 ID 查詢一筆資料。 */
  Optional<Product> findById(@Param("id") Long id);
 /** 計算資料表總筆數。 */
  long count();
 /** 依照商品類別查詢，並按 ID 升冪排列。 */
  List<Product> findByCategoryOrderByIdAsc(@Param("category") String category);
 /** 新增時檢查商品名稱是否已存在。 */
 boolean existsByName(@Param("name") String name);
 /** 修改時排除自己，再檢查商品名稱是否與其他商品重複。 */
 boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);
 /** 執行 INSERT，並將自動產生的 ID 回填至物件。 */
 int insert(Product value);
 /** 依物件 ID 執行 UPDATE。 */
 int update(Product value);
 /** 依主鍵 ID 刪除資料。 */
  int deleteById(@Param("id") Long id);
}
