<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html"%>
<!DOCTYPE html>
<f:view>
	<html>
<head>
<meta charset="UTF-8" />
<title>Email Verification</title>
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

.back-btn {
	margin-top: 12px;
	background-color: #ddd;
	color: #333;
	padding: 10px 0;
	width: 100%;
	border: none;
	border-radius: 8px;
	font-size: 14px;
	font-weight: bold;
	cursor: pointer;
	transition: background-color 0.25s ease;
}

.back-btn:hover {
	background-color: #c7c7c7;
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
		<h2>Email Verification</h2>
		<h:form id="form" prependId="false">
			<h:panelGrid columns="1" cellpadding="0" style="width:100%;">
				<label for="email">Email</label>
				<h:inputText id="email"
					value="#{recipientEnrollmentController.email}" readonly="true" />
				<h:message for="email" styleClass="error-message" />

				<label for="otp">Enter OTP</label>
				<h:inputText id="otp"
					value="#{recipientEnrollmentController.otpCode}" maxlength="5"
					onkeypress="return event.charCode >= 48 && event.charCode <= 57" />
				<h:message for="otp" styleClass="error-message" />

				<h:commandButton value="Submit"
					action="#{recipientEnrollmentController.emailVerificationProcess}"
					styleClass="btn" />

				<div class="link">
					<h:commandLink id="resendOtpLink" value="Resend OTP"
						action="#{recipientEnrollmentController.resendOtp}"
						onclick="return startResendTimer(this);" />
					<div id="timer"></div>
				</div>

				<h:messages globalOnly="true" layout="table" style="color:red;" />
			</h:panelGrid>
		</h:form>
	</div>

	<script type="text/javascript">
		let interval;
		function startTimer(duration) {
			const resendBtn = document.getElementById("resendOtpLink");
			const timerLabel = document.getElementById("timer");
			if (!resendBtn || !timerLabel)
				return;

			resendBtn.style.pointerEvents = 'none';
			resendBtn.style.color = 'gray';

			let remaining = duration;

			clearInterval(interval);
			interval = setInterval(function() {
				if (remaining <= 0) {
					clearInterval(interval);
					resendBtn.style.pointerEvents = 'auto';
					resendBtn.style.color = '#008080';
					timerLabel.innerText = "You can now resend OTP.";
					sessionStorage.removeItem("otpStartTime");
					sessionStorage.removeItem("otpDuration");
				} else {
					let minutes = Math.floor(remaining / 60);
					let seconds = remaining % 60;
					let formatted = (minutes < 10 ? "0" : "") + minutes + ":"
							+ (seconds < 10 ? "0" : "") + seconds;
					timerLabel.innerText = formatted + " remaining";
					remaining--;
				}
			}, 1000);
		}

		function startResendTimer(link) {
			// store time for returning users
			const startTime = Date.now();
			sessionStorage.setItem("otpStartTime", startTime);
			sessionStorage.setItem("otpDuration", 60); //  minutes
			startTimer(60);
			// allow JSF submit to continue
			return true;
		}

		window.onload = function() {
			const storedStart = sessionStorage.getItem("otpStartTime");
			const duration = sessionStorage.getItem("otpDuration");

			if (storedStart && duration) {
				let elapsed = Math
						.floor((Date.now() - parseInt(storedStart)) / 1000);
				let remaining = parseInt(duration) - elapsed;
				if (remaining > 0) {
					startTimer(remaining);
				} else {
					const startTime = Date.now();
					sessionStorage.setItem("otpStartTime", startTime);
					sessionStorage.setItem("otpDuration", 60);
					startTimer(60);
				}
			} else {
				const startTime = Date.now();
				sessionStorage.setItem("otpStartTime", startTime);
				sessionStorage.setItem("otpDuration", 60);
				startTimer(60);
			}
		};
	</script>
</body>
	</html>
</f:view>