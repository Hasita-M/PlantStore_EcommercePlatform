<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>Plants Store</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <h1>Plants Store</h1>

  <div class="search">
      <input type="text" name="searchWords" form="filters" placeholder="Search plants"
             value="<c:out value='${param.searchWords}'/>">
      <button type="submit" form="filters">Search</button>
      <a href="/products">Clear all</a>
  </div>


  <form id="filters" class="filters" action="/products" method="get">
      <h3>Filter plants</h3>

      <label for="categoryId">Category</label>
      <select name="categoryId">
          <option value="">All categories</option>
          <c:forEach var="category" items="${categories}">
              <option value="${category.id}"
              <c:if test="${category.id == selectedCategory}">selected</c:if>
              >${category.name}</option>
          </c:forEach>
      </select>
      <label for="brand">Brand</label>
      <select name="brand">
          <option value="">All brands</option>
          <c:forEach var="b" items="${brands}">
              <option value="${b}"
              <c:if test="${b == selectedBrand}">selected</c:if>
              >${b}</option>
          </c:forEach>
      </select>
      <label for="sort">Sort by</label>
      <select name="sort">
          <option value="nameAsc" <c:if test="${selectedSort == 'nameAsc'}">selected</c:if>>Name: A to Z</option>
          <option value="nameDesc" <c:if test="${selectedSort == 'nameDesc'}">selected</c:if>>Name: Z to A</option>
          <option value="priceAsc" <c:if test="${selectedSort == 'priceAsc'}">selected</c:if>>Price: low to high</option>
          <option value="priceDesc" <c:if test="${selectedSort == 'priceDesc'}">selected</c:if>>Price: high to low</option>
      </select>
      <button type="submit">Filter</button>
  </form>

  <div class="container">
    <c:forEach var="product" items="${products}">
        <a class="card" href="/products/${product.id}">
           <img src="${product.imageUrl}">
           <h3>${product.name}</h3>
           <h4>${product.brand}</h4>
           <p>$${product.price}</p>
        </a>
     </c:forEach>
  </div>
  <div class="menuBar">
      <a href="/products">Browse</a>
      <a href="/cart">Cart</a>
      <a href="/profile">Profile</a>
  </div>
</body>
</html>