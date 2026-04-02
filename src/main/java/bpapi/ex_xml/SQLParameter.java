package bpapi.ex_xml;

import java.lang.reflect.Field;
import java.text.ParseException;

public class SQLParameter {
	
	public static final String packagePath = "com.ecs.vp.ivr_vars";
	
	public static final String[] accessableClasses = { 
		"ECSData", 
		"Session",
		"GlobalVars",
		"LocalVars"
	};
	
	public String className;
	public String valueName;
	public String value;
	
	public String constant;
	
	public boolean isConstant;
	public boolean isReadyToUse;
	
	private SQLParameter(String className, String valueName) {
		
		this.className = className;
		this.valueName = valueName;
		
		isConstant = false;
		isReadyToUse = false;
	}
	
	private SQLParameter(String constant) {
		
		this.constant = constant;
		isConstant = true;
		isReadyToUse = true;
	}
	
	public boolean isConstant() {
		return isConstant;
	}
	
	public String getClassName() {
		return className;
	}
	
	public String getValueName() {
		return valueName;
	}
	
	public String getConstant() {
		return constant;
	}
	
	public boolean isReadyToUse() {
		return isReadyToUse;
	}
	
	public String getValue(boolean bool) throws IllegalArgumentException, IllegalAccessException, NoSuchFieldException, SecurityException {
		
//		if(className.contentEquals("ECSData")) {
//			
//			ECSData ecsData = ECSData.getECSData(data);
//			return getFieldValue(ecsData, valueName);
//			
//		}else if(className.contentEquals("GlobalVars")) {
//			
//			return GlobalVars.getStr(data, valueName);
//			
//		}else if(className.contentEquals("LocalVars")) {
//			
//			return LocalVars.getStr(data, valueName);
//		
//		}else if(className.contentEquals("Session")) {
//			
//			Session session = Session.getSession(data);
//			return getFieldValue(session, valueName);
//			
//		}
		
		return "";
	}
	
	private String getFieldValue(Object obj, String valueName) throws IllegalArgumentException, IllegalAccessException, NoSuchFieldException, SecurityException {
		
		Field declaredField = obj.getClass().getDeclaredField(valueName);
		Object value = declaredField.get(obj);
		
		if(value == null) return null;
		else return value.toString();
	}
	
	public String getValue() {
		
		if(isReadyToUse) {
			if(isConstant) {
				return constant;
			}else {
				return value;
			}
		}else {
			throw new IllegalStateException("value is not set yet.");
		}
	}
	
	@Override
	public String toString() {
		
		if(isConstant) {
			return constant;
		}else {
			return className + "." + valueName;
		}
	}
	
	@SuppressWarnings("unused")
	public static SQLParameter parseSQLParameter(String paramStr) throws ParseException {
		
		if(paramStr == null) throw new ParseException("paramStr is null", 0);
		
		paramStr = paramStr.trim();
		
		if(paramStr.length() == 0) {
			throw new ParseException("paramStr is empty.", 0);
		}
		
		String className = null;
		String valueName = null;
		
		boolean isConstant = false;
		
		StringParser parser = new StringParser(paramStr);
		
		int doubleQuoteCount = parser.countChar('"');
		int singleQuoteCount = parser.countChar('\'');
		int dotCount = parser.countChar('.');
		
		if(doubleQuoteCount == 0 && singleQuoteCount == 0 && dotCount == 0) {
			
			return new SQLParameter(paramStr);
			
		}else if(doubleQuoteCount == 0 && singleQuoteCount == 0) {
			
			if(parser.countChar('.') != 1) {
				throw new ParseException("cannot understand paramStr[" + paramStr + "]", 0);
			}
			
			className = parser.getNextToken('.');
			parser.consume(1);
			valueName = parser.getRest();
			
			boolean found = false;
			
			for(int i = 0; i < accessableClasses.length; i++) {
				if(accessableClasses[i].equals(className)) {
					found = true;
				}
			}
			
			if(found == false) {
				throw new ParseException("unknown className [" + paramStr + "]", 0);
			}
			
			return new SQLParameter(className, valueName);
			
		}else if(doubleQuoteCount == 2) {
			
			if(parser.startsWith('"') && parser.endsWith('"')) {
			
				parser.consume(1);
				paramStr = parser.getNextToken('"');
			
			}else {
				
				throw new ParseException("invalid format [" + paramStr + "]", 0);
			}
			
			return new SQLParameter(paramStr);
			
		}else if(singleQuoteCount == 2) {
			
			if(parser.startsWith('\'') && parser.endsWith('\'')) {
				
				parser.consume(1);
				paramStr = parser.getNextToken('\'');
			
			}else {
				
				throw new ParseException("invalid format [" + paramStr + "]", 0);
			}
			
			return new SQLParameter(paramStr);
			
		}else {
			
			throw new ParseException("cannot understand paramStr[" + paramStr + "]", 0);
		}
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || obj instanceof SQLParameter == false) {
			return false;
		}
		
		SQLParameter other = (SQLParameter)obj;
		
		if(isConstant != other.isConstant) {
			
			return false;
			
		}else if(isConstant){
			
			if(constant.contentEquals(other.constant) == false) {
				return false;
			}else {
				return true;
			}
		}
		
		if(className.contentEquals(other.className) == false) {
			return false;
		}

		if(valueName.contentEquals(other.valueName) == false) {
			return false;
		}

		return true;
	}
}
