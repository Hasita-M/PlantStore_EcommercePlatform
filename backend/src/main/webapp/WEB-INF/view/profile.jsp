<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<head>
    <title>My Profile - PlantStore</title>
    <link rel="stylesheet" href="/css/style.css">

    <style>
        .profile-container {
            max-width: 950px;
            margin: 30px auto 100px;
            padding: 20px;
        }

        .profile-section {
            background: #f5f0e5;
            padding: 24px;
            margin-bottom: 20px;
            border-radius: 8px;
        }

        .profile-section h2 {
            color: #315b35;
            margin-top: 0;
        }

        .profile-grid {
            display: grid;
            grid-template-columns: repeat(
                auto-fit, minmax(220px, 1fr)
            );
            gap: 15px;
        }

        .profile-table {
            width: 100%;
            border-collapse: collapse;
        }

        .profile-table th,
        .profile-table td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #ccc;
        }

        .profile-form label {
            display: flex;
            flex-direction: column;
            gap: 6px;
        }

        .profile-form input,
        .profile-form select {
            padding: 10px;
            border: 1px solid #aaa;
            border-radius: 4px;
        }

        .profile-button {
            background: #315b35;
            color: white;
            padding: 10px 20px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            margin-top: 15px;
        }

        .profile-success {
            color: #315b35;
        }

        .profile-error {
            color: #b00020;
        }

        .profile-table-wrapper {
            overflow-x: auto;
        }
    </style>
</head>

<body>

<div class="profile-container">

    <h1>My Profile</h1>

    <c:if test="${not empty success}">
        <p class="profile-success">
            <c:out value="${success}" />
        </p>
    </c:if>

    <c:if test="${not empty error}">
        <p class="profile-error">
            <c:out value="${error}" />
        </p>
    </c:if>

    <section class="profile-section">

        <h2>Account Details</h2>

        <div class="profile-grid">

            <p>
                <strong>First Name:</strong>
                <c:out value="${customer.firstName}" />
            </p>

            <p>
                <strong>Last Name:</strong>
                <c:out value="${customer.lastName}" />
            </p>

            <p>
                <strong>Email:</strong>
                <c:out value="${customer.email}" />
            </p>

            <p>
                <strong>Phone:</strong>
                <c:out value="${customer.phone}" />
            </p>

        </div>

    </section>

    <section class="profile-section">

        <h2>Past Orders</h2>

        <c:choose>

            <c:when test="${empty orders}">
                <p>You have not placed any orders yet.</p>
            </c:when>

            <c:otherwise>

                <div class="profile-table-wrapper">

                    <table class="profile-table">

                        <thead>
                            <tr>
                                <th>Order Number</th>
                                <th>Order Date</th>
                                <th>Total</th>
                                <th>Order Status</th>
                                <th>Payment Status</th>
                            </tr>
                        </thead>

                        <tbody>

                            <c:forEach var="order" items="${orders}">

                                <tr>
                                    <td>
                                        <c:out value="${order.orderNumber}" />
                                    </td>

                                    <td>
                                        <c:out value="${order.createdAt}" />
                                    </td>

                                    <td>
                                        $<c:out value="${order.totalAmount}" />
                                    </td>

                                    <td>
                                        <c:out value="${order.orderStatus}" />
                                    </td>

                                    <td>
                                        <c:out value="${order.paymentStatus}" />
                                    </td>
                                </tr>

                            </c:forEach>

                        </tbody>

                    </table>

                </div>

            </c:otherwise>

        </c:choose>

    </section>

    <section class="profile-section">

        <h2>Saved Payment Cards</h2>

        <c:choose>

            <c:when test="${empty paymentMethods}">
                <p>No saved payment cards.</p>
            </c:when>

            <c:otherwise>

                <div class="profile-table-wrapper">

                    <table class="profile-table">

                        <thead>
                            <tr>
                                <th>Cardholder</th>
                                <th>Card Type</th>
                                <th>Card Number</th>
                                <th>Expiry</th>
                                <th>Default</th>
                            </tr>
                        </thead>

                        <tbody>

                            <c:forEach
                                var="card"
                                items="${paymentMethods}">

                                <tr>

                                    <td>
                                        <c:out value="${card.cardholderName}" />
                                    </td>

                                    <td>
                                        <c:out value="${card.cardType}" />
                                    </td>

                                    <td>
                                        **** <c:out value="${card.cardLastFour}" />
                                    </td>

                                    <td>
                                        <c:out value="${card.expiryMonth}" />
                                        /
                                        <c:out value="${card.expiryYear}" />
                                    </td>

                                    <td>
                                        ${card.isDefault ? 'Yes' : 'No'}
                                    </td>

                                </tr>

                            </c:forEach>

                        </tbody>

                    </table>

                </div>

            </c:otherwise>

        </c:choose>

        <h3>Add Payment Card</h3>

        <p>
            Mock payment only.
            Please do not enter real credit card information.
        </p>

        <form:form
            action="/profile/payment-methods"
            method="post"
            cssClass="profile-form">

            <div class="profile-grid">

                <label>
                    Cardholder Name

                    <input
                        type="text"
                        name="cardholderName"
                        maxlength="200"
                        required>
                </label>

                <label>
                    Card Type

                    <select name="cardType" required>
                        <option value="VISA">Visa</option>
                        <option value="MASTERCARD">Mastercard</option>
                        <option value="AMEX">American Express</option>
                    </select>
                </label>

                <label>
                    Last Four Digits

                    <input
                        type="text"
                        name="cardLastFour"
                        inputmode="numeric"
                        pattern="[0-9]{4}"
                        maxlength="4"
                        placeholder="4242"
                        required>
                </label>

                <label>
                    Expiry Month

                    <select name="expiryMonth" required>

                        <c:forEach var="month" begin="1" end="12">

                            <option value="${month}">
                                ${month}
                            </option>

                        </c:forEach>

                    </select>
                </label>

                <label>
                    Expiry Year

                    <input
                        type="number"
                        name="expiryYear"
                        min="2000"
                        max="2100"
                        placeholder="2030"
                        required>
                </label>

            </div>

            <button class="profile-button" type="submit">
                Save Card
            </button>

        </form:form>

    </section>

    <section class="profile-section">

        <form:form action="/logout" method="post">

            <button class="profile-button" type="submit">
                Log Out
            </button>

        </form:form>

    </section>

</div>

<div class="menuBar">
    <a href="/products">Browse</a>
    <a href="/cart">Cart</a>
    <a href="/profile">Profile</a>
</div>

</body>
</html>