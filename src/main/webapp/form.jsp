
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Open Account - NextByte Bank</title>
    <link rel="stylesheet" href="resources/css/style.css">
</head>
<body>
<div class="container">

    <div class="header">
        <img src="resources/images/NextByte_Logo.png"
             alt="NextByte Logo" class="logo">
        <h2>
            <c:out value="${param.bank eq 'hdfc' ? 'HDFC Bank Account Form' : 'SBI Bank Account Form'}"/>
        </h2>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="error-banner">
            <strong>Error:</strong> ${errorMessage}
        </div>
    </c:if>

    <form action="openAccount" method="POST">

        <input type="hidden" name="bankType" value="${param.bank}">

        <div class="form-group">
            <label>Customer Type:</label>
            <select name="customerMode" id="customerMode"
                    onchange="toggleCustomerFields()" required>
                <option value="NEW">New Customer</option>
                <option value="EXISTING">Existing Customer</option>
            </select>
        </div>

        <div id="newCustomerFields">

            <div class="form-group">
                <label>Full Name:</label>
                <input type="text" name="fullName"
                       placeholder="Enter full name">
            </div>

            <div class="form-group">
                <label>Date of Birth:</label>
                <input type="date" name="dob">
            </div>

            <div class="form-group">
                <label>Contact Number:</label>
                <input type="tel" name="contactNumber"
                       placeholder="9876543210">
            </div>

        </div>

        <div class="form-group">
            <label>Email Address:</label>
            <input type="email" name="email" required
                   placeholder="name@example.com">
        </div>

        <div class="form-group">
            <label>Password:</label>
            <input type="password" name="password"
                   required minlength="8"
                   placeholder="Enter your password">
        </div>

        <div class="form-group">
            <label>Account Type:</label>
            <select name="accountType" required>
                <option value="">Select Account Type</option>
                <option value="SAVINGS">Savings Account</option>
                <option value="CURRENT">Current Account</option>
            </select>
        </div>

        <div class="form-group">
            <label>Initial Deposit Amount (₹):</label>
            <input type="number" step="0.01" min="0"
                   name="balanceAmount" required placeholder="5000">
        </div>

        <button type="submit" class="btn">
            Submit & Open Account
        </button>

    </form>

    <a href="index.html" class="back-link">← Back to Home</a>

</div>

<script>
    function toggleCustomerFields() {
        const mode = document.getElementById("customerMode").value;
        const fields = document.getElementById("newCustomerFields");
        const inputs = fields.querySelectorAll("input");

        const isNew = mode === "NEW";

        fields.style.display = isNew ? "block" : "none";

        inputs.forEach(input => {
            input.required = isNew;
            input.disabled = !isNew;
        });
    }

    toggleCustomerFields();
</script>

</body>
</html>
