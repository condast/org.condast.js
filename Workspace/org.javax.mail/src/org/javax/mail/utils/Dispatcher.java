package org.javax.mail.utils;

import java.io.IOException;
import java.util.Properties;
import java.util.logging.Logger;

import org.condast.commons.ICredentialsProvider;
import org.condast.commons.project.IConfig;

public class Dispatcher {
	
	private static Dispatcher service = new Dispatcher();

	private ICredentialsProvider provider;
	
	private IConfig config;

	private Logger logger = Logger.getLogger( this.getClass().getName());

	private Dispatcher(  ) {
		super();
	}

	public static Dispatcher getInstance(){
		return service;
	}

	public IConfig getConfig() {
		return config;
	}

	public void setConfig(IConfig config) {
		this.config = config;
	}

	public ICredentialsProvider getProvider() {
		return provider;
	}

	public void setProvider(ICredentialsProvider provider) {
		this.provider = provider;
	}
	
	public void augmentProperties(String unitName, Properties credentials) {
		try {
			this.provider.augmentProperties(unitName, credentials);

			logger.fine("JDBC URL: " +
					credentials.getProperty("javax.persistence.jdbc.url"));

			logger.fine("JDBC user: " +
					credentials.getProperty("javax.persistence.jdbc.user"));

			String password = credentials.getProperty(
					"javax.persistence.jdbc.password");

			logger.fine("Password resolved: " +
					(password != null
					&& !password.isBlank()
					&& !password.contains("${")));

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}