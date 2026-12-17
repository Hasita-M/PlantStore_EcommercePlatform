<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
  <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <a href="/products">Back to browse</a>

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
         <input type="number" value="1" min="1" max="${product.stockQuantity}">
         <button type="button">Add to cart</button>
        </c:if>
        <c:if test="${product.stockQuantity == 0}">
            <p>Sold out</p>
        </c:if>

        <p>${product.description}</p>
    </div>
  </div>
</body>
</html>
