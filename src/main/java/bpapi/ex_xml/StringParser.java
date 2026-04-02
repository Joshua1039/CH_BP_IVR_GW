package bpapi.ex_xml;

import java.text.ParseException;
import java.util.Vector;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import bpapi.util.XMLHandler;

public class StringParser {

	protected char[] buffer;
	protected int bufferLen;
	protected int ptr;
	protected int savedPtr;
	
	protected StringParser() {}
	
	public StringParser(String buffer) {
		
		this.buffer = buffer.toCharArray();
		bufferLen = buffer.length();
		ptr = 0;
	}
	
	public String nextToken() {
		
		int startIdx = ptr;
		
		while(ptr < bufferLen) {
			
			char c = buffer[ptr];
			ptr++;
			
			if(c == '\n') {
				break;
			}
		}
		
		return String.valueOf(buffer, startIdx, ptr - startIdx);
	}
	
	public boolean hasMoreChars() {
		return ptr < bufferLen;
	}
	
	public static boolean isHexDigit(char ch) {
		
		return (ch >= 'A' && ch <= 'F') ||
			   (ch >= 'a' && ch <= 'f') ||
			   isDigit(ch);
	}
	
	public static boolean isDigit(char ch) {
		
		if(ch <= 127) {
			return (ch <= '9' && ch >= '0');
		}else {
			return Character.isDigit(ch);
		}
	}
	
	public static boolean isAlpha(char ch) {
		if(ch <= 127) {
			return ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z'));
		}else {
			return Character.isLowerCase(ch) || Character.isUpperCase(ch);
		}
	}
	
	public static boolean isAlphaDigit(char ch) {
		if(ch <= 127) {
			return ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch <= '9' && ch >= '0'));
		}else {
			return Character.isLowerCase(ch) || Character.isUpperCase(ch) || Character.isDigit(ch);
		}
	}
	
	public String getLine() {
		
		int startIdx = ptr;
		
		while(ptr < bufferLen && buffer[ptr] != '\n') {
			ptr++;
		}
		
		if(ptr < bufferLen && buffer[ptr] == '\n') {
			ptr++;
		}
		
		return String.valueOf(buffer, startIdx, ptr - startIdx);
	}
	
	public String peekLine() {
		
		int curPos = ptr;
		String retVal = this.getLine();
		ptr = curPos;
		return retVal;
	}
	
	public char lookAhead() throws ParseException {
		return lookAhead(0);
	}
	
	public char lookAhead(int k) throws ParseException {
		
		int index = ptr + k;
		return index < buffer.length ? buffer[index] : '\0';
	}
	
	public char getNextChar() throws ParseException {
		
		if(ptr >= bufferLen) {
			throw new ParseException(new String(buffer) + " getNextChar: End of Buffer", ptr);
		}else {
			return buffer[ptr++];
		}
	}
	
	public void consume() {
		ptr = savedPtr;
	}
	
	public void consume(int k) {
		ptr += k;
	}
	
	public Vector<String> getLines(){
		
		Vector<String> result = new Vector<String>();
		
		while(hasMoreChars()) {
			String line = getLine();
			result.addElement(line);
		}
		
		return result;
	}
	
	public String getNextToken(char delim) throws ParseException {
		
		int startIdx = ptr;
		
		while(true) {
			
			char la = lookAhead(0);
			
			if(la == delim) {
				break;
			}else if(la == '\0') {
				throw new ParseException("EOL reached.", 0);
			}
			
			consume(1);
		}
		
		return String.valueOf(buffer, startIdx, ptr - startIdx);
	}
	
	public int indexOf(char delim) {
		
		if(hasMoreChars() == false) return -1;
		
		int startIdx = ptr;
		
		for(int i = startIdx; i < bufferLen; i++) {
			
			if(buffer[i] == delim) {
				return i;
			}
		}
		
		return -1;
	}
	
	public String getRest() throws ParseException {
		
		if(hasMoreChars()) {
			
			int startIdx = ptr;
			ptr = bufferLen;
			return String.valueOf(buffer, startIdx, bufferLen - startIdx);
			
		}else {
			
			throw new ParseException("EOL reached.", 0);
		}
	}
	
	public boolean startsWith(char ch) {
		
		if(buffer[ptr] == ch) {
			return true;
		}else {
			return false;
		}
	}
	
	public boolean endsWith(char ch) {
		
		if(buffer[bufferLen - 1] == ch) {
			return true;
		}else {
			return false;
		}
	}
	
	public int countChar(char ch) {
		
		int startIdx = ptr;
		int count = 0;
		
		for(int i = startIdx; i < bufferLen; i++) {
			
			if(buffer[i] == ch) {
				count++;
			}
		}
		
		return count;
	}
	
	public static void main(String[] args) throws Exception {
		
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		Document doc = builder.parse("C:\\AOD-8.1.1\\workspace\\EPStartKit\\WEB-INF\\src\\com\\ecs\\vp\\ivr_vars\\IVRCONFIG.xml");
		doc.getDocumentElement().normalize();					
		
		Element elem = (Element) XMLHandler.getSingleNode(doc, "/IVRCONFIG/DB_XML/QUERY");
		
		System.out.println(elem.getTextContent());
		
		StringParser parser = new StringParser(elem.getTextContent());
		StringBuilder query = new StringBuilder();
		
		while(parser.hasMoreChars()) {
			
			if(parser.indexOf('#') != -1) {
			
				query.append(parser.getNextToken('#'));
				System.out.println("::" + query);
	
				if(parser.hasMoreChars()) {
					
					parser.consume(1);
					char ch = parser.getNextChar();
					
					if(ch == '{') {
						
						String param = parser.getNextToken('}');
						System.out.println("PARAM:" + param);
						parser.consume(1);
						
						query.append(" ? ");
						
					}else {
						
						throw new ParseException("unexpected char:" + ch, parser.ptr);
					}
				}
				
			}else {
				
				query.append(parser.getRest());
			}
		}
		
		System.out.println("QUERY[" + query + "]");
	}
	
}
