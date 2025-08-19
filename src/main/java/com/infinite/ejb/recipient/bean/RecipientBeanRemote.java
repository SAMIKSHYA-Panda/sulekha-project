package com.infinite.ejb.recipient.bean;

import java.sql.SQLException;
import javax.ejb.Remote;

@Remote
public interface RecipientBeanRemote {
	public boolean login(String userName, String password) throws ClassNotFoundException, SQLException;

	public boolean userNamedoesnotexist(String userName) throws ClassNotFoundException, SQLException;

}
