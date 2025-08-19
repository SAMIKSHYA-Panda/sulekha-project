<%@ page contentType="text/html; charset=UTF-8" language="java"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>

<!DOCTYPE html>
<f:view>
	<html>
<head>
<meta charset="UTF-8" />
<title>Patient Registration</title>
<style>
html, body {
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	background-color: #f4f8fb;
	margin: 0;
	padding: 0;
}

/* Back button fixed top-left */
.back-button {
	position: fixed;
	top: 20px;
	left: 20px;
	width: auto;
	padding: 10px 20px;
	background-color: #ddd;
	color: #333;
	border: none;
	border-radius: 6px;
	font-size: 14px;
	font-weight: 600;
	cursor: pointer;
	transition: background-color 0.3s ease;
}

.back-button:hover {
	background-color: #bbb;
}

.form-container {
	max-width: 740px;
	margin: 80px auto 40px auto; /* leave space for back button */
	background-color: #ffffff;
	padding: 40px 35px;
	border-radius: 20px;
	box-shadow: 0 10px 30px rgba(0, 77, 102, 0.2);
}

h2 {
	text-align: center;
	color: #004d66;
	margin-bottom: 30px;
}

.form-row {
	display: flex;
	flex-wrap: wrap;
	gap: 20px;
	margin-bottom: 20px;
}

.form-group {
	flex: 1 1 48%;
	display: flex;
	flex-direction: column;
}

label {
	font-weight: bold;
	margin-bottom: 6px;
}

input, select, textarea {
	padding: 10px;
	font-size: 14px;
	border: 1px solid #ccc;
	border-radius: 6px;
}

input:focus, select:focus, textarea:focus {
	border-color: #3399cc;
	outline: none;
}

.form-button {
	width: 100%;
	padding: 14px;
	background-color: #004d66;
	color: white;
	border: none;
	border-radius: 8px;
	font-size: 16px;
	margin-top: 25px;
	cursor: pointer;
}

.form-button:hover {
	background-color: #006b8f;
}

.error-message {
	color: red;
	font-size: 12px;
	margin-top: 4px;
}
</style>
</head>
<body>

	<!-- Back Button Fixed Top-Left -->
	<h:form id="backForm">
		<h:commandButton value="Back to Login"
			action="#{recipientEnrollmentController.resetAndGoToLogin}"
			styleClass="back-button" />
	</h:form>

	<div class="form-container">
		<h:form id="form">

			<h2>Patient Sign Up</h2>

			<h:messages globalOnly="true" layout="list"
				styleClass="error-message" />

			<!-- First Name and Last Name -->
			<div class="form-row">
				<div class="form-group">
					<label>First Name: <span style="color: red">*</span></label>
					<h:inputText id="firstName"
						value="#{recipientEnrollmentController.recipient.firstName}" />
					<h:message for="firstName" styleClass="error-message" />
				</div>

				<div class="form-group">
					<label>Last Name: <span style="color: red">*</span></label>
					<h:inputText id="lastName"
						value="#{recipientEnrollmentController.recipient.lastName}" />
					<h:message for="lastName" styleClass="error-message" />
				</div>
			</div>

			<!-- Username and Email -->
			<div class="form-row">
				<div class="form-group">
					<label>User Name: <span style="color: red">*</span></label>
					<h:inputText id="userName"
						value="#{recipientEnrollmentController.recipient.userName}" />
					<h:message for="userName" styleClass="error-message" />
				</div>
				<div class="form-group">
					<label>Email: <span style="color: red">*</span></label>
					<h:inputText id="email"
						value="#{recipientEnrollmentController.recipient.email}" />
					<h:message for="email" styleClass="error-message" />
				</div>
			</div>

			<!-- Mobile and Gender -->
			<div class="form-row">
				<div class="form-group">
					<label>Mobile: <span style="color: red">*</span></label>
					<h:inputText id="mobile"
						value="#{recipientEnrollmentController.recipient.mobile}"
						maxlength="10"
						onkeypress="return event.charCode >= 48 && event.charCode <= 57" />
					<h:message for="mobile" styleClass="error-message" />
				</div>

				<div class="form-group">
					<label>Gender: <span style="color: red">*</span></label>
					<h:selectOneMenu id="gender"
						value="#{recipientEnrollmentController.recipient.gender}">
						<f:selectItem itemLabel="--Select--" itemValue="" />
						<f:selectItem itemLabel="Male" itemValue="MALE" />
						<f:selectItem itemLabel="Female" itemValue="FEMALE" />
					</h:selectOneMenu>
					<h:message for="gender" styleClass="error-message" />
				</div>
			</div>

			<!-- DOB and Address -->
			<div class="form-row">
				<div class="form-group">
					<label>Date of Birth:<span style="color: red">*</span></label>
					<h:inputText id="dob"
						value="#{recipientEnrollmentController.recipient.dob}"
						styleClass="date-input">
						<f:convertDateTime pattern="yyyy-MM-dd" />
					</h:inputText>
					<h:message for="dob" styleClass="error-message" />
				</div>

				<div class="form-group">
					<label>Address:<span style="color: red">*</span></label>
					<h:inputTextarea id="address"
						value="#{recipientEnrollmentController.recipient.address}" />
					<h:message for="address" styleClass="error-message" />
				</div>
			</div>

			<!-- Submit Button -->
			<h:commandButton value="Register Patient"
				action="#{recipientEnrollmentController.signUp}"
				styleClass="form-button" />

		</h:form>
	</div>

	<!-- JS to convert dob field to calendar -->
	<script>
		window.addEventListener('load', function() {
			var dobInput = document.getElementById('form:dob');
			if (dobInput) {
				dobInput.setAttribute('type', 'date');
				dobInput.setAttribute('min', '1950-01-01');
				dobInput.setAttribute('max', '2025-12-31');
			}
		});
	</script>

</body>
	</html>
</f:view>