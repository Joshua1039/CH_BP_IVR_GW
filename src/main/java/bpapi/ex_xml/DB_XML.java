package bpapi.ex_xml;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;

import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import bpapi.dbcp.DBCPManager;

public class DB_XML extends ExternalXML {
	
	public String dbcpName;
	public SQLQuery sqlQuery;
	public int timeout = -1;
	
	public DB_XML(Element element) throws DOMException, ParseException {
		
		if(element.getNodeName().contentEquals("DB_XML") == false) {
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
		
		intervalSec = -1;
		
		try {
			intervalSec = Integer.parseInt(element.getAttribute("FILE_INTERVAL_SECOND"));
		}catch(Exception e) {
//			throw new IllegalArgumentException("DB_XML FILE_INTERVAL_SECOND attribute must be set.");
		}
		
		fileInterval = new XMLInterval(intervalSec);
		
		if(fileInterval.intervalSec > 0) {
		
			fileDir = new File(element.getAttribute("FILEDIR"));
			
			if(fileDir.exists() == false) {
				fileDir.mkdirs();
			}
			
			if(fileDir.exists() == false || fileDir.isDirectory() == false) {
				throw new IllegalArgumentException(fileDir.getAbsolutePath() + " does not exist or is not a directory.");
			}
		}
		
		logContents = Boolean.parseBoolean(element.getAttribute("LOGCONTENTS"));
		
		connectionCheck = Boolean.parseBoolean(element.getAttribute("CONNECTIONCHECK"));

		NodeList nodeList = element.getChildNodes();
		
		for(int i = 0; i < nodeList.getLength(); i++) {
			
			Node node = nodeList.item(i);
			
			if(node.getNodeName().contentEquals("DBCP")) {
				
				dbcpName = node.getTextContent();
				
			}else if(node.getNodeName().contentEquals("QUERY")) {
				
				sqlQuery = SQLQuery.parseSQLQueryStr(node.getTextContent());
			
				try {
					timeout = Integer.parseInt(((Element)node).getAttribute("TIMEOUT"));
				}catch(Exception ignore) {
					timeout = -1;
				}
				
			}else if(node.getNodeName().contentEquals("XML_SCHEMA")) {
				
				xmlSchema = new XMLSchema((Element)node);
			}
		}
		
		if(dbcpName == null) {
			throw new IllegalArgumentException("DBCP name must be set.");
		}
		
		if(sqlQuery == null) {
			throw new IllegalArgumentException("QUERY must be set.");
		}
		
		if(xmlSchema == null) {
			throw new IllegalArgumentException("XML_SCHEMA must be set.");
		}
		
//		if(DBCPManager.isRegistered(dbcpName) == false) {
//			throw new IllegalArgumentException("[" + dbcpName + "] is unknown DBCP name.");
//		}
	}
	
	@Override
	public Document generateXML() throws SQLException, DOMException, ParserConfigurationException, IllegalArgumentException, IllegalAccessException, NoSuchFieldException, SecurityException {
		
		Connection conn = null;
		PreparedStatement stmt = null;
		ResultSet resultSet = null;
		
		try {
		
			conn = DBCPManager.getConnection(dbcpName);
			
			stmt = conn.prepareStatement(sqlQuery.getQueryStr());
			
			if(timeout > 0) {
				stmt.setQueryTimeout(timeout);
			}
			
			for(int i = 0; i < sqlQuery.getParameterCount(); i++) {
				
				SQLParameter param = sqlQuery.getParameter(i);
				
				if(param.isReadyToUse()) {
					
					stmt.setString(i + 1, param.getValue());
				
				}else {
				
					stmt.setString(i + 1, param.getValue());
				}
			}
			
			resultSet = stmt.executeQuery();
			
			xmlDocument = ResultSetXMLConverter.convertResultSet( xmlSchema, resultSet);
	
			return xmlDocument;
			
		}finally {
			
			if(resultSet != null) {
				try { resultSet.close(); }catch(Exception ignore) {}
			}
			
			if(stmt != null) {
				try { stmt.close(); }catch(Exception ignore) {}
			}
			
			if(conn != null) {
				try { conn.close(); }catch(Exception ignore) {}
			}
		}
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || (obj instanceof DB_XML) == false) {
			return false;
		}
		
		DB_XML other = (DB_XML)obj;
		
		if(name.contentEquals(other.name) == false) {
			return false;
		}
		
		if(interval.intervalSec != other.interval.intervalSec) {
			return false;
		}
		
		if(fileInterval.intervalSec != other.fileInterval.intervalSec) {
			return false;
		}
		
		if(dbcpName.contentEquals(other.dbcpName) == false) {
			return false;
		}
		
		if(sqlQuery.equals(other.sqlQuery) == false) {
			return false;
		}
		
		if(xmlSchema.equals(other.xmlSchema) == false) {
			return false;
		}
		
		return true;
	}
	
	@Override
	public String toString() {
		
		return name + ":" + interval.intervalSec + ":" + dbcpName;
	}
}
