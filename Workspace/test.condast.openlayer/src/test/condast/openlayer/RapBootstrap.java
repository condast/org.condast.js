package test.condast.openlayer;

import java.io.File;
import java.util.Dictionary;
import java.util.Enumeration;
import java.util.Hashtable;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.eclipse.rap.rwt.osgi.ApplicationLauncher;
import org.eclipse.rap.rwt.osgi.ApplicationReference;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.http.HttpContext;
import org.osgi.service.http.HttpService;
import org.osgi.service.http.NamespaceException;

@Component(immediate = true)
public final class RapBootstrap {

    @Reference
    private ApplicationLauncher launcher;

    @Reference
    private HttpService httpService;

    private ApplicationReference application;

    @Activate
    void activate(BundleContext bundleContext) {
        File resourceDirectory = bundleContext.getDataFile("rap-myapp");

        application = launcher.launch(
            new BasicApplication(),
            new NamingHttpService(httpService),
            null,
            "myapp",
            resourceDirectory.getAbsolutePath()
        );

        if (application == null) {
            throw new IllegalStateException("RAP application launcher is unavailable");
        }
    }

    @Deactivate
    void deactivate() {
        if (application != null) {
            application.stopApplication();
            application = null;
        }
    }
    
    private final class NamingHttpService implements HttpService {

        private static final String S_SERVLET_NAME = "servlet-name";

        private final HttpService delegate;

        public NamingHttpService(HttpService delegate) {
            this.delegate = delegate;
        }

        @Override
        public void registerServlet(String alias, Servlet servlet,
                Dictionary initparams, HttpContext context)
                throws ServletException, NamespaceException {

            Dictionary<String, String> properties = new Hashtable<>();

            if (initparams != null) {
                Enumeration<?> keys = initparams.keys();

                while (keys.hasMoreElements()) {
                    String key = (String) keys.nextElement();
                    properties.put(key, (String) initparams.get(key));
                }
            }

            if (properties.get(S_SERVLET_NAME) == null)
                properties.put(S_SERVLET_NAME, alias);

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