package bpapi.ex_xml;

import java.sql.ResultSet;
import java.sql.SQLException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import bpapi.log.IVRLog;
import bpapi.util.XMLHandler;

public class ResultSetXMLConverter {

	public static Document convertResultSet(XMLSchema rootSchema, ResultSet resultSet) throws ParserConfigurationException, DOMException, SQLException {
		
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		Document doc = builder.newDocument();
		
		shapeDocument(doc, resultSet, rootSchema.root);
		
		return doc;
	}
	
	@SuppressWarnings("unused")
	private static void shapeDocument(Document doc, ResultSet resultSet, XMLElement rootSchema) throws DOMException, SQLException {
		
		Element rootElem = doc.createElement(rootSchema.name);
		doc.appendChild(rootElem);
		
		if(resultSet.next() == false) {
			IVRLog.log(ResultSetXMLConverter.class, "NO MORE DATA");
			return;
		}
		
		for(int i = 0; i < rootSchema.attributes.size(); i++) {
			
			XMLAttribute attr = rootSchema.attributes.get(i);
			rootElem.setAttribute(attr.name, attr.getValue(resultSet));
		}
		
		do {
			
			for(int i = 0; i < rootSchema.childElements.size(); i++) {
				XMLElement child = rootSchema.childElements.get(i);
				shapeElement(doc, resultSet, rootElem, rootSchema.childElements.get(i));
			}
			
		}while(resultSet.next());
	}
	
	private static void shapeElement(Document doc, ResultSet resultSet, Element parent, XMLElement schemaElem) throws DOMException, SQLException {
		
		Element currElem = null;
		
		if(schemaElem.uniqueElem) {

//			IVRLog.log(data, LogType.CALL, "SINGLE ELEM :[" + schemaElem.getXPathExpr(resultSet));
			
			currElem = (Element) XMLHandler.getSingleNode(doc, schemaElem.getXPathExpr(resultSet));
			
			if(currElem == null) {
				
				currElem = doc.createElement(schemaElem.name);
				parent.appendChild(currElem);
//				IVRLog.log(data, LogType.CALL, "NEW ELEMENT:" + currElem);
				
			}
			
		}else {
			
			currElem = doc.createElement(schemaElem.name);
			parent.appendChild(currElem);
		}
		
		if(schemaElem.hasTextContent()) {
			if(schemaElem.useCData == false) {
				currElem.setTextContent(schemaElem.getTextContent(resultSet));
			}else {
				currElem.appendChild(doc.createCDATASection(schemaElem.getTextContent(resultSet)));
			}
		}
		
		for(int i = 0; i < schemaElem.attributes.size(); i++) {
			
			XMLAttribute attr = schemaElem.attributes.get(i);
			currElem.setAttribute(attr.name, attr.getValue(resultSet));
		}
		
		for(int i = 0; i < schemaElem.childElements.size(); i++) {
			
			XMLElement xmlElem = schemaElem.childElements.get(i);
			shapeElement(doc, resultSet, currElem, xmlElem);
		}
	}
}
