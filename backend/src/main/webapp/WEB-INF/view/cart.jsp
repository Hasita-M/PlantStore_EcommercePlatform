<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title>My Cart</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <h1>My Cart</h1>

  <c:forEach var="item" items="${list}">
    <div class="rows">
        <img src="${item.imageUrl}">
        <div>
            <h3>${item.name}</h3>
            <p>${item.brand}</p>
            <p>${item.price}</p>

            <form:form action="/cart/update" method="post">
              <input type="hidden" name="productId" value="${item.id}">
              Qty <input type="number" name="quantity" value="${cart[item.id]}" min="1" max="${item.stockQuantity}">
              <button type="submit">Update</button>
            </form:form>

            <form:form action="/cart/remove" method="post">
              <input type="hidden" name="productId" value="${item.id}">
              <button type="submit" class="delete">Delete</button>
            </form:form>
         </div>
    </div>
  </c:forEach>

  <c:if test="${list.size() == 0}">
      <p>Your cart is empty.</p>
  </c:if>

  <div class="final-bottom">
      <h3>Total Price: $${total}</h3>
      <form action="/products">
        <button class="continue">Continue shopping</button>
      </form>
      <form action="/checkout">
          <button class="checkout">Checkout</button>
      </form>
  </div>

  <div class="menuBar">
    <a href="/products">Browse</a>
    <a href="/cart">Cart</a>
    <a href="/profile">Profile</a>
  </div>
</body>
</html>