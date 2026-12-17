<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head>
    <title>Account Page</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>

    <div class="login">
        <div>
            <h2>Log in</h2>
            <form:form action="/login" method="post">
                Email: <input type="email" name="email" required><br>
                Password: <input type="password" name="password" required><br>
                <button>Log in</button>
            </form:form>
        </div>

        <div>
            <h2>Create account</h2>
            <form:form action="/register" method="post">
                First name: <input type="text" name="firstName" required><br>
                Last name: <input type="text" name="lastName" required><br>
                Email: <input type="email" name="email" required><br>
                Password: <input type="password" name="password" required><br>
                Phone: <input type="number" name="phone" required><br>
                <button>Register</button>
            </form:form>
        </div>
    </div>
    <h4 class="statusMessage">${status}</h4>
    <div class="menuBar">
        <a href="/products">Browse</a>
        <a href="/cart">Cart</a>
        <a href="/profile">Profile</a>
    </div>

</body>
</html>