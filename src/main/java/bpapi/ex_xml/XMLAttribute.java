package bpapi.ex_xml;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.w3c.dom.Element;

public class XMLAttribute {

	public String name;
	public String column;
	public String constant;
	
	public XMLAttribute(Element element) {
		
		if(element.getNodeName().contentEquals("ATTRIBUTE") == false) {
			throw new IllegalArgumentException("invalid element " + element.getNodeName());
		}
	
		name = element.getAttribute("NAME");
		
		if(name.trim().length() == 0) {
			throw new IllegalArgumentException("invalid ELEMENT NAME " + element.getNodeName());
		}
		
		if(element.hasAttribute("COLUMN") == false && element.hasAttribute("CONSTANT") == false) {
			throw new IllegalArgumentException("ATTRIBUTE must have the one of COLUMN or CONSTANT.");
		}
		
		if(element.hasAttribute("COLUMN") == true && element.hasAttribute("CONSTANT") == true) {
			throw new IllegalArgumentException("ATTRIBUTE must have the one of COLUMN or CONSTANT.");
		}
		
		column = element.getAttribute("COLUMN");
		
		constant = element.getAttribute("CONSTANT");
		
		if(column.trim().length() == 0 && constant.trim().length() == 0) {
			throw new IllegalArgumentException("invalid COLUMN or CONSTANT value.");
		}
	}
	
	public String getValue(ResultSet resultSet) throws SQLException {
		if(column.trim().length() > 0) {
			return resultSet.getString(column);
		}else {
			return constant;
		}
	}
	
	public String getValue() {
		if(column.trim().length() > 0) {
			throw new IllegalArgumentException("column is not empty!!");
		}else {
			return constant;
		}
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || obj instanceof XMLAttribute == false) {
			return false;
		}
		
		XMLAttribute other = (XMLAttribute)obj;
		
		if(column.contentEquals(other.column) == false ||
				constant.contentEquals(other.constant) == false) {
			return false;
		}
		
		return true;
	}
	
	@Override
	public String toString() {
		return "[" + name + "]=[" + column + "]";
	}
}
