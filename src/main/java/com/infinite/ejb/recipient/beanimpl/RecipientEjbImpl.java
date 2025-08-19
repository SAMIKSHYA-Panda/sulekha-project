package com.infinite.ejb.recipient.beanimpl;

import java.sql.SQLException;
import javax.naming.NamingException;
import com.infinite.ejb.recipient.bean.RecipientBeanRemote;
import com.infinite.ejb.remoteHelper.RemoteHelper;

public class RecipientEjbImpl {

    static RecipientBeanRemote remote;

    static {
        try {
            remote = RemoteHelper.lookupRemoteRecipientBean();
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    public boolean login(String userName, String password) throws ClassNotFoundException, SQLException {
        return remote.login(userName, password);
    }
    public boolean userNamedoesnotexist(String userName) throws ClassNotFoundException, SQLException{
        return remote.userNamedoesnotexist(userName);
    }
  }
