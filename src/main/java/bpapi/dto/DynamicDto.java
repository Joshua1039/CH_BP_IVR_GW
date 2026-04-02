package bpapi.dto;

import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public class DynamicDto extends IVRRequestDto {
	
	private String className;
	private String methodName;
	private Map<String, Object> inputData;
	private String outputData;
	
	
	public HeaderDto getHeader() {
		return header;
	}
	public void setHeader(HeaderDto header) {
		this.header = header;
	}
	public String getClassName() {
		return className;
	}
	public void setClassName(String className) {
		this.className = className;
	}
	public String getMethodName() {
		return methodName;
	}
	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}
	public Map<String, Object> getInputData() {
		return inputData;
	}
	public void setInputData(Map<String, Object> inputData) {
		this.inputData = inputData;
	}
	public String getOutputData() {
		return outputData;
	}
	public void setOutputData(String outputData) {
		this.outputData = outputData;
	}
	
    @Override
    public String toJson() {
    	
    	Gson gson = new GsonBuilder().create();
    	
    	JsonObject obj = new JsonObject();
    	obj.add("header", gson.toJsonTree(header));
    	obj.addProperty("className", className);
    	obj.addProperty("methodName", methodName);
    	obj.add("inputData", gson.toJsonTree(inputData));
    	
    	return gson.toJson(obj);
    }
}
