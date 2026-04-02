package bpapi.ex_xml;

import java.sql.SQLException;
import java.text.ParseException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import bpapi.util.XMLHandler;

public class TEXT_XML extends ExternalXML {

	public TEXT_XML(Element element) throws DOMException, ParseException {
		
		if(element.getNodeName().contentEquals("TEXT_XML") == false) {
			throw new IllegalArgumentException("invalid element " + element.getNodeName());
		}
		
		name = element.getAttribute("NAME");
		
		if(name.trim().length() == 0) {
			throw new IllegalArgumentException("DB_XML NAME attribute must be set.");
		}
		
		int intervalSec = -1;

		try {
			intervalSec = Integer.parseInt(element.getAttribute("INTERVAL_SECOND"));
		}catch(Exception e) {
			throw new IllegalArgumentException("DB_XML INTERVAL_SECOND attribute must be set.");
		}
		
		interval = new XMLInterval(intervalSec);
		
		NodeList nodeList = element.getChildNodes();
		
		for(int i = 0; i < nodeList.getLength(); i++) {
			
			Node node = nodeList.item(i);
			
			if(node.getNodeName().contentEquals("XML_SCHEMA")) {
				
				xmlSchema = new XMLSchema((Element)node);
				
			}
		}
		
		if(xmlSchema == null) {
			throw new IllegalArgumentException("XML_SCHEMA must be set.");
		}
	}
	
	@Override
	public Document generateXML() throws SQLException, DOMException, ParserConfigurationException, IllegalArgumentException, IllegalAccessException, NoSuchFieldException, SecurityException {
		
		xmlDocument = generateDocument(xmlSchema);
		
		return xmlDocument;
	}

	private Document generateDocument(XMLSchema rootSchema) throws ParserConfigurationException, DOMException {
		
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		Document doc = builder.newDocument();
		
		shapeDocument(doc, rootSchema.root);
		
		return doc;
	}
	
	@SuppressWarnings("unused")
	private void shapeDocument(Document doc, XMLElement rootSchema) throws DOMException {
		
		Element rootElem = doc.createElement(rootSchema.name);
		doc.appendChild(rootElem);
				
		for(int i = 0; i < rootSchema.attributes.size(); i++) {
			
			XMLAttribute attr = rootSchema.attributes.get(i);
			rootElem.setAttribute(attr.name, attr.getValue());
		}
		
		for(int i = 0; i < rootSchema.childElements.size(); i++) {
			XMLElement child = rootSchema.childElements.get(i);
			shapeElement(doc, rootElem, rootSchema.childElements.get(i));
		}
	}
	
	private void shapeElement(Document doc, Element parent, XMLElement schemaElem) throws DOMException {
		
		Element currElem = null;
		
		if(schemaElem.uniqueElem) {

			currElem = (Element) XMLHandler.getSingleNode(doc, schemaElem.getXPathExpr());
			
			if(currElem == null) {
				
				currElem = doc.createElement(schemaElem.name);
				parent.appendChild(currElem);
			}
			
		}else {
			
			currElem = doc.createElement(schemaElem.name);
			parent.appendChild(currElem);
		}
		
		if(schemaElem.hasTextContent()) {
			if(schemaElem.useCData == false) {
				currElem.setTextContent(schemaElem.getTextContent());
			}else {
				currElem.appendChild(doc.createCDATASection(schemaElem.getTextContent()));
			}
		}
		
		for(int i = 0; i < schemaElem.attributes.size(); i++) {
			
			XMLAttribute attr = schemaElem.attributes.get(i);
			currElem.setAttribute(attr.name, attr.getValue());
		}
		
		for(int i = 0; i < schemaElem.childElements.size(); i++) {
			
			XMLElement xmlElem = schemaElem.childElements.get(i);
			shapeElement(doc, currElem, xmlElem);
		}
	}
}
