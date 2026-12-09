package org.condast.js.commons.rap;

import java.util.Collections;
import java.util.Map;

import org.eclipse.rap.rwt.application.ApplicationConfiguration;

public interface NamedApplicationConfiguration extends ApplicationConfiguration {

	public static final String S_SERVLET_NAME = "servlet-name";

    default Map<String, String> getEntryPointProperties(String alias) {
        return Collections.emptyMap();
    }
}
