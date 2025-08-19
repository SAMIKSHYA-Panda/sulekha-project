<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<!DOCTYPE html>
<f:view>
	<html>
<head>
<meta charset="UTF-8" />
<title>LOGIN OTP</title>
<style>
body {
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	background-color: #e8f4f8;
	margin: 0;
	padding: 0;
	height: 100vh;
	display: flex;
	justify-content: center;
	align-items: center;
}

.container {
	max-width: 480px;
	width: 100%;
	background-color: #ffffff;
	padding: 35px 28px;
	border-radius: 14px;
	box-shadow: 0 12px 35px rgba(0, 77, 102, 0.15);
	box-sizing: border-box;
}

h2 {
	text-align: center;
	color: #003947;
	font-size: 24px;
	margin-bottom: 28px;
	font-weight: 700;
	letter-spacing: 0.4px;
}

label {
	font-weight: 600;
	color: #34495e;
	margin: 6px 0;
	font-size: 14px;
	display: block;
}

input[type="text"] {
	width: 100%;
	padding: 9px 11px;
	font-size: 14px;
	border: 1px solid #b0bec5;
	border-radius: 6px;
	background-color: #fcfeff;
	margin-bottom: 10px;
	transition: border 0.3s ease;
}

input[type="text"]:focus {
	border-color: #26a69a;
	outline: none;
}

input[readonly] {
	background-color: #f2f2f2;
	color: #666;
	cursor: not-allowed;
}

.btn {
	background-color: #004d66;
	color: white;
	padding: 11px;
	width: 100%;
	border: none;
	border-radius: 8px;
	font-size: 15px;
	font-weight: bold;
	cursor: pointer;
	margin-top: 12px;
	transition: background-color 0.3s ease, transform 0.2s ease;
}

.btn:hover {
	background-color: #006b8f;
	transform: scale(1.02);
}

.error-message {
	color: #e74c3c;
	font-size: 13px;
	margin: 0 0 8px 0;
}

.link {
	margin-top: 16px;
	text-align: center;
	font-size: 14px;
}

.link a, .link h\:commandLink {
	color: #00796b;
	text-decoration: underline;
	font-weight: 600;
	cursor: pointer;
}

#timer {
	font-size: 13px;
	color: #555;
	margin-top: 6px;
	transition: color 0.3s ease;
}
</style>
</head>
<body>
	<div class="container">
		<h2>LOGIN OTP</h2>

		<h:form id="form">
			<h:inputHidden id="hiddenEmail"
				value="#{recipientEnrollmentController.email}" />

			<h:panelGrid columns="1" cellpadding="0" style="width:100%;">
				<label for="email">Email</label>
				<h:inputText id="email"
					value="#{recipientEnrollmentController.email}"
					readonly="#{recipientEnrollmentController.emailPreFilled}" />
				<h:message for="email" styleClass="error-message" />

				<label for="otp">Enter OTP</label>
				<h:inputText id="otp"
					value="#{recipientEnrollmentController.loginOtp}" maxlength="5"
					onkeypress="return event.charCode >= 48 && event.charCode <= 57" />
				<h:message for="otp" styleClass="error-message" />

				<h:outputText value="#{recipientEnrollmentController.otpMessage}"
					styleClass="otp-message" />

				<h:commandButton id="sendOtpBtn" value="Send OTP"
					action="#{recipientEnrollmentController.sendOtpForLogin}"
					styleClass="btn" />

				<h:commandButton value="Submit"
					action="#{recipientEnrollmentController.verifyLoginOtpAndLogin}"
					styleClass="btn" />

				<div class="link">
					<span id="resendOtpSpan"> <h:commandLink id="resendOtpLink"
							value="Resend OTP"
							action="#{recipientEnrollmentController.resendOtpLogin}" />
					</span>
					<div id="timer"></div>
				</div>

				<h:messages globalOnly="true" layout="table" style="color:red;" />
			</h:panelGrid>


			<h:inputHidden id="otpSentForLogin"
				value="#{recipientEnrollmentController.otpSentForLogin}" />


		</h:form>
	</div>

	<script type="text/javascript">
		window.onload = function() {
			const sendOtpBtn = document.getElementById("form:sendOtpBtn");
			const resendOtpLink = document.getElementById("form:resendOtpLink");
			const timerLabel = document.getElementById("timer");

			// Disable resend initially
			resendOtpLink.style.pointerEvents = 'none';
			resendOtpLink.style.color = 'gray';

			// Check server flag
			const otpSentFlag = document.getElementById("form:otpSentForLogin").value;
			const emailInput = document.getElementById("form:email").value
					.trim();

			if (otpSentFlag === "true") {
				// Only then disable and start timer
				disableBtn(sendOtpBtn);
				sessionStorage.setItem("sendOtpDisabled", "true");
				sessionStorage.setItem("otpEmail", emailInput);
				startTimer(60); // 1 minutes
			}

			// Restore previous session if any
			const savedEnd = sessionStorage.getItem("otpTimerEnd");
			const otpEmail = sessionStorage.getItem("otpEmail");
			if (savedEnd && otpEmail && otpEmail == emailInput) {
				const remaining = Math.floor((savedEnd - Date.now()) / 1000);
				if (remaining > 0)
					startTimer(remaining);
				else
					sessionStorage.removeItem("otpTimerEnd");
				disableBtn(sendOtpBtn);
			}

			function startTimer(seconds) {
				const endTime = Date.now() + seconds * 1000;
				sessionStorage.setItem("otpTimerEnd", endTime);
				disableBtn(resendOtpLink);

				clearInterval(window.otpInterval);
				window.otpInterval = setInterval(
						function() {
							const remaining = Math
									.floor((endTime - Date.now()) / 1000);
							if (remaining <= 0) {
								clearInterval(window.otpInterval);
								enableBtn(resendOtpLink, timerLabel);
								sessionStorage.removeItem("otpTimerEnd");
							} else {
								timerLabel.innerText = formatTime(remaining);
							}
						}, 1000);
			}

			//  MM:SS format function
			function formatTime(totalSeconds) {
				const minutes = Math.floor(totalSeconds / 60);
				const seconds = totalSeconds % 60;
				return (minutes < 10 ? "0" : "") + minutes + ":"
						+ (seconds < 10 ? "0" : "") + seconds;
			}

			function disableBtn(btn) {
				btn.style.pointerEvents = 'none';
				btn.style.color = 'gray';
			}

			function enableBtn(btn, label) {
				btn.style.pointerEvents = 'auto';
				btn.style.color = '#008080';
				if (label)
					label.innerText = "You can now resend OTP.";
			}
		};
	</script>
</body>
	</html>
</f:view>