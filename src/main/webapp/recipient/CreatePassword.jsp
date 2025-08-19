<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsf/core" prefix="f"%>
<%@ taglib uri="http://java.sun.com/jsf/html" prefix="h"%>
<!DOCTYPE html>
<f:view>
	<html>
<head>
<meta charset="UTF-8" />
<title>Set Your Password</title>
<style>
body {
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	background-color: #f4f8fb;
	margin: 0;
	padding: 0;
	height: 100vh;
	display: flex;
	justify-content: center;
	align-items: center;
	position: relative;
}

/* Home link fixed top-right */
.home-link {
	position: fixed;
	top: 20px;
	right: 20px;
	font-size: 14px;
	font-weight: 600;
}

.home-link h:form {
	display: inline;
}

.home-link h:commandLink {
	color: #004d66;
	text-decoration: none;
	transition: color 0.3s ease;
}

.home-link h:commandLink:hover {
	color: #006b8f;
}

.container {
	max-width: 480px;
	width: 100%;
	background-color: #ffffff;
	padding: 40px 30px;
	border-radius: 16px;
	box-shadow: 0 10px 30px rgba(0, 77, 102, 0.15);
	box-sizing: border-box;
}

h2 {
	text-align: center;
	color: #004d66;
	font-size: 24px;
	margin-bottom: 30px;
	font-weight: 700;
	letter-spacing: 0.5px;
}

label {
	font-weight: 700;
	color: #2c3e50;
	margin-bottom: 6px;
	font-size: 14px;
	display: block;
}

input[type="text"], input[type="password"] {
	width: 100%;
	padding: 10px 12px;
	font-size: 14px;
	border: 1px solid #cfd8dc;
	border-radius: 6px;
	background-color: #fdfefe;
	box-sizing: border-box;
	margin-bottom: 10px;
}

input[readonly] {
	background-color: #f2f2f2;
	color: #666;
	cursor: not-allowed;
}

.btn {
	background-color: #004d66;
	color: white;
	padding: 12px;
	width: 100%;
	border: none;
	border-radius: 8px;
	font-size: 15px;
	font-weight: bold;
	cursor: pointer;
	margin-top: 10px;
	letter-spacing: 0.5px;
	transition: background-color 0.3s ease, transform 0.2s ease;
}

.btn:hover {
	background-color: #006b8f;
	transform: translateY(-1px);
}

.error-message {
	color: #d9534f;
	font-size: 13px;
	min-height: 16px;
	margin-top: -6px;
	margin-bottom: 8px;
	display: block;
}

.success-message {
	color: green;
	font-size: 16px;
	font-weight: bold;
	text-align: center;
	margin-bottom: 20px;
}

.global-error-message {
	color: #d9534f;
	font-size: 14px;
	font-weight: bold;
	margin-top: 12px; /* space from button */
	display: block;
	text-align: center;
}

#passwordStrength {
	font-size: 13px;
	margin-top: -4px;
	margin-bottom: 8px;
}
</style>

<script>
	function checkStrength(password) {
		let strengthText = "";
		let color = "";

		const strongRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/;
		const mediumRegex = /^(?=.*[a-zA-Z])(?=.*\d).{6,}$/;

		if (strongRegex.test(password)) {
			strengthText = "Strong password";
			color = "green";
		} else if (mediumRegex.test(password)) {
			strengthText = "Medium strength password";
			color = "orange";
		} else {
			strengthText = "Weak password";
			color = "red";
		}

		const div = document.getElementById("passwordStrength");
		div.textContent = strengthText;
		div.style.color = color;
	}
</script>
</head>

<body>


	<div class="container">
		<h:form id="form">
			<!-- Show success message after password created -->
			<h:panelGroup
				rendered="#{recipientEnrollmentController.passwordCreated}">
				<div class="success-message">Your password has been created
					successfully!</div>

				<!-- Click Me to Login -->
				<h:commandButton value="Click Me to Login"
					action="RecipientLogin.jsf?faces-redirect=true" styleClass="btn" />

				<!-- Home Link (commandLink) -->
				<div class="home-link" style="position: static; margin-top: 10px;">
					<h:commandLink value="Home"
						action="#{recipientEnrollmentController.resetAllFieldsAndGoHome}" />
				</div>
			</h:panelGroup>

			<!-- Show password creation form if not yet created -->
			<h:panelGroup
				rendered="#{!recipientEnrollmentController.passwordCreated}">

				<h2>Set Your Password</h2>

				<label for="userName">User Name</label>
				<h:inputText id="userName"
					value="#{recipientEnrollmentController.userName}" readonly="true"
					styleClass="form-input" />
				<h:message for="userName" styleClass="error-message" />

				<label for="newPassword">Password</label>
				<h:inputSecret id="newPassword"
					value="#{recipientEnrollmentController.password}"
					onkeyup="checkStrength(this.value)" styleClass="form-input" />
				<div id="passwordStrength" class="error-message"></div>
				<h:message for="newPassword" styleClass="error-message" />

				<label for="confirmPassword">Confirm Password</label>
				<h:inputSecret id="confirmPassword"
					value="#{recipientEnrollmentController.confirmPassword}"
					styleClass="form-input" />
				<h:message for="confirmPassword" styleClass="error-message" />

				<h:commandButton value="Create Password"
					action="#{recipientEnrollmentController.createPassword}"
					styleClass="btn" />

				<h:messages globalOnly="true" styleClass="global-error-message" />
			</h:panelGroup>
		</h:form>
	</div>

</body>
	</html>
</f:view>