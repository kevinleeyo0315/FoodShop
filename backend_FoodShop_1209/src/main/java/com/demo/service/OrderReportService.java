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

import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.List;
import java.util.Map;

/**
 * 用途：
 * 將目前登入使用者的全部訂單與商品明細製作成一份 PDF。
 *
 * 查詢流程：
 * Controller → Service → DAO → MyBatis → Mapper XML → MySQL
 */
@Service
public class OrderReportService {

    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final UserDao userDao;

    public OrderReportService(
            @Qualifier("myBatisOrderDao") OrderDao orderDao,
            @Qualifier("myBatisOrderItemDao") OrderItemDao orderItemDao,
            @Qualifier("myBatisUserDao") UserDao userDao) {
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.userDao = userDao;
    }

    /**
     * 產生目前登入使用者的全部訂單明細 PDF。
     *
     * @param userId 目前登入使用者的編號
     * @return PDF 二進位資料
     */
    @Transactional(readOnly = true)
    public byte[] generateAllOrdersPdf(Long userId)
            throws JRException {

        JasperPrint print = null;

        List<Order> orders = new ArrayList<>();
        List<Map<String, ?>> reportRows =
                new ArrayList<>();

        try {
            // =====================================
            // 步驟 1：檢查登入者
            // =====================================
            System.out.println(
                    "[全部訂單 PDF 步驟 1] 檢查登入使用者"
            );

            if (userId == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "請先登入"
                );
            }

            User user = userDao.findById(userId)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.UNAUTHORIZED,
                                    "找不到登入帳號，請重新登入"
                            )
                    );

            String customerName;

            if (user.getName() == null ||
                    user.getName().isBlank()) {

                customerName = user.getUsername();

            } else {
                customerName = user.getName();
            }

            // =====================================
            // 步驟 2：查詢登入者的全部訂單
            // =====================================
            System.out.println(
                    "[全部訂單 PDF 步驟 2] 查詢使用者全部訂單"
            );

            List<Order> queryOrders =
                    orderDao.findByUserId(userId);

            if (queryOrders != null) {
                orders.addAll(queryOrders);
            }

            // 訂單依下單時間升冪；時間相同時依訂單編號升冪。
            orders.sort(
                    Comparator.comparing(
                            Order::getOrderTime,
                            Comparator.nullsLast(
                                    Comparator.naturalOrder()
                            )
                    ).thenComparing(
                            Order::getId,
                            Comparator.nullsLast(
                                    Comparator.naturalOrder()
                            )
                    )
            );

            System.out.println(
                    "[全部訂單 PDF 步驟 2] 共查到 "
                            + orders.size() + " 筆訂單"
            );

            if (orders.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "目前沒有可以下載的訂單"
                );
            }

            // =====================================
            // 步驟 3：組合每筆訂單的商品明細
            // =====================================
            System.out.println(
                    "[全部訂單 PDF 步驟 3] 組合全部商品明細"
            );

            DateTimeFormatter timeFormat =
                    DateTimeFormatter.ofPattern(
                            "yyyy-MM-dd HH:mm:ss"
                    );

            for (Order order : orders) {

                List<OrderItem> orderItems =
                        new ArrayList<>();

                List<OrderItem> queryItems =
                        orderItemDao.findByOrderId(
                                order.getId()
                        );

                if (queryItems != null) {
                    orderItems.addAll(queryItems);
                }

                orderItems.sort(
                        Comparator.comparing(
                                OrderItem::getId,
                                Comparator.nullsLast(
                                        Comparator.naturalOrder()
                                )
                        )
                );

                StringBuilder detail =
                        new StringBuilder();

                BigDecimal orderTotal =
                        BigDecimal.ZERO;

                for (OrderItem item : orderItems) {

                    BigDecimal subtotal =
                            item.getSubtotal();

                    if (subtotal == null) {
                        subtotal = BigDecimal.ZERO;
                    }

                    orderTotal =
                            orderTotal.add(subtotal);

                    if (detail.length() > 0) {
                        detail.append("\n");
                    }

                    detail.append(
                            item.getProductName()
                    );

                    detail.append(" × ");
                    detail.append(item.getQuantity());

                    detail.append("，單價 NT$ ");
                    detail.append(
                            item.getProductPrice()
                                    .setScale(
                                            2,
                                            RoundingMode.HALF_UP
                                    )
                                    .toPlainString()
                    );

                    detail.append("，小計 NT$ ");
                    detail.append(
                            subtotal.setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            ).toPlainString()
                    );
                }

                if (detail.length() == 0) {
                    detail.append("（無商品明細）");
                }

                // 每筆訂單的商品後面顯示訂單總計。
                detail.append("\n訂單總計：NT$ ");

                detail.append(
                        orderTotal.setScale(
                                2,
                                RoundingMode.HALF_UP
                        ).toPlainString()
                );

                Map<String, Object> row =
                        new HashMap<>();

                row.put(
                        "order_id",
                        order.getId()
                );

                row.put(
                        "name",
                        customerName
                );

                row.put(
                        "order_time",
                        order.getOrderTime() == null
                                ? ""
                                : order.getOrderTime()
                                        .format(timeFormat)
                );

                row.put(
                        "order_item",
                        detail.toString()
                );

                reportRows.add(row);

                System.out.println(
                        "[全部訂單 PDF 步驟 3] 訂單 "
                                + order.getId()
                                + " 組合完成，總計 NT$ "
                                + orderTotal.toPlainString()
                );

                // 清除目前迴圈的商品集合。
                orderItems.clear();
            }

            // =====================================
            // 步驟 4：讀取並編譯 JRXML
            // =====================================
            System.out.println(
                    "[全部訂單 PDF 步驟 4] 編譯 JRXML"
            );

            /*
             * try-with-resources：
             * 無論成功或失敗，都會關閉 InputStream
             * 和 ByteArrayOutputStream。
             */
            try (
                    InputStream jrxmlStream =
                            getClass().getResourceAsStream(
                                    "/reports/OrderItemReport.jrxml"
                            );

                    ByteArrayOutputStream outputStream =
                            new ByteArrayOutputStream()
            ) {
                if (jrxmlStream == null) {
                    throw new JRException(
                            "找不到 "
                            + "src/main/resources/reports/"
                            + "OrderItemReport.jrxml"
                    );
                }

                JasperReport report =
                        JasperCompileManager.compileReport(
                                jrxmlStream
                        );

                Map<String, Object> parameters =
                        new HashMap<>();

                parameters.put(
                        "ReportTitle",
                        "全部購物訂單明細"
                );

                parameters.put(
                        "EmptyMessage",
                        ""
                );

                JRMapCollectionDataSource dataSource =
                        new JRMapCollectionDataSource(
                                reportRows
                        );

                print =
                        JasperFillManager.fillReport(
                                report,
                                parameters,
                                dataSource
                        );

                System.out.println(
                        "[全部訂單 PDF 步驟 4] "
                        + "版型與資料填入完成，共 "
                        + print.getPages().size()
                        + " 頁"
                );

                // =================================
                // 步驟 5：輸出至記憶體
                // =================================
                System.out.println(
                        "[全部訂單 PDF 步驟 5] "
                        + "輸出記憶體 PDF"
                );

                JasperExportManager
                        .exportReportToPdfStream(
                                print,
                                outputStream
                        );

                byte[] pdfBytes =
                        outputStream.toByteArray();

                System.out.println(
                        "[全部訂單 PDF 步驟 5] "
                        + "PDF 產生完成，共 "
                        + pdfBytes.length
                        + " bytes"
                );

                /*
                 * pdfBytes 必須先回傳給 Controller，
                 * 所以不能在這裡清零。
                 *
                 * HTTP 回應完成且不再被引用後，
                 * JVM 會自動回收。
                 */
                return pdfBytes;
            }

        } catch (ResponseStatusException e) {
            throw e;

        } catch (IOException e) {
            throw new JRException(
                    "關閉或讀取報表串流失敗",
                    e
            );

        } finally {
            // =====================================
            // 步驟 6：後端清理暫存資料
            // =====================================
            if (print != null &&
                    print.getPages() != null) {

                print.getPages().clear();
            }

            reportRows.clear();
            orders.clear();

            System.out.println(
                    "[全部訂單 PDF 步驟 6] "
                    + "串流與報表暫存集合清理完成"
            );

            /*
             * 不使用 System.gc()。
             * Java 會在物件不再被引用時自動回收記憶體。
             */
        }
    }
}
