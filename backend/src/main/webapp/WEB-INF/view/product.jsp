<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
   <title>Plant Details</title>
  <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <a href="/products">Back</a>

  <h1>${product.name}</h1>

  <div class="product">
     <div class="product-image">
          <img src="${product.imageUrl}">
     </div>

    <div class="details">
        <h3>Brand: ${product.brand}</h3>
        <p>$${product.price}</p>
        <p>${product.stockQuantity} left</p>

        <c:if test="${product.stockQuantity > 0}">
            <form:form action="/cart/add" method="post">
                <input type="hidden" name="productId" value="${product.id}">
                <input type="number" name="quantity" value="1" min="1" max="${product.stockQuantity}">
                <button type="submit">Add to cart</button>
            </form:form>
        </c:if>
        <c:if test="${product.stockQuantity == 0}">
            <p>Sold out</p>
        </c:if>
        <p>${status}</p>
        <p>${product.description}</p>
    </div>
  </div>
  <div class="menuBar">
      <a href="/products">Browse</a>
      <a href="/cart">Cart</a>
      <a href="/profile">Profile</a>
  </div>
</body>
</html>
