package bpapi.ex_xml;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

public class SQLQuery {

	private String queryStr;
	private List<SQLParameter> parameters = new ArrayList<>();
	
	private SQLQuery() {};
	
	private SQLQuery(String queryStr) {
		this.queryStr = queryStr;
	}
	
	private SQLQuery(String queryStr, List<SQLParameter> parameters) {
		this.queryStr = queryStr;
		this.parameters = parameters;
	}
	
	private void setQueryStr(String queryStr) {
		this.queryStr = queryStr;
	}
	
	private void addParameter(SQLParameter parameter) {
		parameters.add(parameter);
	}
	
	public int getParameterCount() {
		return parameters.size();
	}
	
	public SQLParameter getParameter(int index) {
		return parameters.get(index);
	}
	
	public String getQueryStr() {
		return queryStr;
	}
	
	@Override
	public String toString() {
		return "QUERY[" + queryStr + "] PARAMS" + parameters;
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || (obj instanceof SQLQuery) == false) {
			return false;
		}
		
		SQLQuery other = (SQLQuery)obj;
		
		if(queryStr.contentEquals(other.queryStr) == false) {
			return false;
		}
		
		if(parameters.size() != other.parameters.size()) {
			return false;
		}
		
		for(int i = 0; i < parameters.size(); i++) {
			if(parameters.get(i).equals(other.parameters.get(i)) == false) {
				return false;
			}
		}
		
		return true;
	}
	
	public static SQLQuery parseSQLQueryStr(String queryStr) throws ParseException {
		
		SQLQuery query = new SQLQuery();
		
		StringParser parser = new StringParser(queryStr);
		StringBuilder builder = new StringBuilder();
		
		while(parser.hasMoreChars()) {
			
			if(parser.indexOf('#') != -1) {
			
				builder.append(parser.getNextToken('#'));
	
				if(parser.hasMoreChars()) {
					
					parser.consume(1);
					char ch = parser.getNextChar();
					
					if(ch == '{') {
						
						String param = parser.getNextToken('}');
						
						SQLParameter parameter = SQLParameter.parseSQLParameter(param);
						query.addParameter(parameter);
						
						parser.consume(1);
						
						builder.append(" ? ");
						
					}else {
						
						throw new ParseException("unexpected char:" + ch, parser.ptr);
					}
				}
				
			}else {
				
				builder.append(parser.getRest());
			}
		}
		
		query.setQueryStr(builder.toString());
		
		return query;
	}
}
