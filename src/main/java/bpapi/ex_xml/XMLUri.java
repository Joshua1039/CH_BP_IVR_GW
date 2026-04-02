package bpapi.ex_xml;

import org.w3c.dom.Element;

public class XMLUri {
	
	public String method;
	public String endPoint;

	public int connTimeout;
	public int readTimeout;
	
	public String postPayload = "";

	public XMLUri(Element elem) {
		
		method = elem.getAttribute("METHOD");
		endPoint = elem.getAttribute("ENDPOINT");
		
		connTimeout = Integer.parseInt(elem.getAttribute("CONNTIMEOUT"));
		readTimeout = Integer.parseInt(elem.getAttribute("READTIMEOUT"));
		
		if(method.contentEquals("GET")) {
			
		}else if(method.contentEquals("POST")) {
			
		}else {
			throw new IllegalArgumentException("invalid URI_XML method[" + method + "]");
		}
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || obj instanceof XMLUri == false) {
			return false;
		}
		
		XMLUri other = (XMLUri)obj;
		
		if(method.contentEquals(other.method) == false) {
			return false;
		}
		
		if(endPoint.contentEquals(other.endPoint) == false) {
			return false;
		}
		
		if(connTimeout != other.connTimeout) {
			return false;
		}
		
		if(readTimeout != other.readTimeout){
			return false;
		}
		
		if(postPayload.contentEquals(other.postPayload) == false) {
			return false;
		}
		
		return true;
	}
}
