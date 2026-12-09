package com.demo.mapper;
import com.demo.entity.User;
import java.util.*;
import org.apache.ibatis.annotations.*;
/** MyBatis 的 User SQL 對應介面；方法名稱必須與 XML 的 id 相同。 */
@Mapper
public interface UserMyBatisMapper {
 /** 查詢資料表中的全部資料。 */
  List<User> findAll();
 /** 依主鍵 ID 查詢一筆資料。 */
  Optional<User> findById(@Param("id") Long id);
 /** 計算資料表總筆數。 */
  long count();
 /** 依照登入帳號查詢使用者。 */
  Optional<User> findByUsername(@Param("username") String username);
 /** 判斷帳號是否已經存在。 */
  boolean existsByUsername(@Param("username") String username);
 /** 執行 INSERT，並將自動產生的 ID 回填至物件。 */
 int insert(User value);
 /** 依物件 ID 執行 UPDATE。 */
 int update(User value);
 /** 依主鍵 ID 刪除資料。 */
  int deleteById(@Param("id") Long id);
}