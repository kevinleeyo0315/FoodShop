<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
    <meta charset="UTF-8">
    <title>我的訂單</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<main class="simple order-page">
    <a class="back" href="${pageContext.request.contextPath}/user/center">← 會員中心</a>
    <h1>我的訂單</h1>

    <c:if test="${empty orders}">
        <div class="empty">目前沒有訂單。</div>
    </c:if>

    <div class="order-list">
        <c:forEach var="o" items="${orders}">
            <details class="order-card order-card-detail">
                <summary class="order-summary">
                    <b>訂單 #${o.id}</b>
                    <span>${o.orderTime}</span>
                    <span class="order-status">${o.status}</span>
                    <strong>NT$ ${o.totalPrice}</strong>
                    <span class="order-toggle">查看明細</span>
                </summary>

                <div class="order-items-panel">
                    <div class="order-items-head">
                        <span>商品名稱</span>
                        <span>單價</span>
                        <span>數量</span>
                        <span>小計</span>
                    </div>

                    <c:set var="items" value="${orderItemsByOrderId[o.id]}" />
                    <c:choose>
                        <c:when test="${empty items}">
                            <div class="order-items-empty">此訂單目前沒有可顯示的商品明細。</div>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="i" items="${items}">
                                <div class="order-item-row">
                                    <span><b>${i.productName}</b></span>
                                    <span>NT$ ${i.productPrice}</span>
                                    <span>× ${i.quantity}</span>
                                    <strong>NT$ ${i.subtotal}</strong>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>

                    <div class="order-detail-footer">
                        <a class="order-detail-link" href="${pageContext.request.contextPath}/orders/${o.id}">開啟完整訂單頁</a>
                        <div>訂單總額 <strong>NT$ ${o.totalPrice}</strong></div>
                    </div>
                </div>
            </details>
        </c:forEach>
    </div>
</main>
</body>
</html>
