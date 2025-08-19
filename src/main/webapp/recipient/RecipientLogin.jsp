<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsf/html" prefix="h"%>
<%@ taglib uri="http://java.sun.com/jsf/core" prefix="f"%>

<!DOCTYPE html>
<f:view>
	<html>
<head>
<meta charset="UTF-8" />
<title>Login - HealthSure</title>
<style>
body {
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	background-color: #f4f8fb;
	margin: 0;
	padding: 0;
	display: flex;
	align-items: center;
	justify-content: center;
	height: 100vh;
}

.container {
	width: 100%;
	max-width: 600px;
	background-color: #ffffff;
	padding: 50px 50px;
	border-radius: 16px;
	box
	,
	0.15);
}

h2 {
	text-align: center;
	color: #004d66;
	margin-bottom: 30px;
	font-size: 26px;
}

label {
	display: block;
	margin-bottom: 6px;
	font-weight: 600;
	color: #2c3e50;
}

input[type="text"], input[type="password"] {
	width: 100%;
	padding: 12px 14px;
	margin-bottom: 8px;
	border: 1px solid #cfd8dc;
	border-radius: 6px;
	font-size: 15px;
	background-color: #fdfefe;
}

.home-link {
	position: absolute;
	top: 20px;
	left: 20px;
	font-size: 14px;
	font-weight: bold;
}

.home-link a {
	color: #004d66;
	text-decoration: none;
}

.home-link a:hover {
	text-decoration: underline;
}

input[readonly], input[disabled] {
	background-color: #f2f2f2;
	color: #666;
	cursor: not-allowed;
}

.btn {
	background-color: #004d66;
	color: white;
	padding: 14px;
	width: 100%;
	border: none;
	border-radius: 6px;
	font-size: 17px;
	cursor: pointer;
	margin-top: 12px;
	font-weight: bold;
	transition: background-color 0.3s ease;
}

.btn:hover {
	background-color: #006b8f;
}

.error-message {
	color: #d9534f;
	font-size: 13px;
	margin: 0;
	display: block;
}

.error-holder {
	height: 18px;
	overflow: hidden;
	display: block;
	margin-bottom: 8px;
}

.forgot-link {
	margin-top: 16px;
	text-align: center;
	font-size: 14px;
}

.forgot-link a {
	color: #008080;
	text-decoration: underline;
	font-weight: 600;
	font-size: inherit;
}
</style>
</head>
<body>

	<div class="home-link">
		<h:form>
			<h:commandLink value="Home"
				action="#{recipientEnrollmentController.resetAllFieldsAndGoHome}" />
		</h:form>
	</div>

	<h:form id="form">
		<div class="container">
			<h2>Login to HealthSure</h2>

			<!-- Username -->
			<label for="userName">User name</label>
			<h:inputText id="userName"
				value="#{recipientEnrollmentController.userName}"
				readonly="#{recipientEnrollmentController.userNameReadonly}" />
			<div class="error-holder">
				<h:message for="userName" styleClass="error-message" />
			</div>

			<!-- Password -->
			<label for="password">Password</label>
			<h:inputSecret id="password"
				value="#{recipientEnrollmentController.password}" />
			<div class="error-holder">
				<h:message for="password" styleClass="error-message" />
			</div>

			<!-- Login Button -->
			<h:commandButton value="Login"
				action="#{recipientEnrollmentController.login}" styleClass="btn" />

			<!-- Global Error -->
			<div class="error-holder">
				<h:messages globalOnly="true" styleClass="error-message" />
			</div>



			<!-- Login with OTP link -->
			<div class="forgot-link">
				<h:outputLink value="LoginWithOtp.jsf">
		Login with OTP 
	</h:outputLink>
			</div>



			<div class="forgot-link">
				<h:commandLink value="New user? Sign Up"
					action="#{recipientEnrollmentController.getNull}" />
			</div>
		</div>

	</h:form>




</body>
	</html>
</f:view>
