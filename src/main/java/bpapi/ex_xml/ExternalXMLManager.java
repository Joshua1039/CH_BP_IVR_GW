package bpapi.ex_xml;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExternalXMLManager {
	
//	private static final Logger log = LoggerFactory.getLogger(ExternalXMLManager.class);
//	
//	private static ExternalXMLManager _instance;
//	
//	private Map<String, ExternalXML> externalXmlMap = new HashMap<>();
//	
//	private ExternalXMLManager() {}
//	
//	public synchronized static void updateExternalXML(ExternalXML externalXml, boolean enforceUpdate) throws Exception {
//		
//		if(_instance == null) {
//			_instance = new ExternalXMLManager();
//		}
//		
//		ExternalXML exXml = _instance.externalXmlMap.get(externalXml.name);
//		
//		if(enforceUpdate == true) {
//			
//			if(exXml != null) {
//				_instance.externalXmlMap.remove(exXml.name);
//				exXml = null;
//			}
//		}
//		
//		if(exXml != null && exXml.connectionFailed == true) {
//			return;
//		}
//		
////		IVRLog.log(data, LogType.PACKET, enforceUpdate + "  " + externalXml.name + " CHECKCONN=" + externalXml.connectionCheck + " CONNFAILED=" + externalXml.connectionFailed);
//		
//		if(externalXml.connectionCheck == true && externalXml.checkConnection() == false) {
//			
//			log.error("CHECK CONNECTION FAILED.");
//			
//			if(XMLConfig.hasCachedXml(data, externalXml.name) == false) {
//				
//				externalXml.loadXML(data);
//				XMLConfig.registerXml(data, externalXml.name, externalXml.getXMLDocument());
//				IVRLog.log(data, LogType.PACKET, "LOADED LOCAL XML[" + externalXml.name + "]");
//				
//			}else {
//				
////				IVRLog.log(data, LogType.PACKET, "WILL USE CACHED XML[" + externalXml.name + "]");
//			}
//			
//			externalXml.connectionFailed = true;
//			_instance.externalXmlMap.put(externalXml.name, externalXml);
//			return;
//			
//		}
//		
//		try {
//		
//			ExternalXML cached = _instance.externalXmlMap.get(externalXml.name);
//			
//			if(enforceUpdate == true || cached == null || cached.equals(externalXml) == false) {
//				
//				externalXml.generateXML(data);
//				externalXml.updateLastUpdateTime();
//				
//				_instance.externalXmlMap.put(externalXml.name, externalXml);
//				
//				externalXml.writeXML(data);
//				externalXml.updateLastWriteTime();
//				
//				IVRLog.log(data, LogType.CALL, "LOADED XML DOC[" + externalXml.name + "]:" + (externalXml.logContents ? XMLConfig.printXml(externalXml.xmlDocument) : ""));
//				
//				XMLConfig.registerXml(data, externalXml.name, externalXml.getXMLDocument());
//				return;
//			
//			}else {
//				
//				if(cached.isTimeToUpdate() == false) {
//					
////					IVRLog.log(data, LogType.CALL, "USE CACHED XML DOC[" + externalXml.name + "]:" + (externalXml.logContents ? XMLConfig.printXml(cached.xmlDocument) : ""));
//		
//					if(cached.isTimeToWrite()) {
//						cached.writeXML(data);
//						cached.updateLastWriteTime();
//					}
//					
//					return;
//				
//				}else {
//	
//					cached.generateXML(data);
//					cached.updateLastUpdateTime();
//	
//					if(cached.isTimeToWrite()) {
//						cached.writeXML(data);
//						cached.updateLastWriteTime();
//					}
//					
//					IVRLog.log(data, LogType.CALL, "OUTOFDATE XML DOC[" + externalXml.name + "]:" + (externalXml.logContents ? XMLConfig.printXml(cached.xmlDocument) : ""));
//					
//					return;
//				}
//			}
//			
//		}catch(Exception e) {
//			
//			IVRLog.log(data, LogType.ERROR, e.toString(), e);
//			externalXml.loadXML(data);
//			XMLConfig.registerXml(data, externalXml.name, externalXml.getXMLDocument());			
//		}
//	}
}
