package bpapi.util;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XMLHandler {

	public static String getXmlStr(Document doc, String xpathExpr, String defaultVal) {
		
		try {
			
			XPath xpath = XPathFactory.newInstance().newXPath();
			XPathExpression expr = xpath.compile(xpathExpr);
			Node node = (Node)expr.evaluate(doc, XPathConstants.NODE);
			
			if(node == null) {
				return defaultVal;
			}else {
				return node.getTextContent();
			}
			
		}catch(Exception e) {
			
			return defaultVal;
		}
	}
	
	public static int getXmlInt(Document doc, String xpathExpr, int defaultVal) {
		
		try {
			
			XPath xpath = XPathFactory.newInstance().newXPath();
			XPathExpression expr = xpath.compile(xpathExpr);
			Node node = (Node)expr.evaluate(doc, XPathConstants.NODE);
			
			if(node == null) {
				return defaultVal;
			}else {
				return Integer.parseInt(node.getTextContent());
			}
			
		}catch(Exception e) {
			
			return defaultVal;
		}
	}
	
	public static long getXmlLong(Document doc, String xpathExpr, long defaultVal) {
		
		try {
			
			XPath xpath = XPathFactory.newInstance().newXPath();
			XPathExpression expr = xpath.compile(xpathExpr);
			Node node = (Node)expr.evaluate(doc, XPathConstants.NODE);
			
			if(node == null) {
				return defaultVal;
			}else {
				return Long.parseLong(node.getTextContent());
			}
			
		}catch(Exception e) {
			
			return defaultVal;
		}
	}
	
	public static double getXmlDouble(Document doc, String xpathExpr, double defaultVal) {
		
		try {
			
			XPath xpath = XPathFactory.newInstance().newXPath();
			XPathExpression expr = xpath.compile(xpathExpr);
			Node node = (Node)expr.evaluate(doc, XPathConstants.NODE);
			
			if(node == null) {
				return defaultVal;
			}else {
				return Double.parseDouble(node.getTextContent());
			}
			
		}catch(Exception e) {
			
			return defaultVal;
		}
	}
	
	public static Node getSingleNode(Document doc, String xpathExpr) {
		
		try {
			
			XPath xpath = XPathFactory.newInstance().newXPath();
			XPathExpression expr = xpath.compile(xpathExpr);
			return (Node)expr.evaluate(doc, XPathConstants.NODE);
			
		}catch(Exception e) {
			return null;
		}
	}
	
	public static NodeList getNodeList(Document doc, String xpathExpr) {
		
		try {
			
			XPath xpath = XPathFactory.newInstance().newXPath();
			XPathExpression expression = xpath.compile(xpathExpr);
			NodeList nodeList = (NodeList) expression.evaluate(doc, XPathConstants.NODESET);
			
			return nodeList;
			
		}catch(Exception e) {
			return null;
		}
	}
}
