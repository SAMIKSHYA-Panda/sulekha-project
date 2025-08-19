package com.infinite.jsf.recipient.model;


import java.util.Date;

public class OtpToken {
	private Long id;
	  private Recipient recipient;
	  private String token;
	  private Date expiresAt;
	  public Long getId() {
		  return id;
	  }
	  public void setId(Long id) {
		  this.id = id;
	  }
	  public Recipient getRecipient() {
		  return recipient;
	  }
	  public void setRecipient(Recipient recipient) {
		  this.recipient = recipient;
	  }
	  public String getToken() {
		  return token;
	  }
	  public void setToken(String token) {
		  this.token = token;
	  }
	  public Date getExpiresAt() {
		  return expiresAt;
	  }
	  public void setExpiresAt(Date expiresAt) {
		  this.expiresAt = expiresAt;
	  }
	  public OtpToken(Long id, Recipient recipient, String token, Date expiresAt) {
		super();
		this.id = id;
		this.recipient = recipient;
		this.token = token;
		this.expiresAt = expiresAt;
	  }
}