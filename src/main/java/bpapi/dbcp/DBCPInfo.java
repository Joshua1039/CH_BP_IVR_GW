package bpapi.dbcp;

import java.util.Properties;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class DBCPInfo {

	public String name;
	public String driver;
	public String url;
	public String userName;
	public String password;
	public int initialSize = 0;
	public int maxActive = -1;
	public int maxIdle = 0;
	public int maxWait = -1;
	public String validationQuery;
	
	public String ip;
	public int port;
	
	public Properties props = new Properties();
	
	public DBCPInfo(Element element) {
		
		if(element.getNodeName().contentEquals("DBCP") == false) {
			throw new IllegalArgumentException("invalid element name." + element.getNodeName());
		}
		
		name = element.getAttribute("NAME");
		
		if(name.trim().length() == 0) {
			throw new IllegalArgumentException("invalid dbcp name.");
		}
		
		NodeList nodeList = element.getChildNodes();
		
		try {
		
			for(int i = 0; i < nodeList.getLength(); i++) {
				
				Node node = nodeList.item(i);
				
				if(node.getNodeName().contentEquals("DRIVER")) {
					
					driver = node.getTextContent();
					
				}else if(node.getNodeName().contentEquals("URL")) {
					
					url = node.getTextContent();
					
				}else if(node.getNodeName().contentEquals("USER_NAME")) {
					
					userName = node.getTextContent();
					
				}else if(node.getNodeName().contentEquals("PASSWORD")) {
					
					password = node.getTextContent();
					
				}else if(node.getNodeName().contentEquals("INITIAL_SIZE")) {
					
					initialSize = Integer.parseInt(node.getTextContent());
				
				}else if(node.getNodeName().contentEquals("MAX_ACTIVE")) {
					
					maxActive = Integer.parseInt(node.getTextContent());
					
				}else if(node.getNodeName().contentEquals("MAX_IDLE")) {
					
					maxIdle = Integer.parseInt(node.getTextContent());
					
				}else if(node.getNodeName().contentEquals("MAX_WAIT")) {
					
					maxWait = Integer.parseInt(node.getTextContent());
					
				}else if(node.getNodeName().contentEquals("VALIDATION_QUERY")) {
					
					validationQuery = node.getTextContent();
					
				}else if(node.getNodeName().contentEquals("PROPERTY")) {
					
					Element elem = (Element)node;
					props.setProperty(elem.getAttribute("KEY"), elem.getAttribute("VALUE"));
					
				}else if(node.getNodeName().contentEquals("IP")) {
					
					ip = node.getTextContent();
					
				}else if(node.getNodeName().contentEquals("PORT")) {
					
					port = Integer.parseInt(node.getTextContent());
				}
			}
		
		}catch(Exception e) {
			
//			IVRLog.log(data, LogType.ERROR, "cannot make DBCPInfo", e);
			throw new IllegalArgumentException("invalid DBCPInfo", e);
		}
		
		if(driver == null || driver.trim().length() == 0) {
			throw new IllegalArgumentException("invalid DBCPInfo.DRIVER");
		}
		
		if(url == null || url.trim().length() == 0) {
			throw new IllegalArgumentException("invalid DBCPInfo.URL");
		}
		
		if(userName == null || userName.trim().length() == 0) {
			throw new IllegalArgumentException("invalid DBCPInfo.USER_NAME");
		}
		
		if(password == null || password.trim().length() == 0) {
			throw new IllegalArgumentException("invalid DBCPInfo.PASSWORD");
		}
		
		if(maxActive == -1) {
			throw new IllegalArgumentException("invalid DBCPInfo.MAX_ACTIVE");
		}
		
		if(maxWait == -1) {
			throw new IllegalArgumentException("invalid DBCPInfo.MAX_WAIT");
		}
	}
	
	@Override
	public boolean equals(Object object) {
		
		if(object == null || (object instanceof DBCPInfo) == false) {
			return false;
		}
		
		DBCPInfo other = (DBCPInfo) object;
		
		if(name.contentEquals(other.name) == false) {
			return false;
		}
		
		if(driver.contentEquals(other.driver) == false) {
			return false;
		}
		
		if(url.contentEquals(other.url) == false) {
			return false;
		}
		
		if(userName.contentEquals(other.userName) == false) {
			return false;
		}
		
		if(password.contentEquals(other.password) == false) {
			return false;
		}
		
		if(initialSize != other.initialSize) return false;
		
		if(maxActive != other.maxActive) return false;
		
		if(maxIdle != other.maxIdle) return false;
		
		if(maxWait != other.maxWait) return false;
		
		if(ip != null && ip.equals(other.ip) == false) return false;
		
		if(port != other.port) return false;
		
		return true;
	}
	
	@Override
	public String toString() {
		return name + "/" + driver + "/" + url + "/" + userName + "/" + password + "/" + maxActive + "/" + maxIdle + "/" + maxWait;
	}
}
