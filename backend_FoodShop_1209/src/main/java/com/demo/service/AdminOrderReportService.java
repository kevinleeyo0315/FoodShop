package com.demo.service;

import com.demo.dao.OrderDao;
import com.demo.dao.OrderItemDao;
import com.demo.dao.UserDao;
import com.demo.entity.Order;
import com.demo.entity.OrderItem;
import com.demo.entity.User;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 管理者全部會員訂單 JasperReports PDF。 */
@Service
public class AdminOrderReportService {
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final UserDao userDao;

    public AdminOrderReportService(
            @Qualifier("myBatisOrderDao") OrderDao orderDao,
            @Qualifier("myBatisOrderItemDao") OrderItemDao orderItemDao,
            @Qualifier("myBatisUserDao") UserDao userDao) {
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.userDao = userDao;
    }

    @Transactional(readOnly = true)
    // 功能：產生報表或權杖內容。
    public byte[] generateAllUsersOrdersPdf() throws JRException {
        List<Order> orders = new ArrayList<>(orderDao.findAllByOrderByOrderTimeAsc());
        if (orders.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "目前沒有可以下載的訂單");
        }

        Map<Long, User> users = new HashMap<>();
        List<Map<String, ?>> rows = new ArrayList<>();
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (Order order : orders) {
            User user = users.computeIfAbsent(order.getUserId(), id -> userDao.findById(id).orElse(null));
            List<OrderItem> items = new ArrayList<>(orderItemDao.findByOrderId(order.getId()));
            items.sort(Comparator.comparing(OrderItem::getId));

            StringBuilder detail = new StringBuilder();
            for (OrderItem item : items) {
                BigDecimal price = item.getProductPrice() == null ? BigDecimal.ZERO : item.getProductPrice();
                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
                if (detail.length() > 0) detail.append("\n");
                detail.append(item.getProductName()).append(" × ").append(item.getQuantity())
                        .append("，單價 NT$ ").append(money(price))
                        .append("，小計 NT$ ").append(money(subtotal));
            }
            if (detail.length() == 0) detail.append("（無商品明細）");
            BigDecimal total = order.getTotalPrice() == null ? BigDecimal.ZERO : order.getTotalPrice();
            detail.append("\n訂單總計：NT$ ").append(money(total));

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("order_id", order.getId());
            row.put("name", user == null ? "會員 #" + order.getUserId() : displayName(user));
            row.put("order_time", order.getOrderTime() == null ? "" : order.getOrderTime().format(timeFormat));
            row.put("order_item", detail.toString());
            rows.add(row);
        }

        try (InputStream jrxml = getClass().getResourceAsStream("/reports/OrderItemReport.jrxml");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (jrxml == null) throw new JRException("找不到 reports/OrderItemReport.jrxml");
            JasperReport report = JasperCompileManager.compileReport(jrxml);
            JasperPrint print = JasperFillManager.fillReport(
                    report,
                    Map.of("ReportTitle", "全部會員訂單明細", "EmptyMessage", ""),
                    new JRMapCollectionDataSource(rows));
            JasperExportManager.exportReportToPdfStream(print, output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new JRException("讀取或關閉報表串流失敗", e);
        }
    }

    // 功能：執行「displayName」這個步驟並回傳處理結果。
    private String displayName(User user) {
        return user.getName() == null || user.getName().isBlank() ? user.getUsername() : user.getName();
    }

    // 功能：執行「money」這個步驟並回傳處理結果。
    private String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
