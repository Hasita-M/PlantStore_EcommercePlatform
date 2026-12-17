<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
    <title>Checkout</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <h2 class="checkout-title">Checkout</h2>

    <div class="checkout-box">
        <form:form id="order" action="/checkout" method="post">
            Full name: <input type="text" name="name" required><br>
            Street: <input type="text" name="street" required><br>
            City: <input type="text" name="city" required><br>
            Province: <input type="text" name="province" required><br>
            Postal code: <input type="text" name="postalCode" required><br>
            Card type:
            <select name="cardOpt">
                <option value="cc">Credit</option>
                <option value="db">Debit</option>
            </select><br>
            Card number: <input type="text" name="cardNumber" required><br>
        </form:form>

        <div class="buttons">
            <form action="/cart">
                <button class="continue">Go back</button>
            </form>
            <button class="checkout" form="order">Confirm Order</button>
        </div>

        <p class="statusMessage">${status}</p>

        <div class="menuBar">
            <a href="/products">Browse</a>
            <a href="/cart">Cart</a>
            <a href="/profile">Profile</a>
        </div>
    </div>
</body>
</html>