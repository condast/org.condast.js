package org.condast.js.commons.rwt;

import org.eclipse.rap.rwt.application.EntryPoint;

public interface IEntryPage{

	public static final String S_PARAMETER_PATH = "path";

	String toString();

	String toPath();

	String getTitle();
	
	String getDomain();
	
	void setDomain( String domain );

	EntryPoint getEntryPoint();
	
	public boolean equals( IEntryPage page );

}