package com.infinite.jsf.recipient.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;

import com.infinite.ejb.recipient.beanimpl.RecipientEjbImpl;
import com.infinite.jsf.recipient.dao.RecipientEnrollmentDao;
import com.infinite.jsf.recipient.daoImpl.RecipientEnrollmentDaoImpl;
import com.infinite.jsf.recipient.model.OtpStatus;
import com.infinite.jsf.recipient.model.Recipient;
import com.infinite.jsf.recipient.model.RecipientOtp;
import com.infinite.jsf.recipient.model.RecipientPasswordHistory;
import com.infinite.jsf.util.EncryptPassword;
import com.infinite.jsf.util.SessionHelper;

public class RecipientEnrollmentController {

	private Recipient recipient;
	private String userName;
	private Integer otpCode;
	private String password;
	private String newPassword;
	private String reEnterPassword;
	private String confirmPassword;
	private String email;
	private RecipientOtp recipientotp;
	private OtpStatus otpstatus;
	private boolean showSuccess = false;
	private String successMessage;
	private boolean passwordCreated;
	private boolean comingBack = false;
	private String registeredEmail;
	private RecipientEjbImpl recipientEjbImpl = new RecipientEjbImpl();
	private boolean userNameReadonly;
	private RecipientEnrollmentDao recipientEnrollmentDao = new RecipientEnrollmentDaoImpl();
	private String fullName;
	private String message;
	private int enteredOtp;
	private boolean otpSent = false; // track if OTP was sent
	private boolean emailPreFilled; // for readonly email
	private boolean loginSuccessful = false;
	private String otpMessage;
	private boolean showOtpInput;
	private Integer loginOtp;
	private boolean resendDisabled = true; // Initially disabled
	private int resendSeconds = 30;
	private long otpStartTime; // in milliseconds
	private final int OTP_DURATION = 30; // 30 seconds
	private boolean emailFoundFlag = true;;
	private boolean otpSentForLogin = false;
	private long otpGeneratedTime; // in millis

	public long getOtpGeneratedTime() {
		return otpGeneratedTime;
	}

	public void setOtpGeneratedTime(long otpGeneratedTime) {
		this.otpGeneratedTime = otpGeneratedTime;
	}

	// ansu

	public boolean isOtpSentForLogin() {
		return otpSentForLogin;
	}

	public boolean isEmailFoundFlag() {
		return emailFoundFlag;
	}

	public void setEmailFoundFlag(boolean emailFoundFlag) {
		this.emailFoundFlag = emailFoundFlag;
	}

	public void setOtpSentForLogin(boolean otpSentForLogin) {
		this.otpSentForLogin = otpSentForLogin;
	}

	public long getOtpStartTime() {
		return otpStartTime;
	}

	public void setOtpStartTime(long otpStartTime) {
		this.otpStartTime = otpStartTime;
	}

	public int getOTP_DURATION() {
		return OTP_DURATION;
	}

	private boolean sendOtpDisabled = false;

	public boolean isSendOtpDisabled() {
		return sendOtpDisabled;
	}

	public void setSendOtpDisabled(boolean sendOtpDisabled) {
		this.sendOtpDisabled = sendOtpDisabled;
	}

	private String otp;
	private String oldPassword;
	private boolean resetSuccess;
	private long otpExpiryMillis;

	public boolean isEmailPreFilled() {

		Object sessionUser = FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
				.get("registeredEmail");
		if (sessionUser != null) {
			return true;
		}
		return emailPreFilled;
	}

	public void setEmailPreFilled(boolean emailPreFilled) {
		this.emailPreFilled = emailPreFilled;
	}

	public boolean isResendDisabled() {
		return resendDisabled;
	}

	public void setResendDisabled(boolean resendDisabled) {
		this.resendDisabled = resendDisabled;
	}

	public int getResendSeconds() {
		return resendSeconds;
	}

	public void setResendSeconds(int resendSeconds) {
		this.resendSeconds = resendSeconds;
	}

	public Integer getLoginOtp() {
		return loginOtp;
	}

	public void setLoginOtp(Integer loginOtp) {
		this.loginOtp = loginOtp;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getOldPassword() {
		return oldPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public boolean isResetSuccess() {
		return resetSuccess;
	}

	public void setResetSuccess(boolean resetSuccess) {
		this.resetSuccess = resetSuccess;
	}

	public long getOtpExpiryMillis() {
		return otpExpiryMillis;
	}

	public void setOtpExpiryMillis(long otpExpiryMillis) {
		this.otpExpiryMillis = otpExpiryMillis;
	}

	private static final Logger LOGGER = Logger.getLogger(RecipientEnrollmentController.class.getName());

	public boolean isShowOtpInput() {
		return showOtpInput;
	}

	public void setShowOtpInput(boolean showOtpInput) {
		this.showOtpInput = showOtpInput;
	}

	public String getOtpMessage() {
		return otpMessage;
	}

	public void setOtpMessage(String otpMessage) {
		this.otpMessage = otpMessage;
	}

	public boolean isOtpSent() {
		return otpSent;
	}

	public void setOtpSent(boolean otpSent) {
		this.otpSent = otpSent;
	}

	public boolean isLoginSuccessful() {
		return loginSuccessful;
	}

	public void setLoginSuccessful(boolean loginSuccessful) {
		this.loginSuccessful = loginSuccessful;
	}

	public int getEnteredOtp() {
		return enteredOtp;
	}

	public void setEnteredOtp(int enteredOtp) {
		this.enteredOtp = enteredOtp;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public static Logger getLogger() {
		return LOGGER;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public RecipientEnrollmentDao getRecipientEnrollmentDao() {
		return recipientEnrollmentDao;
	}

	public void setRecipientEnrollmentDao(RecipientEnrollmentDao recipientEnrollmentDao) {
		this.recipientEnrollmentDao = recipientEnrollmentDao;
	}

	public boolean isUserNameReadonly() {
		Object sessionUser = FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
				.get("registeredUserName");
		if (sessionUser != null) {
			return true;
		}
		return userNameReadonly;
	}

	public void setUserNameReadonly(boolean userNameReadonly) {
		this.userNameReadonly = userNameReadonly;
	}

	public RecipientEjbImpl getRecipientEjbImpl() {
		return recipientEjbImpl;
	}

	public void setRecipientEjbImpl(RecipientEjbImpl recipientEjbImpl) {
		this.recipientEjbImpl = recipientEjbImpl;
	}

	public String getRegisteredEmail() {
		return registeredEmail;
	}

	public void setRegisteredEmail(String registeredEmail) {
		this.registeredEmail = registeredEmail;
	}

	public boolean isPasswordCreated() {
		return passwordCreated;
	}

	public void setPasswordCreated(boolean passwordCreated) {
		this.passwordCreated = passwordCreated;
	}

	public boolean isComingBack() {
		return comingBack;
	}

	public void setComingBack(boolean comingBack) {
		this.comingBack = comingBack;
	}

	public Recipient getRecipient() {

		if (recipient == null) {
			recipient = new Recipient();
		}
		return recipient;
	}

	public void setRecipient(Recipient recipient) {
		this.recipient = recipient;
	}

	public Integer getOtpCode() {
		return otpCode;
	}

	public void setOtpCode(Integer otpCode) {
		this.otpCode = otpCode;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getReEnterPassword() {
		return reEnterPassword;
	}

	public void setReEnterPassword(String reEnterPassword) {
		this.reEnterPassword = reEnterPassword;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}

	public RecipientOtp getRecipientotp() {
		return recipientotp;
	}

	public void setRecipientotp(RecipientOtp recipientotp) {
		this.recipientotp = recipientotp;
	}

	public OtpStatus getOtpstatus() {
		return otpstatus;
	}

	public void setOtpstatus(OtpStatus otpstatus) {
		this.otpstatus = otpstatus;
	}

	public boolean isShowSuccess() {
		return showSuccess;
	}

	public void setShowSuccess(boolean showSuccess) {
		this.showSuccess = showSuccess;
	}

	public String getSuccessMessage() {
		return successMessage;
	}

	public void setSuccessMessage(String successMessage) {
		this.successMessage = successMessage;
	}

	public String getUserName() {
		if ((userName == null || userName.trim().isEmpty()) && FacesContext.getCurrentInstance() != null) {
			Object sessionUsername = FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
					.get("registeredUserName");
			if (sessionUsername != null) {
				userName = sessionUsername.toString();
			}
		}
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEmail() {

		if ((email == null || email.trim().isEmpty()) && FacesContext.getCurrentInstance() != null) {
			Object sessionEmail = FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
					.get("registeredEmail");
			if (sessionEmail != null) {
				email = sessionEmail.toString();

			}
		}
		return email; // here in email retrieve registered Email through sessionmap

	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String signUp() {
		FacesContext context = FacesContext.getCurrentInstance();
		boolean hasError = false; // Track validation errors

		try {

			// First Name validation
			String firstName = recipient.getFirstName();
			if (firstName == null || firstName.trim().isEmpty()) {
				context.addMessage("form:firstName",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "First name is required", null));
				hasError = true;
			} else {
				firstName = firstName.trim(); // remove leading/trailing spaces
				recipient.setFirstName(firstName); // set trimmed value back
				if (!firstName.matches("^[A-Za-z]+(\\s[A-Za-z]+)*$")) {
					context.addMessage("form:firstName", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"First name can contain only letters and spaces, no special characters or numbers", null));
					hasError = true;
				} else {
					String[] words = firstName.split("\\s+");
					for (String word : words) {
						if (!Character.isUpperCase(word.charAt(0))) {
							context.addMessage("form:firstName", new FacesMessage(FacesMessage.SEVERITY_ERROR,
									"First character of each word in First Name must be capital", null));
							hasError = true;
							break;
						}
					}
				}
			}

			// Last Name validation
			String lastName = recipient.getLastName();
			if (lastName == null || lastName.trim().isEmpty()) {
				context.addMessage("form:lastName",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Last name is required", null));
				hasError = true;
			} else {
				lastName = lastName.trim(); // remove leading/trailing spaces
				recipient.setLastName(lastName); // set trimmed value back

				if (!lastName.matches("^[A-Za-z]+(\\s[A-Za-z]+)*$")) {
					context.addMessage("form:lastName", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Last name can contain only letters and spaces, no special characters or numbers", null));
					hasError = true;
				} else {
					String[] words = lastName.split("\\s+");
					for (String word : words) {
						if (!Character.isUpperCase(word.charAt(0))) {
							context.addMessage("form:lastName", new FacesMessage(FacesMessage.SEVERITY_ERROR,
									"First character of each word in Last Name must be capital", null));
							hasError = true;
							break;
						}
					}
				}
			}

			// Username validation (skip if coming back)
			if (recipient.getUserName() == null || recipient.getUserName().trim().isEmpty()) {
				// If username is null or empty (after trimming spaces) → show error
				context.addMessage("form:userName",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Username is required", null));
				hasError = true;
			} else {
				// Trim spaces from username
				String username = recipient.getUserName().trim();
				recipient.setUserName(username); // important → stores the trimmed value back

				// Validate format: only letters, digits, underscore, 5–20 length
				if (!username.matches("^[a-zA-Z0-9_]{5,20}$")) {
					context.addMessage("form:userName", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Username must be 5–20 letters, digits, underscores and no special characters(@,#)", null));
					hasError = true;
				}
				// Check uniqueness in DB
				else if (recipientEnrollmentDao.existsbyUserName(username)) {
					context.addMessage("form:userName",
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Username already exists", null));
					hasError = true;
				}
			}

			// Email validation
			String email = recipient.getEmail();
			if (email == null || email.trim().isEmpty()) {
				context.addMessage("form:email",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email is required", null));
				hasError = true;
			} else {
				email = email.trim();
				recipient.setEmail(email);

				if (!email.contains("@")) {
					context.addMessage("form:email",
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email must contain '@'", null));
					hasError = true;
				} else {
					String[] parts = email.split("@");
					if (parts.length != 2) {
						context.addMessage("form:email",
								new FacesMessage(FacesMessage.SEVERITY_ERROR, "Please enter valid email format", null));
						hasError = true;
					} else {
						String localPart = parts[0];
						String domainPart = parts[1].toLowerCase();

						if (localPart.isEmpty()) {
							context.addMessage("form:email", new FacesMessage(FacesMessage.SEVERITY_ERROR,
									"Local part of the email is not given", null));
							hasError = true;
						}

						if (localPart.length() > 64) {
							context.addMessage("form:email", new FacesMessage(FacesMessage.SEVERITY_ERROR,
									"Local part of the email is too long", null));
							hasError = true;
						}

						// prevent multiple repeated TLDs like .com.com or .in.in
						if (domainPart.matches(".*(\\.[a-z]{2,6})\\1+.*")) {
							context.addMessage("form:email", new FacesMessage(FacesMessage.SEVERITY_ERROR,
									"Email domain cannot have repeated TLDs like .com.com", null));
							hasError = true;
						} else if (!domainPart.matches("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
							context.addMessage("form:email", new FacesMessage(FacesMessage.SEVERITY_ERROR,
									"Invalid email domain (e.g. missing .com)", null));
							hasError = true;
						} else if (recipientEnrollmentDao.existsByEmail(email)) {
							context.addMessage("form:email",
									new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email already registered", null));
							hasError = true;
						}
					}
				}
			}

			// Mobile (skip if coming back)
			String mobile = recipient.getMobile();
			if (mobile == null || mobile.trim().isEmpty()) {
				context.addMessage("form:mobile",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Mobile is required", null));
				hasError = true; // mark error

			} else if (!mobile.matches("^\\d{10}$")) {
				context.addMessage("form:mobile",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Mobile must be 10 digits", null));
				hasError = true; // mark error

			} else if (mobile.startsWith("0")) {
				context.addMessage("form:mobile",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Mobile cannot start with 0", null));
				hasError = true; // mark error

			} else if (recipientEnrollmentDao.existsByMobile(mobile)) {
				context.addMessage("form:mobile",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Mobile already exists", null));
				hasError = true; // mark error

			}

			// Gender and DOB
			if (recipient.getGender() == null) {
				context.addMessage("form:gender",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Gender is required", null));
				hasError = true; // mark error

			}

			if (recipient.getDob() == null) {
				context.addMessage("form:dob", new FacesMessage(FacesMessage.SEVERITY_ERROR, "DOB is required", null));
				hasError = true; // mark error

			} else {
				LocalDate dob = recipient.getDob().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
				LocalDate today = LocalDate.now();
				if (dob.isAfter(today)) {
					context.addMessage("form:dob",
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "DOB must be in the past", null));
					hasError = true; // mark error

				} else if (dob.isBefore(LocalDate.of(1950, 1, 1))) {
					context.addMessage("form:dob",
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "DOB must be after 1950", null));
					hasError = true;

				}
			}

			String address = recipient.getAddress();
			if (address == null || address.trim().isEmpty()) {
				context.addMessage("form:address",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Address is required", null));
				hasError = true;
			} else {
				address = address.trim(); // remove leading/trailing spaces
				recipient.setAddress(address);

				if (address.replaceAll("\\s+", "").length() < 10) {
					context.addMessage("form:address", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Address is too short, it should have at least 10 characters excluding spaces", null));
					hasError = true;
				} else if (!address.matches(".*[a-zA-Z]+.*")) {
					context.addMessage("form:address", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Address must contain at least one letter", null));
					hasError = true;
				} else if (!address.matches("^[a-zA-Z0-9 ,\\-]+$")) {
					context.addMessage("form:address", new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Address cannot contain special characters", null));
					hasError = true;
				}
			}

			// If any validation failed, do not save
			if (hasError) {
				return null;
			}

			// Save recipient
			recipientEnrollmentDao.signUp(recipient);

			// signup details is given , it gets stored in registeredEmail,
			// registeredusername, (value,key), Save email and username in session map
			context.getExternalContext().getSessionMap().put("registeredEmail", recipient.getEmail());
			context.getExternalContext().getSessionMap().put("registeredUserName", recipient.getUserName());
			this.email = recipient.getEmail();

			return "EmailVerificationProcess.jsp?faces-redirect=true";

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in signUp(): " + he.getMessage(), he);
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "A database error occurred during signup", null));
		} catch (Exception e) {
			LOGGER.error("Exception in signUp(): " + e.getMessage(), e);
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "An unexpected error occurred during signup", null));
		}

		return null;
	}

	public String emailVerificationProcess() {
		FacesContext context = FacesContext.getCurrentInstance();

		try {
			if (email == null || email.trim().isEmpty()) {
				context.addMessage("email", new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email is required", null));
				return null;
			}

			if (otpCode == null) {
				context.addMessage("otp", new FacesMessage(FacesMessage.SEVERITY_ERROR, "OTP is required", null));
				return null;
			}

			if (!String.valueOf(otpCode).matches("^\\d{5}$")) {
				context.addMessage("otp",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "OTP must be a 5-digit number", null));
				return null;
			}

			// Fetch OTP and mark verified inside DAO
			recipientotp = recipientEnrollmentDao.emailVerificationProcess(email, otpCode);

			// Check if OTP object exists
			if (recipientotp == null) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Invalid OTP", null));
				return null;
			}

			// Check if OTP has expired
			if (recipientotp.getStatus() == OtpStatus.EXPIRED) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "OTP has expired", null));
				return null;
			}

			// Check for other invalid statuses
			if (recipientotp.getStatus() != OtpStatus.VERIFIED) {
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "OTP already used or invalid", null));
				return null;
			}

			// Success: store username in session
			context.getExternalContext().getSessionMap().put("registeredUserName", recipientotp.getUserName());
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "OTP verified. Please create your password.", null));
			return "CreatePassword.jsp?faces-redirect=true";

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in emailVerificationProcess(): " + he.getMessage(), he);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"A database error occurred during email verification", null));
		} catch (Exception e) {
			LOGGER.error("Exception in emailVerificationProcess(): " + e.getMessage(), e);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"An unexpected error occurred during email verification", null));
		}

		return null;
	}

	public int getRemainingTime() {
		if (otpGeneratedTime == 0) {
			return 0;
		}
		long elapsed = (System.currentTimeMillis() - otpGeneratedTime) / 1000;
		int remaining = 120 - (int) elapsed; // 120 seconds OTP validity
		return remaining > 0 ? remaining : 0;
	}

	public String resetAndGoToLogin() {

		// Clear login form fields
		recipient = new Recipient();
		userName = null;
		password = null;
		confirmPassword = null;
		email = null;
		loginOtp = null;
		otpCode = null;
		passwordCreated = false;

		// Clear session values if used
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("registeredUserName");
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("registeredEmail");

		return "RecipientLogin.jsp?faces-redirect=true"; // Make sure Login.jsp is mapped properly
	}

	public String getNullOtp() {
		if (recipientotp == null) {
			recipientotp = new RecipientOtp(); // Ensure it's initialized
		}
		recipientotp.setOtpCode(null);
		return null;

	}

	public String createPassword() {
		FacesContext context = FacesContext.getCurrentInstance();
		try {
			if (password == null || password.trim().isEmpty()) {
				context.addMessage("form:newPassword",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Password is required", null));
				return null;
			}

			if (!password.equals(confirmPassword)) {
				context.addMessage("form:confirmPassword",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Passwords do not match", null));
				return null;
			}

			String strength = evaluatePasswordStrength(password);
			if ("Weak".equals(strength)) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Weak password, Take 8 character 's uppercase, lowercase, number,symbol", null));
				return null;
			}

			context.getExternalContext().getSessionMap().put("registeredUserName", recipientotp.getUserName());

			String result = recipientEnrollmentDao.createPassword(userName, password);
			if ("Password Updated Successfully".equals(result)) {
				passwordCreated = true;
				return null; // Stay on the same page to show success message
			}

			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, result, null));
			return null;

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in createPassword: " + he.getMessage(), he);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"A database error occured during Set Password ", null));
		} catch (Exception e) {
			LOGGER.error("Unexpected Exception in createPassword: " + e.getMessage(), e);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"A unexpected error occured during Set Password ", null));
		}
		return null;
	}

	private String evaluatePasswordStrength(String password) {

		// strong when 8 character with uppercase, lowercase, digit and special char
		if (password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s]).{8,}$")) {
			return "Strong";
		}

		// medium when at least 6 char with letters and number
		if (password.matches("^(?=.*[a-zA-Z])(?=.*\\d).{6,}$")) {
			return "Medium";
		}

		// weak anything else
		return "Weak";
	}

	public String login() {
		FacesContext context = FacesContext.getCurrentInstance();

		try {
			boolean hasError = false;

			// Trim username and password to remove leading/trailing spaces
			String inputUserName = (this.userName != null) ? this.userName.trim() : null;
			String inputPassword = (this.password != null) ? this.password.trim() : null;

			// Username validations
			if (inputUserName == null || inputUserName.isEmpty()) {
				context.addMessage("form:userName",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Username is required", null));
				hasError = true;
				// } else if (recipientEnrollmentDao.userNamedoesnotexist(inputUserName)) {

			} else if (recipientEjbImpl.userNamedoesnotexist(inputUserName)) {

				context.addMessage("form:userName",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Please sign up first.", null));
				hasError = true;
			}

			// Password validations
			if (inputPassword == null || inputPassword.isEmpty()) {
				context.addMessage("form:password",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Password is required", null));
				hasError = true;
			} else if (inputPassword.length() < 6) {
				context.addMessage("form:password", new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Password must be at least 6 characters long", null));
				hasError = true;
			}

			if (hasError) {
				LOGGER.warn("Login validation failed for username: " + inputUserName);
				return null;
			}

			// Login validation using trimmed values
			// boolean valid = recipientEnrollmentDao.login(inputUserName, inputPassword);
			boolean valid = recipientEjbImpl.login(inputUserName, inputPassword);

			if (valid) {
				Recipient recipient = recipientEnrollmentDao.getRecipientByUserName(inputUserName); // use trimmed

				if (recipient != null) {
					recipient.setPassword(""); // clear password for security
					recipient.setFullName(recipient.getFirstName(), recipient.getLastName());

					LOGGER.info("Login successful: " + recipient.getFullName() + " (" + recipient.getUserName() + ")");

					Map<String, Object> sessionMap = context.getExternalContext().getSessionMap();
					sessionMap.put("recipient_id", recipient.gethId());
					sessionMap.put("full_name", recipient.getFullName());
					sessionMap.put("UserName", recipient.getUserName());
					sessionMap.put("Email", recipient.getEmail());
					sessionMap.put("Address", recipient.getAddress());
					sessionMap.put("Gender", recipient.getGender());
					sessionMap.put("Date_Of_Birth", recipient.getDob());

					sessionMap.put("loggedInRecipient", recipient);
					sessionMap.put("fullName", recipient);

					return "RecipientDashBoard.jsp?faces-redirect=true";
				} else {
					LOGGER.error("Login failed: recipient object is null for username " + inputUserName);
					context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"User details could not be retrieved.", null));
					return null;
				}
			} else {
				LOGGER.warn("Login failed: Invalid credentials for username " + inputUserName);
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Invalid Username or Password", null));
				return null;
			}

		} catch (HibernateException he) {
			LOGGER.error("HibernateException during login: " + he.getMessage(), he);
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "A database error occurred during Login ", null));
		} catch (Exception e) {
			LOGGER.error("Unexpected exception during login: " + e.getMessage(), e);
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "An unexpected error occurred during Login ", null));
		}
		return null;
	}

	public void checkLogin() {
		FacesContext context = FacesContext.getCurrentInstance();
		Object sessionUser = context.getExternalContext().getSessionMap().get("registeredUserName");
		if (sessionUser == null) {
			try {
				context.getExternalContext().redirect("RecipientLogin.jsf");
				context.responseComplete();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public String backToHomePage() {
		this.comingBack = true;
		return "Home.jsf?faces-redirect=true";
	}

	// Direct Login
	public String clearRegisteredUser() {
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("registeredUserName");
		this.userName = "";
		this.recipient = new Recipient();
		this.password = "";

		return "RecipientLogin.jsf?faces-redirect=true";

	}

	public String resendOtp() {
		FacesContext context = FacesContext.getCurrentInstance();

		try {

			if (email == null || email.trim().isEmpty()) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email is required", null));
				return null;
			}
			otpCode = null;
			String result = recipientEnrollmentDao.resendOtp(email);

			if (result != null && result.toLowerCase().contains("sent")) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, result, null));
			} else {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						result != null ? result : "Failed to resend OTP", null));
			}

			return null;

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in resendOtp(): " + he.getMessage(), he);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Database error while resending OTP. Please try again.", null));
			return null;

		} catch (Exception e) {
			LOGGER.error("Exception in resendOtp(): " + e.getMessage(), e);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Unexpected error occurred while resending OTP.", null));
			return null;
		}
	}

	public String sendOtpForLogin() {
		FacesContext context = FacesContext.getCurrentInstance();
		try {
			// 1. Determine email
			if (registeredEmail != null && !registeredEmail.trim().isEmpty()) {
				email = registeredEmail.trim();
			} else {
				if (email == null || email.trim().isEmpty()) {
					context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email is required", null));
					otpSentForLogin = false; // JS will NOT start timer
					return null;
				}
				email = email.trim();
			}

			// 2. Validate email format
			if (!isValidEmail(email)) {
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Please enter a valid email address.", null));
				otpSentForLogin = false;

				return null;
			}

			// 3. Check if email exists
			if (!recipientEnrollmentDao.isEmailRegistered(email)) {
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email not found in our records", null));

				otpSentForLogin = false;
				emailFoundFlag = false; // show pop pup

				return null;
			}
			emailFoundFlag = true; // reset if email exists

			// 4. Generate and send OTP
			RecipientOtp recipientOtp = recipientEnrollmentDao.sendOtpForLogin(email, 0);

			if (recipientOtp != null && recipientOtp.getOtpCode() != null) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "OTP sent to " + email, null));

				otpSentForLogin = true; // JS will enable timer
				emailPreFilled = true;
				sendOtpDisabled = true; // Disable button after sending

				if (registeredEmail == null || registeredEmail.trim().isEmpty()) {
					registeredEmail = email;
				}

				return null; // stay on same page
			} else {
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Failed to send OTP. Please try again.", null));
				otpSentForLogin = false;
				return null;
			}

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in sendOtpForLogin(): " + he.getMessage(), he);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Database error while sending OTP. Please try again.", null));
			otpSentForLogin = false;
		} catch (Exception e) {
			LOGGER.error("Exception in sendOtpForLogin(): " + e.getMessage(), e);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Unexpected error occurred while sending OTP.", null));
			otpSentForLogin = false;
			emailFoundFlag = false; // reset if email exists

		}
		return null;
	}

	private boolean isValidEmail(String email) {
		// Simple regex example; or use Apache Commons Validator EmailValidator
		String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
		return email != null && email.matches(emailRegex);
	}

	public String goToLoginOtpDirect() {
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("registeredEmail");
		this.email = "";
		this.loginOtp = null;

		return "LoginWithOtp.jsf?faces-redirect=true";

	}

	public String verifyLoginOtpAndLogin() {
		FacesContext context = FacesContext.getCurrentInstance();
		try {
			if (email == null || email.trim().isEmpty()) {
				context.addMessage("form:email", new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email required", null));
				otpSentForLogin = false;
				return null; // STOP execution here
			}

			if (loginOtp == null) {
				context.addMessage("form:otp", new FacesMessage(FacesMessage.SEVERITY_ERROR, "OTP required", null));
				otpSentForLogin = false;
				return null; // STOP execution here
			}

			// Ensure DAO is not null
			if (recipientEnrollmentDao == null) {
				LOGGER.error("recipientEnrollmentDao is null!");
				context.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Internal error: DAO not initialized.", null));
				return null;
			}

			boolean isValid = recipientEnrollmentDao.verifyLoginOtp(email, loginOtp.intValue());

			if (isValid) {
				otpSent = false;
				loginOtp = null;
				sendOtpDisabled = false;

				FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("sendOtpClicked");
				FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("otpTimerEnd");

				return "ChangePassword.jsf?faces-redirect=true";
			} else {
				context.addMessage("form:otp",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Invalid or expired OTP", null));
				return null;
			}

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in verifyLoginOtpAndLogin(): " + he.getMessage(), he);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Database error while sending OTP. Please try again.", null));
		} catch (Exception e) {
			LOGGER.error("Exception in verifyLoginOtpAndLogin(): " + e.getMessage(), e);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Unexpected error occurred while verifying OTP.", null));
		}

		otpSent = true;
		return null;
	}

	public String resendOtpLogin() {
		FacesContext context = FacesContext.getCurrentInstance();
		try {
			if (email == null || email.trim().isEmpty()) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email is required", null));
				return null;
			}

			loginOtp = null;
			otpMessage = null;

			String result = recipientEnrollmentDao.resendLoginOtp(email);

			if ("SUCCESS".equalsIgnoreCase(result)) {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "OTP resent successfully", null));
			} else {
				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						result != null ? result : "Failed to resend OTP", null));
			}

		} catch (HibernateException he) {
			LOGGER.error("HibernateException in resendOtpLogin(): " + he.getMessage(), he);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Database error while sending OTP. Please try again.", null));
		} catch (Exception e) {
			LOGGER.error("Exception in resendOtpLogin(): " + e.getMessage(), e);
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Unexpected error occurred while resendOtpLogin.", null));
		}
		otpSent = true;
		return null;
	}

	public String resetAllFieldsAndGoHome() {
		// Reset signup fields
		recipient = new Recipient();
		userName = null;
		password = null;
		confirmPassword = null;
		email = null;
		loginOtp = null;
		otpCode = null;
		passwordCreated = false;

		// Clear session values if used
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("registeredUserName");
		FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("registeredEmail");

		return "/home/Home.jsp?faces-redirect=true";
	}

//	-----------------ANSHU------------------------------------

	public String changePassword() {
		FacesContext context = FacesContext.getCurrentInstance();
		Session session = null;
		Transaction tx = null;

		try {
			String emailInput = this.email;
			String newPass = this.newPassword;
			String confirmPass = this.confirmPassword;

			if (emailInput == null || emailInput.trim().isEmpty()) {
				context.addMessage("form:email",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Email is required", null));
				return null;
			}

			if (newPass == null || newPass.trim().isEmpty()) {
				context.addMessage("form:newPassword",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "New password is required", null));
				return null;
			}

			if (confirmPass == null || confirmPass.trim().isEmpty()) {
				context.addMessage("form:confirmPassword",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Confirm password is required", null));
				return null;
			}

			if (!newPass.equals(confirmPass)) {
				context.addMessage("form:confirmPassword",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Passwords do not match", null));
				return null;
			}

			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			// Get recipient
			Query query = session.createQuery("FROM Recipient WHERE email = :email");
			query.setParameter("email", emailInput);
			Recipient r = (Recipient) query.uniqueResult();

			if (r == null) {
				context.addMessage("form:email",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Recipient not found", null));
				return null;
			}

			// Check last 3 passwords
			if (isAmongLastPasswords(session, r, newPass)) {
				context.addMessage("form:newPassword",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "You cannot reuse the last 3 passwords", null));
				return null;
			}

			// Encrypt and update password
			String encPass = EncryptPassword.getCode(newPass);
			r.setPassword(encPass);
			session.update(r);

			// Save to password history
			RecipientPasswordHistory ph = new RecipientPasswordHistory();
			ph.setRecipient(r);
			ph.setOldPassword(encPass);
			ph.setChangedOn(new Date());
			session.save(ph);

			tx.commit();
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Password updated successfully!", null));

			// Navigate to login or success page
			return "RecipientLogin.jsp?faces-redirect=true";

		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error: " + e.getMessage(), null));
			e.printStackTrace();
			return null;
		} finally {
			if (session != null)
				session.close();
		}
	}

	@SuppressWarnings("unchecked")
	private boolean isAmongLastPasswords(Session session, Recipient r, String newPassword) throws Exception {
		String newEnc = EncryptPassword.getCode(newPassword);

		Query query = session.createQuery("FROM RecipientPasswordHistory WHERE recipient = :r ORDER BY changedOn DESC");
		query.setParameter("r", r);
		query.setMaxResults(3);

		List<RecipientPasswordHistory> lastPasswords = query.list();

		for (RecipientPasswordHistory ph : lastPasswords) {
			if (ph.getOldPassword().equals(newEnc)) {
				return true;
			}
		}

		return false;
	}


	// ─── VERIFY OTP AND RESET PASSWORD ────────────────────────────────
	public String verifyOtpAndReset() {
		FacesContext ctx = FacesContext.getCurrentInstance();

		try {
			boolean hasError = false;

			if (otp == null || otp.trim().isEmpty()) {
				ctx.addMessage("resetForm:otp",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Please enter the OTP.", null));
				hasError = true;
			}

			if (newPassword == null || newPassword.trim().isEmpty()) {
				ctx.addMessage("resetForm:newPwd",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Please enter the new password.", null));
				hasError = true;
			}

			if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
				ctx.addMessage("resetForm:confirmPwd",
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Please enter the confirm password.", null));
				hasError = true;
			}

			if (hasError) {
				resetSuccess = false;
				return null;
			}

			if (!newPassword.equals(confirmPassword)) {
				throw new Exception("Passwords must match.");
			}

			if (!recipientEnrollmentDao.validateForgotPasswordOtp(email, otp)) {
				throw new Exception("Invalid or expired OTP.");
			}

			recipientEnrollmentDao.completeForgotPassword(recipient.gethId(), newPassword);

			resetSuccess = true;
			ctx.addMessage(null, new FacesMessage("Password reset successful. Please log in."));
			return null;

		} catch (Exception e) {
			resetSuccess = false;
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
			return null;
		}
	}

	// ─── GETTERS & SETTERS ────────────────────────────────────────────
	public boolean isLoggedIn() {
		return recipient != null;
	}

	public String logout() {
		FacesContext facesContext = FacesContext.getCurrentInstance();
		HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);

		// Reset controller flags
		sendOtpDisabled = false;
		otpSent = false;

		if (session != null) {
			// Access session attributes before invalidation
			Object obj = session.getAttribute("recipient");
			if (obj instanceof Recipient) {
				Recipient recipient = (Recipient) obj;
				LOGGER.info("Session invalidated successfully for user " + recipient.getFullName());
				LOGGER.info(recipient.getFullName() + " has logged out....");
			}

			// Only invalidate once
			session.invalidate();
		}

		return "/home/Home.jsp?faces-redirect=true";
	}

	public String getNull() {
		recipient = new Recipient(); // reset all fields
		return "SignUp.jsp?faces-redirect=true";
	}

}