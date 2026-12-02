package org.openlayer.map.http;

import java.util.logging.Logger;

import org.openlayer.map.core.IOpenLayerContext;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.http.whiteboard.propertytypes.HttpWhiteboardFilterName;
import org.osgi.service.http.whiteboard.propertytypes.HttpWhiteboardResource;

@Component( service = WebResources.class )
@HttpWhiteboardFilterName( MapFilter.S_FILTER_NAME )
@HttpWhiteboardResource(pattern=WebResources.S_FILTER_PATTERN, prefix="/WEB-INF")
public class WebResources {

	private Logger logger = Logger.getLogger(WebResources.class.getName());

	//Needed for Apache Karaf
	protected static final String S_FILTER_NAME = IOpenLayerContext.S_OPENLAYER_CONTEXT + ".static-resource";
	protected static final String S_FILTER_PATTERN = IOpenLayerContext.S_OPENLAYER_WEB_URL + "/*";

	public WebResources() {
		logger.info("**** RESOURCES LOADED: " + this.getClass().getName()); 
	}
}
