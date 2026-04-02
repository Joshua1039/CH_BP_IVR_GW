package bpapi.ex_xml;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XMLElement {
	
	public String name;
	public String column;
	public String constant;
	
	public boolean uniqueElem;
	public boolean useCData;
	public boolean useConstant;
	
	public List<XMLAttribute> attributes = new ArrayList<>();
	public List<XMLElement> childElements = new ArrayList<>();
	
	public XMLElement(Element element) {
		
		if(element.getNodeName().contentEquals("ELEMENT") == false) {
			throw new IllegalArgumentException("invalid element " + element.getNodeName());
		}
		
		name = element.getAttribute("NAME");
		
		if(name.trim().length() == 0) {
			throw new IllegalArgumentException("invalid ELEMENT NAME " + element.getNodeName());
		}
		
		if(element.hasAttribute("COLUMN") == true && element.hasAttribute("CONSTANT") == true) {
			
			throw new IllegalArgumentException("ELEMENT must have only one of COLUMN or CONSTANT");
			
		}else if(element.hasAttribute("COLUMN") == false && element.hasAttribute("CONSTANT") == false) {
			
			useConstant = true;
			
		}else {
			
			column = element.getAttribute("COLUMN");
			
			constant = element.getAttribute("CONSTANT");
			
			if(column.trim().length() == 0 && constant.trim().length() == 0) {
				throw new IllegalArgumentException("invalid COLUMN or CONSTANT value.");
			}
			
			if(column.trim().length() == 0 && constant.trim().length() > 0) {
				useConstant = true;
			}
		}
		
		uniqueElem = Boolean.parseBoolean(element.getAttribute("UNIQUE"));
		
		useCData = Boolean.parseBoolean(element.getAttribute("CDATA"));
		
		NodeList nodeList = element.getChildNodes();
		
		for(int i = 0; i < nodeList.getLength(); i++) {
			
			Node node = nodeList.item(i);
			
			if(node.getNodeName().contentEquals("ATTRIBUTE")) {
				
				attributes.add(new XMLAttribute((Element)node));
				
			}else if(node.getNodeName().contentEquals("ELEMENT")) {
				
				childElements.add(new XMLElement((Element)node));
			}
		}
	}
	
	public String getXPathExpr(ResultSet resultSet) throws SQLException {
		
		StringBuilder builder = new StringBuilder("//" + name);
		
		for(int i = 0; i < attributes.size(); i++) {
		
			if(i == 0) {
				builder.append("[");
			}
			
			XMLAttribute attr = attributes.get(i);
			builder.append("@" + attr.name + "='" + attr.getValue(resultSet) + "'");
			
			if(i < attributes.size() - 1) {
				builder.append(" and ");
			}else {
				builder.append("]");
			}
		}
		
		return builder.toString();
	}
	
	public String getXPathExpr() {
		
		StringBuilder builder = new StringBuilder("//" + name);
		
		for(int i = 0; i < attributes.size(); i++) {
			XMLAttribute attr = attributes.get(i);
			builder.append("[@" + attr.name + "='" + attr.getValue() + "'");
			if(i < attributes.size() - 1) {
				builder.append(" and ");
			}else {
				builder.append("]");
			}
		}
		
		return builder.toString();
	}
	
	public boolean hasTextContent() {
		if(column == null && constant == null) {
			return false;
		}else {
			return true;
		}
	}
	
	public String getTextContent(ResultSet resultSet) throws SQLException {
		
		if(hasTextContent()) {
			
			if(useConstant) {
				
				return constant;
				
			}else {

				return resultSet.getString(column);
			}
			
		}else {
			
			return "";
		}
	}
	
	public String getTextContent() {
		
		if(hasTextContent()) {
			
			if(useConstant) {
				
				return constant;
				
			}else {

				throw new IllegalStateException("not use constants.");
			}
			
		}else {
			
			return "";
		}
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || obj instanceof XMLElement == false) {
			return false;
		}
		
		XMLElement other = (XMLElement)obj;
		
		if(name.contentEquals(other.name) == false) {
			return false;
		}
		
		if(hasTextContent() != other.hasTextContent()) {
			return false;
		}
		
		if(useCData != other.useCData) {
			return false;
		}
		
		if(uniqueElem != other.uniqueElem) {
			return false;
		}
		
		if(hasTextContent()) {
			
			if(useConstant) {
				
				if(constant.contentEquals(other.constant) == false) {
					return false;
				}
				
			}else {
				
				if(column.contentEquals(other.column) == false) {
					return false;
				}
			}
		}
		
		if(attributes.size() != other.attributes.size()) {
			return false;
		}
		
		for(int i = 0; i < attributes.size(); i++) {
			if(attributes.get(i).equals(other.attributes.get(i)) == false) {
				return false;
			}
		}
		
		for(int i = 0; i < childElements.size(); i++) {
			if(childElements.get(i).equals(other.childElements.get(i)) == false) {
				return false;
			}
		}
		
		return true;
	}
}
