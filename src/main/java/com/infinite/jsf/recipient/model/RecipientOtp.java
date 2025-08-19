package com.infinite.jsf.recipient.model;

import java.io.Serializable;
import java.util.Date;

public class RecipientOtp implements Serializable {
	private static final long serialVersionUID = -796943444561748778L;
	private int otpId;
    private Recipient recipient;
	private String userName;
	private Integer otpCode;
	private OtpStatus status;
	private Date createdAt;
	private Date expiresAt;
	private String email;
	private Purpose purpose;
	public int getOtpId() {
		return otpId;
	}
	public void setOtpId(int otpId) {
		this.otpId = otpId;
	}
	public Recipient getRecipient() {
		return recipient;
	}
	public void setRecipient(Recipient recipient) {
		this.recipient = recipient;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public Integer getOtpCode() {
		return otpCode;
	}
	public void setOtpCode(Integer otpCode) {
		this.otpCode = otpCode;
	}
	public OtpStatus getStatus() {
		return status;
	}
	public void setStatus(OtpStatus status) {
		this.status = status;
	}
	public Date getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}
	public Date getExpiresAt() {
		return expiresAt;
	}
	public void setExpiresAt(Date expiresAt) {
		this.expiresAt = expiresAt;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public Purpose getPurpose() {
		return purpose;
	}
	public void setPurpose(Purpose purpose) {
		this.purpose = purpose;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	

}
