package bpapi.tts;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class TTSConfig implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -4844263565302352251L;
	
	public TTSBrand brand;
	
	public List<TTSServer> serverList = new ArrayList<TTSServer>();
	public int port;
	
	public String path;
	public int connTimeout;
	public int readTimeout;
	
	public int fastSpeed;
	public int normalSpeed;
	public int slowSpeed;
	
	public int charset;
	public int volume;
	public int format;
	public int pitch;
	public int voiceDB = 10;
	
	public TTSConfig(Element ttsNode) {
		
		brand = TTSBrand.valueOf(ttsNode.getAttribute("BRAND"));
		
		NodeList nodeList = ttsNode.getChildNodes();
		
		for(int i = 0; i < nodeList.getLength(); i++) {
			
			Node node = nodeList.item(i);
			
			if(node.getNodeName().contentEquals("SERVER")) {
				
				NodeList childList = node.getChildNodes();
				TTSServer server = new TTSServer();
				
				for(int k = 0; k < childList.getLength(); k++) {
					
					Node child = childList.item(k);
					
					if(child.getNodeName().contentEquals("IP")) {
						server.ip = child.getTextContent();
					}else if(child.getNodeName().contentEquals("PORT")) {
						server.port = child.getTextContent();
					}else if(child.getNodeName().contentEquals("NAME")) {
						server.name = child.getTextContent();
					}
				}
				
				serverList.add(server);
				
			}else if(node.getNodeName().contentEquals("PATH")) {
				
				path = node.getTextContent();
				
				if(path.endsWith(File.separator) == false) {
					path += File.separator;
				}
				
			}else if(node.getNodeName().contentEquals("CONNTIMEOUT")) {
				connTimeout = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("READTIMEOUT")) {
				readTimeout = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("SPEED")) {
				
				NodeList childList = node.getChildNodes();
				
				for(int k = 0; k < childList.getLength(); k++) {
					
					Node child = childList.item(k);
					
					if(child.getNodeName().contentEquals("FAST")) {
						fastSpeed = Integer.parseInt(child.getTextContent());
					}else if(child.getNodeName().contentEquals("NORMAL")) {
						normalSpeed = Integer.parseInt(child.getTextContent());
					}else if(child.getNodeName().contentEquals("SLOW")) {
						slowSpeed = Integer.parseInt(child.getTextContent());
					}
				}
				
			}else if(node.getNodeName().contentEquals("PORT")) {
				port = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("CHARSET")) {
				charset = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("VOLUME")) {
				volume = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("FORMAT")) {
				format = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("VOICEDB")) {
				voiceDB = Integer.parseInt(node.getTextContent());
			}else if(node.getNodeName().contentEquals("PITCH")) {
				pitch = Integer.parseInt(node.getTextContent());
			}
		}
	}
	
	@Override
	public String toString() {
		return brand + ":" + serverList + ":" + path + ":" + normalSpeed + ":" + "volume(" + volume + ") voiceDB(" + voiceDB + ")";
	}
	
	public int getMentSpeed(TTSMentSpeed speed) {
		
		if(speed == TTSMentSpeed.fast) {
			return fastSpeed;
		}else if(speed == TTSMentSpeed.slow) {
			return slowSpeed;
		}else {
			return normalSpeed;
		}
	}
}
