package org.javax.mail.utils.service;

import java.io.Closeable;
import java.io.IOException;

import org.condast.commons.ICredentialsProvider;
import org.javax.mail.utils.Dispatcher;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

@Component(immediate=true)
public class CredentialService implements Closeable{

	@Reference(
			cardinality = ReferenceCardinality.MANDATORY,
			policy = ReferencePolicy.DYNAMIC
			)
	private volatile ICredentialsProvider provider;

	private static Dispatcher dispatcher = Dispatcher.getInstance();

	@Activate
	public void activate() {
		dispatcher.setProvider(provider);	
	}	

	@Deactivate
	public void close() throws IOException {
		dispatcher.setProvider(null);
	}
}
