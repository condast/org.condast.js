package test.openlayers.map;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.rap.rwt.application.Application;
import org.eclipse.rap.rwt.application.Application.OperationMode;
import org.eclipse.rap.rwt.application.ApplicationConfiguration;
import org.eclipse.rap.rwt.client.WebClient;

import org.eclipse.rap.rwt.osgi.ApplicationLauncher;

public class BasicApplication implements ApplicationConfiguration {

    public void configure(Application application) {
        Map<String, String> properties = new HashMap<String, String>();
        properties.put(WebClient.PAGE_TITLE, "Hello RAP");
        application.setOperationMode( OperationMode.SWT_COMPATIBILITY );       
        application.addEntryPoint("/home", BasicEntryPoint.class, properties);
    }

}
