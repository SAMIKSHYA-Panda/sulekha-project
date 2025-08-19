package com.infinite.jsf.recipient.daoImpl;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;

import com.infinite.jsf.recipient.dao.RecipientEnrollmentDao;
import com.infinite.jsf.recipient.model.RecipientOtp;
import com.infinite.jsf.recipient.model.RecipientPasswordHistory;
import com.infinite.jsf.recipient.model.OtpStatus;
import com.infinite.jsf.recipient.model.OtpToken;
import com.infinite.jsf.recipient.model.Purpose;
import com.infinite.jsf.recipient.model.Recipient;
import com.infinite.jsf.recipient.model.RecipientStatus;
import com.infinite.jsf.util.SignUpMailSend;
import com.infinite.jsf.util.EncryptPassword;
import com.infinite.jsf.util.RecipientIdGenerator;
import com.infinite.jsf.util.SessionHelper;

public class RecipientEnrollmentDaoImpl implements RecipientEnrollmentDao {

	private static final Logger logger = Logger.getLogger(RecipientEnrollmentDaoImpl.class.getName());

	/**
	 * Generate A Random 5 Digits Otp
	 */

	public int generateOtp() {
		Random r = new Random(System.currentTimeMillis());
		return ((1 + r.nextInt(2)) * 10000 + r.nextInt(10000));
	}

	@Override
	public String signUp(Recipient recipient) throws HibernateException {
		// TODO Auto-generated method stub
		Session session = null;// session means connection between db and application
		Transaction tx = null;// Transaction provide atomicity to perform all the CRUD operations at a time.

		try {
			session = SessionHelper.getSessionFactory().openSession();
			logger.info("Opening Hibernate session for recipient signup.");

			String hId = RecipientIdGenerator.getNextRecipientId(session);
			logger.info("Generated hId: " + hId);

			if (hId == null || hId.trim().isEmpty()) {
				throw new HibernateException("Generated hId is null or empty");
			}

			recipient.sethId(hId);
			recipient.setCreatedAt(new Date());

			tx = session.beginTransaction();
			recipient.setStatus(RecipientStatus.ACTIVE);
			session.save(recipient);
			tx.commit();
			logger.info("Recipient saved successfully with hId: " + hId);

			// Expire previous OTP
			tx = session.beginTransaction();
			expireOldOtp(session, recipient.getEmail(), recipient.getUserName());
			tx.commit();
			logger.info("Expired previous OTP for user: " + recipient.getUserName());

			// Generate new OTP
			RecipientOtp otp = new RecipientOtp();
			int code = generateOtp();
			otp.setOtpCode(code);
			otp.setStatus(OtpStatus.PENDING);
			otp.setCreatedAt(new Date());
			otp.setPurpose(Purpose.REGISTER);
			otp.setUserName(recipient.getUserName());
			otp.setEmail(recipient.getEmail());

			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 1);
			otp.setExpiresAt(calendar.getTime());

			tx = session.beginTransaction();

			otp.setRecipient(recipient);

			session.save(otp);
			tx.commit();
			logger.info("OTP generated and saved for user: " + recipient.getUserName() + ", OTP: " + code);

			// Send OTP via email
			String subject = "Hi " + recipient.getFullName() + ", Welcome to HealthSure!";
			String body = "Your OTP is: " + code + ". It is valid for 1 min.";
			SignUpMailSend.sendInfo(recipient.getEmail(), subject, body);
			logger.info("OTP email sent to: " + recipient.getEmail());

			return "Recipient added and OTP sent to email.";

		} catch (HibernateException he) {
			logger.error("HibernateException occurred during signUp", he);
			if (tx != null && tx.isActive())
				tx.rollback();
			return "Hibernate error while updating password: " + he.getMessage();

		} catch (Exception e) {
			logger.error("Unexpected Exception occurred during signUp", e);
			if (tx != null && tx.isActive())
				tx.rollback();
			return "Unexpected error occurred: " + e.getMessage();

		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.info("Hibernate session closed after recipient signup.");
			}
		}
	}

	@Override
	public RecipientOtp emailVerificationProcess(String email, int otpCode) throws HibernateException {
		Session session = null;
		Transaction tx = null;

		try {
			logger.info("Starting email verification for email: " + email + " with OTP: " + otpCode);

			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			// Expire old OTPs
			expireOldOtp(session, email, null);

			// Fetch the latest OTP (PENDING or EXPIRED)
			Query query = session.createQuery("FROM RecipientOtp " + "WHERE email = :email AND otpCode = :otpCode "
					+ "AND status IN (:statusList) " + "ORDER BY createdAt DESC");
			query.setParameter("email", email);
			query.setParameter("otpCode", otpCode);
			query.setParameterList("statusList", Arrays.asList(OtpStatus.PENDING, OtpStatus.EXPIRED));
			query.setMaxResults(1);

			RecipientOtp otp = (RecipientOtp) query.uniqueResult();

			if (otp == null) {
				logger.warn("No matching OTP found for email: " + email);
				tx.commit();
				return null; // Invalid OTP
			}

			// Check expiration
			if (otp.getStatus() == OtpStatus.EXPIRED || otp.getExpiresAt().before(new Date())) {
				otp.setStatus(OtpStatus.EXPIRED);
				session.update(otp);
				tx.commit();
				logger.info("OTP expired for email: " + email);
				return otp; // return expired OTP
			}

			// Mark OTP as verified
			otp.setStatus(OtpStatus.VERIFIED);
			session.update(otp);
			tx.commit();

			logger.info("OTP verified successfully for email: " + email);
			return otp;

		} catch (HibernateException he) {
			if (tx != null)
				tx.rollback();
			logger.error("HibernateException during email verification: " + he.getMessage(), he);
			throw he;
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			logger.error("Unexpected exception during email verification: " + e.getMessage(), e);
			throw new HibernateException("Unexpected error during OTP verification", e);
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after email verification.");
			}
		}
	}

	@Override
	public String createPassword(String userName, String newPassword) throws HibernateException {
		// TODO Auto-generated method stub

		Session session = null;
		Transaction tx = null;

		try {

			logger.info("Creating password for user: " + userName);

			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			String encryptedPassword = EncryptPassword.getCode(newPassword);

			Query query = session.createQuery("update Recipient SET password = :password WHERE userName = :userName");
			query.setParameter("password", encryptedPassword);
			query.setParameter("userName", userName);

			int update = query.executeUpdate();
			tx.commit();

			if (update == 0) {
				logger.warn("No recipient found with username: " + userName);
				return "Recipient with this username not found";
			}

			logger.info("Password updated successfully for username: " + userName);
			return "Password Updated Successfully";

		} catch (HibernateException e) {
			if (tx != null)
				tx.rollback();
			logger.error("HibernateException in createPassword: " + e.getMessage(), e);
			return "Hibernate error while updating password: " + e.getMessage();
		} catch (Exception e) {
			// TODO: handle exception

			if (tx != null)
				tx.rollback();
			logger.error("Unexpected error in createPassword: " + e.getMessage(), e);
			return "Unexpected error occurred: " + e.getMessage();
		} finally {
			if (session != null) {
				session.close();
				logger.debug("Session closed after createPassword.");
			}
		}
	}

	@Override
	public boolean existsbyUserName(String username) throws HibernateException {
		// TODO Auto-generated method stub

		Session session = null;

		try {

			logger.info("Checking existence of username: " + username);

			session = SessionHelper.getSessionFactory().openSession();

			Query query = session.createQuery("SELECT COUNT(*) FROM Recipient where userName = :userName");
			query.setParameter("userName", username);
			Long count = (Long) query.uniqueResult();

			logger.debug("Username count: " + count);
			return count != null && count > 0;

		} catch (HibernateException he) {

			logger.error("HibernateException in existsbyUserName: " + he.getMessage(), he);
			throw new HibernateException("Hibernate error in existsbyUserName", he);

		} catch (Exception e) {
			// TODO: handle exception

			logger.error("Unexpected error in existsbyUserName: " + e.getMessage(), e);
			throw new HibernateException("Unexpected error in existsbyUserName", e);

		} finally {

			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after existsbyUserName.");
			}
		}
	}

	@Override
	public boolean existsByEmail(String email) throws HibernateException {
		// TODO Auto-generated method stub

		Session session = null;

		try {

			logger.info("Checking existence of email: " + email);

			session = SessionHelper.getSessionFactory().openSession();

			Query query = session.createQuery("SELECT COUNT(*) FROM Recipient where email = :email");
			query.setParameter("email", email);
			Long count = (Long) query.uniqueResult();

			logger.debug("Email count: " + count);
			return count != null && count > 0;

		} catch (HibernateException he) {
			logger.error("HibernateException in existsByEmail: " + he.getMessage(), he);
			throw new HibernateException("Hibernate error in existsByEmail", he);
		} catch (Exception e) {
			// TODO: handle exception

			logger.error("Unexpected error in existsByEmail: " + e.getMessage(), e);
			throw new HibernateException("Unexpected error in existsByEmail", e);
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after existsByEmail.");
			}
		}
	}

	@Override
	public boolean existsByMobile(String mobile) throws HibernateException {
		// TODO Auto-generated method stub

		Session session = null;

		try {

			session = SessionHelper.getSessionFactory().openSession();
			Query query = session.createQuery("SELECT COUNT(*) FROM Recipient where mobile = :mobile");
			query.setParameter("mobile", mobile);
			Long count = (Long) query.uniqueResult();
			logger.info("Mobile existence check for: " + mobile + " => Count: " + count);
			return count != null && count > 0;

		} catch (HibernateException he) {

			logger.error("Hibernate error in existsByMobile: " + he.getMessage(), he);
			throw new HibernateException("Hibernate error in existsByMobile :" + he.getMessage());

		} catch (Exception e) {
			// TODO: handle exception

			logger.error("Unexpected error in existsByMobile: " + e.getMessage(), e);
			throw new HibernateException("Unexpected error in existsByMobile :" + e.getMessage());
		} finally {
			if (session != null && session.isOpen())
				session.close();
		}
	}

	// expire old OTP either by email or username
	private void expireOldOtp(Session session, String email, String userName) {
		String hql = "UPDATE RecipientOtp " + "SET status = :expired " + "WHERE status = :pending "
				+ "AND expiresAt < current_timestamp() " + "AND (email = :email"
				+ (userName != null ? " OR userName = :userName" : "") + ")";
		Query query = session.createQuery(hql);
		query.setParameter("expired", OtpStatus.EXPIRED);
		query.setParameter("pending", OtpStatus.PENDING);
		query.setParameter("email", email);
		if (userName != null) {
			query.setParameter("userName", userName);
		}
		int updated = query.executeUpdate();
		logger.info("Expired OTPs for email/userName => Count: " + updated);
	}

	@Override
	public String resendOtp(String email) throws HibernateException {
		// TODO Auto-generated method stub

		Session session = null;
		Transaction tx = null;

		try {

			logger.info("Starting resendOtp for email: " + email);

			session = SessionHelper.getSessionFactory().openSession();

			Query userQuery = session.createQuery("From Recipient WHERE email = :email");
			userQuery.setParameter("email", email);
			Recipient recipient = (Recipient) userQuery.uniqueResult();

			if (recipient == null) {
				logger.warn("No recipient found with email: " + email);
				return "Email not found.";
			}

			tx = session.beginTransaction();

			// Expire previous OTPs
			expireOldOtp(session, email, recipient.getUserName());

			// Create new OTP
			int newOtp = generateOtp();

			RecipientOtp otp = new RecipientOtp();
			otp.setRecipient(recipient);
			otp.setUserName(recipient.getUserName());
			otp.setEmail(email);
			otp.setOtpCode(newOtp);
			otp.setStatus(OtpStatus.PENDING);
			otp.setPurpose(Purpose.RESEND_OTP);
			otp.setCreatedAt(new Date());

			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 1);
			otp.setExpiresAt(calendar.getTime());

			session.save(otp);
			tx.commit();

			logger.info("OTP successfully generated and saved for user: " + recipient.getUserName());

			// Send email
			String subject = "OTP for Password Reset";
			String body = "Dear " + recipient.getFullName() + ",\n\nYour new OTP is: " + newOtp
					+ "\nIt is valid for  1 min.\n\nThanks,\nHealthSure Team";
			SignUpMailSend.sendInfo(email, subject, body);

			logger.info("OTP sent to email: " + email);

			return "OTP resent successfully to your registered email.";

		} catch (HibernateException he) {
			if (tx != null)
				tx.rollback();
			logger.error("HibernateException in resendOtp: " + he.getMessage(), he);
			throw new HibernateException("Hibernate error during resendOtp: " + he.getMessage(), he);
		} catch (Exception e) {
			// TODO: handle exception

			if (tx != null)
				tx.rollback();
			logger.error("Unexpected error in resendOtp: " + e.getMessage(), e);
			return "Error during resendOtp: " + e.getMessage();
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after resendOtp");
			}
		}
	}

	@Override
	public Recipient getRecipientByUserName(String userName) throws HibernateException {
		// TODO Auto-generated method stub

		Session session = null;

		try {

			logger.info("Fetching recipient by username: " + userName);

			session = SessionHelper.getSessionFactory().openSession();
			Query query = session.createQuery("from Recipient where userName = :userName");
			query.setParameter("userName", userName);
			Recipient recipient = (Recipient) query.uniqueResult();

			if (recipient == null) {
				logger.warn("No recipient found with username: " + userName);
			} else {
				logger.info("Recipient found: " + recipient.getEmail());
			}
			return recipient;

		} catch (HibernateException he) {
			logger.error("HibernateException in getRecipientByUserName: " + he.getMessage(), he);
			throw new HibernateException("Error fetching by username: " + he.getMessage(), he);
		} catch (Exception e) {
			// TODO: handle exception

			logger.error("Unexpected error in getRecipientByUserName: " + e.getMessage(), e);
			throw new HibernateException("Unexpected error fetching recipient by username: " + e.getMessage(), e);
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after getRecipientByUserName");
			}

		}
	}

	@Override
	public boolean userNamedoesnotexist(String inputUserName) throws HibernateException {
		Session session = null;
		Transaction tx = null;

		try {
			logger.info("Checking username availability: " + inputUserName);

			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			String hql = "SELECT COUNT(r) FROM Recipient r WHERE r.userName = :userName";
			Long count = (Long) session.createQuery(hql).setParameter("userName", inputUserName).uniqueResult();

			tx.commit();

			boolean available = (count == 0);
			logger.info("Username " + inputUserName + " available: " + available);
			return available;

		} catch (HibernateException he) {
			if (tx != null)
				tx.rollback();
			logger.error("HibernateException in userNamedoesnotexist: " + he.getMessage(), he);
			throw new HibernateException("Hibernate error checking username existence: " + he.getMessage(), he);
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			logger.error("Unexpected error in userNamedoesnotexist: " + e.getMessage(), e);
			throw new HibernateException("Unexpected error checking username existence: " + e.getMessage(), e);
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after userNamedoesnotexist");
			}
		}

	}

	@Override
	public boolean login(String userName, String password) throws HibernateException {
		Session session = null;
		try {
			session = SessionHelper.getSessionFactory().openSession();
			String encryptedPassword = EncryptPassword.getCode(password);

			Query query = session.createQuery(
					"FROM Recipient WHERE userName = :userName AND password = :password AND status = :status");
			query.setParameter("userName", userName);
			query.setParameter("password", encryptedPassword);
			query.setParameter("status", RecipientStatus.ACTIVE);

			Recipient recipient = (Recipient) query.uniqueResult();

			boolean loginSuccess = recipient != null;
			logger.info("Login attempt for user: " + userName + " => Success: " + loginSuccess);

			return loginSuccess;
		} catch (HibernateException he) {
			logger.error("Hibernate error during login for user: " + userName, he);
			throw new HibernateException("Hibernate error during Login:" + he.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error during login for user: " + userName, e);
			throw new HibernateException("Unexpected error during Login:" + e.getMessage(), e);
		} finally {
			if (session != null && session.isOpen())
				session.close();
		}
	}

	@Override
	public RecipientOtp sendOtpForLogin(String email, int loginOtp) throws HibernateException {
		Session session = null;
		Transaction tx = null;

		try {
			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			// Fetch recipient
			Recipient recipient = (Recipient) session.createQuery("FROM Recipient WHERE email = :email")
					.setParameter("email", email).uniqueResult();

			// Expire old OTPs before generating new one
			expireOldOtp(session, email, recipient != null ? recipient.getUserName() : null);

			// Generate fresh OTP
			loginOtp = generateOtp();

			RecipientOtp newOtp = new RecipientOtp();
			newOtp.setEmail(email);
			newOtp.setOtpCode(loginOtp);
			newOtp.setStatus(OtpStatus.PENDING);
			newOtp.setCreatedAt(new Date());
			newOtp.setPurpose(Purpose.LOGIN);

			// Set expiry (30 seconds)
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 1);
			newOtp.setExpiresAt(calendar.getTime());

			if (recipient != null) {
				newOtp.setRecipient(recipient);
				newOtp.setUserName(recipient.getUserName());
			}

			session.save(newOtp);
			tx.commit();

			// Send email
			if (recipient != null) {
				String subject = "Your OTP for HealthSure Login";
				String body = "Dear " + recipient.getFullName() + ", your OTP is: " + loginOtp
						+ ". It is valid for 1 min.";
				SignUpMailSend.sendInfo(recipient.getEmail(), subject, body);
			}

			return newOtp;

		} catch (HibernateException he) {
			if (tx != null)
				tx.rollback();
			logger.error("HibernateException in sendOtpForLogin(): ", he);
			throw he;
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			logger.error("Exception in sendOtpForLogin(): ", e);
			return null;
		} finally {
			if (session != null)
				session.close();
		}
	}

	@Override
	public boolean verifyLoginOtp(String email, int loginOtp) throws HibernateException {
		Session session = null;

		try {
			session = SessionHelper.getSessionFactory().openSession();

			Recipient recipient = (Recipient) session.createQuery("FROM Recipient WHERE email = :email")
					.setParameter("email", email.trim()).uniqueResult();

			if (recipient == null) {
				logger.warn("No recipient found for email: " + email);
				return false;
			}

			logger.info("Verifying OTP " + loginOtp + " for user: " + recipient.getUserName());

			// Fetch the latest LOGIN OTP for this user
			RecipientOtp recipientOtp = (RecipientOtp) session.createQuery(
					"FROM RecipientOtp WHERE userName = :userName AND purpose = :purpose ORDER BY createdAt DESC")
					.setParameter("userName", recipient.getUserName()).setParameter("purpose", Purpose.LOGIN)
					.setMaxResults(1).uniqueResult();

			if (recipientOtp == null) {
				logger.warn("No OTP found for user: " + recipient.getUserName());
				return false;
			}

			logger.info("Latest OTP created at: " + recipientOtp.getCreatedAt() + ", expires at: "
					+ recipientOtp.getExpiresAt() + ", status: " + recipientOtp.getStatus());

			Date now = new Date();
			if (now.after(recipientOtp.getExpiresAt())) {
				logger.info("OTP expired for user: " + recipient.getUserName());
				session.beginTransaction();
				recipientOtp.setStatus(OtpStatus.EXPIRED);
				session.update(recipientOtp);
				session.getTransaction().commit();
				return false;
			}

			if (recipientOtp.getOtpCode() != loginOtp) {
				logger.warn("Entered OTP does not match latest OTP for user: " + recipient.getUserName());
				return false;
			}

			// Mark as VERIFIED
			session.beginTransaction();
			recipientOtp.setStatus(OtpStatus.VERIFIED);
			session.update(recipientOtp);
			session.getTransaction().commit();

			logger.info("OTP verified successfully for user: " + recipient.getUserName());
			return true;

		} catch (HibernateException he) {
			logger.error("HibernateException in verifyLoginOtp: " + he.getMessage(), he);
			throw he;
		} catch (Exception e) {
			logger.error("Exception in verifyLoginOtp(): " + e.getMessage(), e);
			throw new HibernateException("Unexpected error in verifyLoginOtp: " + e.getMessage(), e);
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after verifyLoginOtp");
			}
		}
	}

	@Override
	public String resendLoginOtp(String email) throws HibernateException {
		Session session = null;
		Transaction tx = null;

		try {
			logger.info("Starting resendLoginOtp for email: " + email);
			session = SessionHelper.getSessionFactory().openSession();

			Recipient recipient = (Recipient) session.createQuery("FROM Recipient WHERE email = :email")
					.setParameter("email", email).uniqueResult();

			if (recipient == null) {
				logger.warn("No recipient found with email: " + email);
				return "EMAIL_NOT_FOUND";
			}

			tx = session.beginTransaction();

			// Expire previous LOGIN OTPs
			expireOldOtp(session, email, recipient.getUserName());

			// Generate new OTP
			int newOtp = generateOtp();

			RecipientOtp otp = new RecipientOtp();
			otp.setRecipient(recipient);
			otp.setUserName(recipient.getUserName());
			otp.setEmail(email);
			otp.setOtpCode(newOtp);
			otp.setStatus(OtpStatus.PENDING);
			otp.setPurpose(Purpose.LOGIN);
			otp.setCreatedAt(new Date());

			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 1);
			otp.setExpiresAt(calendar.getTime());

			session.save(otp);
			tx.commit();

			logger.info("OTP generated for user: " + recipient.getUserName());

			// Send email
			String subject = "Login OTP";
			String body = "Dear " + recipient.getFullName() + ",\n\n" + "Your one-time password for login is: " + newOtp
					+ "\nIt is valid for 1 min.\n\n" + "Thanks,\nHealthSure Team";

			SignUpMailSend.sendInfo(email, subject, body);

			logger.info("OTP sent to email: " + email);
			return "SUCCESS";

		} catch (HibernateException he) {
			if (tx != null)
				tx.rollback();
			logger.error("HibernateException in resendLoginOtp: " + he.getMessage(), he);
			throw he;
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			logger.error("Unexpected error in resendLoginOtp: " + e.getMessage(), e);
			return "ERROR";
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
				logger.debug("Session closed after resendLoginOtp");
			}
		}
	}

	@Override
	public boolean isEmailRegistered(String email) throws HibernateException {
		Session session = null;
		try {
			session = SessionHelper.getSessionFactory().openSession();

			Long count = (Long) session.createQuery("SELECT COUNT(r.id) FROM Recipient r WHERE r.email = :email")
					.setParameter("email", email).uniqueResult();

			return count != null && count > 0;

		} catch (HibernateException he) {
			logger.error("HibernateException in isEmailRegistered(): " + he.getMessage(), he);
			throw he;
		} catch (Exception e) {
			logger.error("Error in isEmailRegistered(): " + e.getMessage(), e);
			return false;
		} finally {
			if (session != null)
				session.close();
		}
	}

	// ANSHU(RESET AND FORGOT PASSWORD)
	@Override
	public void changePassword(String hId, String oldPassword, String newPassword) throws Exception {
		validatePassword(newPassword);

		Session session = null;
		Transaction tx = null;
		try {
			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			Recipient r = (Recipient) session.get(Recipient.class, hId);
			if (r == null)
				throw new Exception("Recipient not found.");

			String oldEnc = EncryptPassword.getCode(oldPassword);
			if (!r.getPassword().equals(oldEnc)) {
				throw new Exception("Old password incorrect.");
			}

			if (isAmongLastPasswords(session, r, newPassword)) {
				throw new Exception("Cannot reuse any of the last 3 passwords.");
			}

			String newEnc = EncryptPassword.getCode(newPassword);
			r.setPassword(newEnc);
			session.update(r);

			session.save(new RecipientPasswordHistory());
			tx.commit();
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			throw e;
		} finally {
			if (session != null)
				session.close();
		}
	}

	// 3. Get Latest OTP
	@Override
	public OtpToken getLatestOtpForEmail(String email) throws Exception {
		Session session = null;
		try {
			session = SessionHelper.getSessionFactory().openSession();

			Query qUser = session.createQuery("FROM Recipient WHERE email = :e");
			qUser.setParameter("e", email);
			Recipient r = (Recipient) qUser.uniqueResult();
			if (r == null)
				throw new Exception("Email not found.");

			Query qOtp = session.createQuery("FROM OtpToken WHERE recipient = :r ORDER BY expiresAt DESC");
			qOtp.setParameter("r", r);
			qOtp.setMaxResults(1);

			return (OtpToken) qOtp.uniqueResult();
		} finally {
			if (session != null)
				session.close();
		}
	}

	// 4. Validate OTP for Forgot Password
	@Override
	public boolean validateForgotPasswordOtp(String email, String otpCode) throws Exception {
		OtpToken latest = getLatestOtpForEmail(email);
		return latest != null && latest.getToken().equals(otpCode) && latest.getExpiresAt().after(new Date());
	}

	// 5. Complete Forgot Password
	@Override
	public void completeForgotPassword(String hId, String newPassword) throws Exception {
		validatePassword(newPassword);

		Session session = null;
		Transaction tx = null;
		try {
			session = SessionHelper.getSessionFactory().openSession();
			tx = session.beginTransaction();

			Recipient r = (Recipient) session.get(Recipient.class, hId);
			if (r == null)
				throw new Exception("Recipient not found.");

			if (isAmongLastPasswords(session, r, newPassword)) {
				throw new Exception("Cannot reuse any of the last 3 passwords.");
			}

			String newEnc = EncryptPassword.getCode(newPassword);
			r.setPassword(newEnc);
			session.update(r);
			session.save(new RecipientPasswordHistory());

			// Clean up OTPs after success
			session.createQuery("DELETE FROM RecipientOtp WHERE recipient = :r").setParameter("r", r).executeUpdate();

			tx.commit();
		} catch (Exception e) {
			if (tx != null)
				tx.rollback();
			throw e;
		} finally {
			if (session != null)
				session.close();
		}
	}

	// 6. Check Last 3 Passwords
	@SuppressWarnings("unchecked")
	private boolean isAmongLastPasswords(Session session, Recipient r, String newPassword) throws Exception {
		// Encrypt the new password
		String newEnc = EncryptPassword.getCode(newPassword);

		// Create query using Hibernate 4 syntax (no generics in createQuery in
		// Hibernate 4.3.5)
		Query query = session.createQuery("FROM RecipientPasswordHistory WHERE recipient = :r ORDER BY changedOn DESC");
		query.setParameter("r", r);
		query.setMaxResults(3);

		// Fetch results and cast to list
		List<RecipientPasswordHistory> lastPasswords = query.list();

		// Check if new encrypted password matches any in the last 3
		for (RecipientPasswordHistory ph : lastPasswords) {
			if (ph.getOldPassword().equals(newEnc)) {
				return true;
			}
		}

		return false;
	}

	// 7. Validate Password Format
	private void validatePassword(String pwd) throws Exception {
		if (pwd == null || !pwd.matches(pwd)) {
			throw new Exception(
					"Password must be 8–12 characters long, include letters, digits, and a special character.");
		}
	}

	

}
