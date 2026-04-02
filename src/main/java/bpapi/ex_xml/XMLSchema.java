package bpapi.ex_xml;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XMLSchema {

	public XMLElement root;
	
	public XMLSchema(Element element) {
		
		if(element.getNodeName().contentEquals("XML_SCHEMA") == false) {
			throw new IllegalArgumentException("invalid element " + element.getNodeName());
		}
		
		NodeList nodeList = element.getChildNodes();
		
		for(int i = 0; i < nodeList.getLength(); i++) {
			
			Node node = nodeList.item(i);
			
			if(node.getNodeName().contentEquals("ELEMENT")) {
				
				root = new XMLElement((Element)node);
				break;
			}
		}
		
		if(root == null) {
			throw new IllegalArgumentException("document root not found.");
		}
	}
	
	@SuppressWarnings("unused")
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || obj instanceof XMLSchema == false) {
			return false;
		}
		
		XMLSchema other = (XMLSchema)obj;
		
		// TO BE IMPLEMENTED...
		
		return true;
	}
}
