package com.infinite.ejb.remoteHelper;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import com.infinite.ejb.recipient.bean.RecipientBeanRemote;

public class RemoteHelper {

    private static Context createInitialContext() throws NamingException {
        Properties jndiProperties = new Properties();
        jndiProperties.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory");
        jndiProperties.put(Context.PROVIDER_URL, "http-remoting://localhost:8080");
        jndiProperties.put("jboss.naming.client.ejb.context", true);
        return new InitialContext(jndiProperties);
    }

    public static RecipientBeanRemote lookupRemoteRecipientBean() throws NamingException {
        Context ctx = createInitialContext();

        String appName = ""; // EAR name, if any. Leave empty if deploying only JAR.
        String moduleName = "HealthSureEjb"; // EJB JAR name WITHOUT .jar
        String distinctName = "";
        String beanName = "RecipientBean"; // Class name of @Stateless bean
        String viewClassName = RecipientBeanRemote.class.getName();

        String jndi = "ejb:" + appName + "/" + moduleName + "/" + distinctName + "/" + beanName + "!" + viewClassName;

        return (RecipientBeanRemote) ctx.lookup(jndi);
    }
}
