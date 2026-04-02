package bpapi.ex_xml;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;

import bpapi.log.IVRLog;

public abstract class ExternalXML {
	
	public String name;
	public XMLSchema xmlSchema;
	public XMLInterval interval;
	public XMLInterval fileInterval;
	
	public File fileDir;
	
	public boolean logContents;
	
	protected long lastUpdateTime;
	
	protected Document xmlDocument;
	
	public boolean connectionFailed;
	
	public boolean connectionCheck;
	
	protected ExternalXML() {}
	
	public int getInterval() {
		return interval.intervalSec;
	}
	
	public boolean isTimeToUpdate() {
		
		if(xmlDocument == null) {
			return true;
		}else {
			return interval.isTimeToUpdate();
		}
	}
	
	public boolean isTimeToWrite() {
		
		if(xmlDocument == null) {
			return true;
		}else {
			return fileInterval.isTimeToUpdate();
		}
	}
	
	public void updateLastUpdateTime() {
		interval.updateLastUpdateTime();
	}
	
	public void updateLastWriteTime() {
		fileInterval.updateLastUpdateTime();
	}
	
	protected Document getXMLDocument() {
		return xmlDocument;
	}
	
	public abstract Document generateXML() throws Exception;
	
	public void loadXML() throws Exception{
		
		if(fileDir == null) {
			throw new IOException("file info not set.");
		}
		
		File file = new File(fileDir, name);
		
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		xmlDocument = builder.parse(file);
		xmlDocument.getDocumentElement().normalize();

		interval.updateLastUpdateTime();
		fileInterval.updateLastUpdateTime();
		
		IVRLog.log(getClass(), "LOAD XML FROM FIlE[" + file.getAbsolutePath() + "]");
	}
	
	public void writeXML(){
		
		Writer out = null;
		File file = new File(fileDir, name);
		
		try {
			
			out = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
			
			Transformer transformer = TransformerFactory.newInstance().newTransformer();
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "5");
			DOMSource source = new DOMSource(xmlDocument);
			StreamResult result = new StreamResult(out);
			
			transformer.transform(source, result);
			out.flush();
		
		}catch(Exception e) {
			
			IVRLog.error(getClass(), "cannot write xml file." + file.getAbsolutePath(), e);
			
		}finally {
			try {
				if(out != null) out.close();
			} catch (IOException ignore) {}
		}
	}
	
	public static void main(String[] args) {
		
		String dir = "C:\\temp\\.\\";
		
		String fileName = "garbage.txt";
		
		File file = new File(dir + (dir.endsWith(File.separator)) + fileName);
		
		File file2 = new File(dir, fileName);
		
		System.out.println(file2.getAbsolutePath());
		
		file2 = file2.toPath().normalize().toFile();
		
		System.out.println(file2.getAbsolutePath());
		
	}
}
