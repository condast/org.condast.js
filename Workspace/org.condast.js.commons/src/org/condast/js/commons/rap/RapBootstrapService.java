package org.condast.js.commons.rap;

import java.io.File;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.eclipse.rap.rwt.osgi.ApplicationLauncher;
import org.eclipse.rap.rwt.osgi.ApplicationReference;

import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.ServiceReference;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.http.HttpContext;
import org.osgi.service.http.HttpService;
import org.osgi.service.http.NamespaceException;

@Component(immediate = true, service = {})
public class RapBootstrapService {

    private static final Logger logger =
        Logger.getLogger(RapBootstrapService.class.getName());

    @Reference
    private ApplicationLauncher launcher;

    @Reference
    private HttpService httpService;

    private BundleContext context;

    private final Map<ServiceReference<NamedApplicationConfiguration>,
        NamedApplicationConfiguration> configurations =
            new LinkedHashMap<>();

    private final Map<ServiceReference<NamedApplicationConfiguration>,
        ApplicationReference> applications =
            new LinkedHashMap<>();

    @Activate
    synchronized void activate(BundleContext context) {
        this.context = context;

        configurations.forEach(this::startApplication);
    }
    
    @Deactivate
    synchronized void deactivate() {
        context = null;

        new ArrayList<>(applications.keySet())
            .forEach(this::stopApplication);

        configurations.clear();
    }

    @Reference(
        service = NamedApplicationConfiguration.class,
        cardinality = ReferenceCardinality.MULTIPLE,
        policy = ReferencePolicy.DYNAMIC,
        unbind = "unbindConfiguration"
    )
    synchronized void bindConfiguration(
            NamedApplicationConfiguration configuration,
            ServiceReference<NamedApplicationConfiguration> reference) {

        configurations.put(reference, configuration);

        if (context != null)
            startApplication(reference, configuration);
    }

    synchronized void unbindConfiguration(
            NamedApplicationConfiguration configuration,
            ServiceReference<NamedApplicationConfiguration> reference) {

        configurations.remove(reference);
        stopApplication(reference);
    }

    private void startApplication(
            ServiceReference<NamedApplicationConfiguration> reference,
            NamedApplicationConfiguration configuration) {

        if (applications.containsKey(reference))
            return;

        try {
            String contextName = (String) reference.getProperty(
                ApplicationLauncher.PROPERTY_CONTEXT_NAME);

            Object serviceId = reference.getProperty(
                Constants.SERVICE_ID);

            File resourceDirectory =
                context.getDataFile("rap-" + serviceId);

            if (resourceDirectory == null)
                throw new IllegalStateException(
                    "RAP resource directory unavailable");

            HttpService namedHttpService = new NamingHttpService(
            	httpService, configuration, contextName
            );

            ApplicationReference application = launcher.launch(
                configuration,
                namedHttpService,
                null,
                contextName,
                resourceDirectory.getAbsolutePath()
            );

            if (application == null)
                throw new IllegalStateException(
                    "RAP application launcher unavailable");

            applications.put(reference, application);

            logger.info("Started RAP application: " + contextName);

        } catch (RuntimeException e) {
            logger.log(Level.SEVERE,
                "Failed to start RAP application", e);
        }
    }

    private void stopApplication(
            ServiceReference<NamedApplicationConfiguration> reference) {

        ApplicationReference application =
            applications.remove(reference);

        if (application != null) {
            try {
                application.stopApplication();

                logger.info("Stopped RAP application");

            } catch (RuntimeException e) {
                logger.log(Level.SEVERE,
                    "Failed to stop RAP application", e);
            }
        }
    }
    
    private static final class NamingHttpService implements HttpService {

        private final HttpService delegate;
        private final NamedApplicationConfiguration configuration;
        private final String contextSegment;
        
        public NamingHttpService(HttpService delegate,
                NamedApplicationConfiguration configuration,
                String contextName) {

            this.delegate = delegate;
            this.configuration = configuration;
            this.contextSegment = (contextName == null || contextName.isEmpty())
                ? "" : "/" + contextName;
        }
        
        @Override
        public void registerServlet(String alias, Servlet servlet,
                Dictionary<?,?> initparams, HttpContext context)
                throws ServletException, NamespaceException {

            Dictionary<String, String> properties = new Hashtable<>();

            if (initparams != null) {
                Enumeration<?> keys = initparams.keys();

                while (keys.hasMoreElements()) {
                    String key = (String) keys.nextElement();
                    properties.put(key, (String) initparams.get(key));
                }
            }

            String path = alias;
            if (!contextSegment.isEmpty()
                    && alias.startsWith(contextSegment + "/"))
                path = alias.substring(contextSegment.length());
            
            Map<String, String> entryProperties =
                configuration.getEntryPointProperties(path);

            String name = entryProperties == null
                ? null
                : entryProperties.get(NamedApplicationConfiguration.S_SERVLET_NAME);

            if (properties.get(NamedApplicationConfiguration.S_SERVLET_NAME) == null)
                properties.put(NamedApplicationConfiguration.S_SERVLET_NAME,
                    name == null || name.isBlank() ? alias : name);            
 
            delegate.registerServlet(alias, servlet, properties, context);
        }

        @Override
        public void registerResources(String alias, String name,
                HttpContext context) throws NamespaceException {

            delegate.registerResources(alias, name, context);
        }

        @Override
        public void unregister(String alias) {
            delegate.unregister(alias);
        }

        @Override
        public HttpContext createDefaultHttpContext() {
            return delegate.createDefaultHttpContext();
        }
    }
}