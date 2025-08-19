package com.infinite.jsf.recipient.dao;

import org.hibernate.HibernateException;

import com.infinite.jsf.recipient.model.OtpToken;
import com.infinite.jsf.recipient.model.Recipient;
import com.infinite.jsf.recipient.model.RecipientOtp;

public interface RecipientEnrollmentDao {


	
	public String signUp(Recipient recipient)throws HibernateException ;

	public RecipientOtp emailVerificationProcess(String email, int otpCode)throws HibernateException;

	public String createPassword(String userName, String newPassword)throws HibernateException;

	public boolean existsbyUserName(String username)throws HibernateException;

	public boolean existsByEmail(String email)throws HibernateException;

	public boolean existsByMobile(String mobile)throws HibernateException;

	public String resendOtp(String email) throws HibernateException;

	public boolean login(String userName, String password)throws HibernateException ;
	   
  public boolean userNamedoesnotexist(String inputUserName)throws HibernateException ;

	
	public Recipient getRecipientByUserName(String userName)throws HibernateException;

	//login with otp
	public RecipientOtp sendOtpForLogin(String email, int loginOtp)throws HibernateException;
	
	public boolean verifyLoginOtp(String email, int loginOtp) throws HibernateException;

	public String resendLoginOtp(String email) throws HibernateException ;

	public boolean isEmailRegistered(String email) throws HibernateException ;
	


	
	//ANSHU
	public void changePassword(String hId, String oldPassword, String newPassword) throws Exception ;


    public OtpToken getLatestOtpForEmail(String email) throws Exception ;

	public boolean validateForgotPasswordOtp(String email, String otpCode) throws Exception;

	void completeForgotPassword(String hId, String newPassword) throws Exception;




    



}
