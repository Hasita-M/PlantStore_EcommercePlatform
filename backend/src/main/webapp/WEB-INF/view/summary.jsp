<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title>Order Summary</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <h1>Your Order is Placed!</h1>

  <c:forEach var="item" items="${items}">
    <div class="rows">
        <img src="${item.product.imageUrl}">
        <div>
            <h3>${item.productName}</h3>
            <p>Qty ${item.quantity}</p>
            <p>$${item.unitPrice}</p>
        </div>
    </div>
  </c:forEach>

  <div class="final-bottom">
      <h3>Total Price: $${total}</h3>
      <p>Ship to: ${order.shippingStreet}, ${order.shippingCity}</p>
      <form action="/products">
        <button class="continue">Continue shopping</button>
      </form>
      <form:form action="/logout" method="post">
        <button>Sign out</button>
      </form:form>
  </div>

  <div class="menuBar">
    <a href="/products">Browse</a>
    <a href="/cart">Cart</a>
    <a href="/profile">Profile</a>
  </div>
</body>
</html>