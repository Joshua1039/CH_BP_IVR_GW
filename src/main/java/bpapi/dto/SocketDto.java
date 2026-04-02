package bpapi.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import bpapi.mapper.SocketDtoDeserializer;
import bpapi.mapper.SocketDtoSerializer;
import bpapi.symci.neo.BlockValue;
import bpapi.symci.neo.NeoPacketResponse;

public class SocketDto extends IVRRequestDto {
	
	private Map<String, Object>  requestHeader;
    private Map<String, Object>  requestBody;
	
    private int ret = 0;
    
	private Map<String, Object> responseHeader;
	private Map<String, Object> responseBody;
	
	private NeoPacketResponse neoResponse;

	private boolean neoResponseType;	
	
	public Map<String, Object> getRequestHeader() {
		return requestHeader;
	}

	public void setRequestHeader(Map<String, Object> requestheader) {
		this.requestHeader = requestheader;
	}

	public Map<String, Object> getRequestBody() {
		return requestBody;
	}

	public void setRequestBody(Map<String, Object> requestBody) {
		this.requestBody = requestBody;
	}

	public Map<String, Object> getResponseHeader() {
		return responseHeader;
	}

	public void setResponseHeader(Map<String, Object> responseHeader) {
		this.responseHeader = responseHeader;
	}
	
	public void setRet(int ret) {
		this.ret = ret;
	}
	
	public int getRet() {
		return ret;
	}
	
	public static Map<String, Object> normalizeMap(Map<String, Object> map) {
		
		Set<String> keySet = map.keySet();
		
		for(String key : keySet) {
			
			Object value = map.get(key);
			
			if(value == null) {
				
				continue;
				
			}else if(value instanceof String) {
				
				continue;
				
			}else if(value instanceof Integer) {
				
				BigDecimal bd = BigDecimal.valueOf((int)value);
				map.put(key, bd.toPlainString());
				
			}else if(value instanceof Float) {
				
				BigDecimal bd = BigDecimal.valueOf((float)value);
				map.put(key, bd.toPlainString());
				
			}else if(value instanceof Long) {
				
				BigDecimal bd = BigDecimal.valueOf((long)value);
				map.put(key, bd.toPlainString());
				
			}else if(value instanceof Double) {
				
				BigDecimal bd = BigDecimal.valueOf((double)value);
				map.put(key, bd.toPlainString());
				
			}else {
				
				map.put(key, value);
			}
		}
		return map;
	}
	
	@Override
	public String toJson() {
		
		Gson gson = new GsonBuilder().create();
		
		JsonObject obj = new JsonObject();
		obj.add("header", gson.toJsonTree(header));
		
		if(requestHeader != null) {
			obj.add("requestHeader", gson.toJsonTree(requestHeader));
		}else {
			obj.add("requestHeader", new JsonObject());
		}
		
		if(requestBody != null) {
			obj.add("requestBody", gson.toJsonTree(requestBody));
		}else {
			obj.add("requestBody", new JsonObject());
		}
	
		if(neoResponseType == false) {
			
			if(responseHeader != null) {
				obj.add("responseHeader", gson.toJsonTree(responseHeader));
				obj.addProperty("ret", ret);
			}else {
				obj.add("responseHeader", new JsonObject());
			}
			
			if(responseBody != null) {
				
				Set<Entry<String, Object>> entrySet = responseBody.entrySet();
				
				for(Entry<String, Object> entry : entrySet) {
					obj.add(entry.getKey(), gson.toJsonTree(entry.getValue()));
				}
			}
			
		}else {
			
			obj.addProperty("ret", neoResponse.errorData.errFlag);
			obj.add("errorData", gson.toJsonTree(neoResponse.errorData));

			JsonObject body = new JsonObject();
			obj.add("body", body);
			
			for(int i = 0; i < neoResponse.outValues.size(); i++) {
				
				BlockValue bv = neoResponse.outValues.get(i);
				
				JsonArray block = new JsonArray();
				body.add(bv.name, block);
				
				// countX setting
				String number = bv.name.substring("OutBlock".length());
				obj.addProperty("count" + number, String.valueOf(bv.values.size()));

				for(int z = 0; z < bv.values.size(); z++) {
					
					Map<String, Object> valueMap = normalizeMap(bv.values.get(z));
					block.add(gson.toJsonTree(valueMap));
				}
			}
		}
		
		return gson.toJson(obj);
	}
	
	public void setResponseBody(Map<String, Object> body) {
		responseBody = body;
	}
	
	public void setNeoResponseBody(NeoPacketResponse response) {
		
		neoResponseType = true;
		neoResponse = response;
//		
//		List<Map<String, Object>> array = null;
//		
//		int seqNo = 0;
//		
//		for(int i = 0; i < response.outValues.size(); i++) {
//			
//			BlockValue bv = response.outValues.get(i);
//			
//			// single values.....
//			if(bv.values.size() == 1) {
//				
//				Map<String, Object> value = bv.values.get(0);
//				Set<Entry<String, Object>> entrySet = value.entrySet();
//
//				responseBody = new HashMap<>();
//				
//				for(Entry<String, Object> entry : entrySet) {
//					responseBody.put(String.valueOf(seqNo++), entry.getValue());				
//				}
//				
//			}else {
//				
//				if(array == null) {
//					array = new ArrayList<>();
//				}
//
//				for(int z = 0; z < bv.values.size(); z++) {
//					
//					Set<Entry<String, Object>> entrySet = bv.values.get(i).entrySet();
//					Map<String, Object> valueMap = new HashMap<>();
//			
//					int mapSeq = 0;
//					
//					for(Entry<String, Object> entry : entrySet) {
//						valueMap.put(String.valueOf(mapSeq), entry.getValue());
//					}
//					
//					array.add(valueMap);
//				}
//			}
//		}
//		
//		if(array != null) {
//			responseBody.put("count", array.size());
//			responseBody.put("array", array);
//		}
	}
	
	public Map<String, Object> getResponseBody(){
		return responseBody;
	}
	
	@Override
	public String toString(){
		return header + " " + requestHeader + " " + requestBody;
	}

	public void putResponseBodyValue(String key, Object obj) {

		if(responseBody == null) {
			responseBody = new HashMap<>();
		}
		
		responseBody.put(key, obj);
	}
	
	public static void main(String[] args) {
		
		String jsonReq = "{\r\n"
				+ "    \"header\": {\r\n"
				+ "        \"ani\": \"01068221153\",\r\n"
				+ "        \"dnis\": \"1300\",\r\n"
				+ "        \"ucid\": \"abc101010101\"\r\n"
				+ "    },\r\n"
				+ "    \"requestHeader\": {},\r\n"
				+ "    \"requestBody\": {\r\n"
				+ "        \"0\": \"800104780\",\r\n"
				+ "        \"packetID\": \"obrtp_tran_017r\",\r\n"
				+ "        \"1\": \"001\",\r\n"
				+ "        \"2\": \"20130527\",\r\n"
				+ "        \"3\": \"5\"\r\n"
				+ "    }\r\n"
				+ "}";
		
		@SuppressWarnings("unused")
		String jsonRes = "{\r\n"
				+ "    \"header\": {\r\n"
				+ "        \"ani\": \"01068221153\",\r\n"
				+ "        \"dnis\": \"1300\",\r\n"
				+ "        \"ucid\": \"abc101010101\"\r\n"
				+ "    },\r\n"
				+ "    \"requestHeader\": {},\r\n"
				+ "    \"requestBody\": {\r\n"
				+ "        \"0\": \"800104780\",\r\n"
				+ "        \"packetID\": \"obrtp_tran_017r\",\r\n"
				+ "        \"1\": \"001\",\r\n"
				+ "        \"2\": \"20130527\",\r\n"
				+ "        \"3\": \"5\"\r\n"
				+ "    },\r\n"
				+ "	\"0\": \"00000026\",\r\n"
				+ "	\"1\": \"0026\",\r\n"
				+ "	\"array\": [\r\n"
				+ "		{\r\n"
				+ "			\"11\": \"0000000000000.000000\",\r\n"
				+ "			\"12\": \"0000000000000000000\",\r\n"
				+ "			\"13\": \"0000000000000000000\",\r\n"
				+ "			\"14\": \"0000000000000300000\",\r\n"
				+ "			\"15\": \"                    \",\r\n"
				+ "			\"16\": \"0000000000000000.000\",\r\n"
				+ "			\"2\": \"20230705\",\r\n"
				+ "			\"3\": \"신영이체입금                            \",\r\n"
				+ "			\"4\": \"고객280202                              \",\r\n"
				+ "			\"5\": \"                                        \",\r\n"
				+ "			\"6\": \"                                        \",\r\n"
				+ "			\"7\": \"0000000000000300000\",\r\n"
				+ "			\"8\": \"입금                                    \",\r\n"
				+ "			\"9\": \"지정이체(신영)                          \",\r\n"
				+ "			\"10\": \"0000000000000\"\r\n"
				+ "		},\r\n"
				+ "		{\r\n"
				+ "			\"11\": \"0000000000000.000000\",\r\n"
				+ "			\"12\": \"0000000000000000000\",\r\n"
				+ "			\"13\": \"0000000000000000000\",\r\n"
				+ "			\"14\": \"0000000000000300000\",\r\n"
				+ "			\"15\": \"                    \",\r\n"
				+ "			\"16\": \"0000000000000000.000\",\r\n"
				+ "			\"2\": \"20230705\",\r\n"
				+ "			\"3\": \"RP매수                                  \",\r\n"
				+ "			\"4\": \"                                        \",\r\n"
				+ "			\"5\": \"원화RP                                  \",\r\n"
				+ "			\"6\": \"CMA 입출식 RP                           \",\r\n"
				+ "			\"7\": \"0000000000000300000\",\r\n"
				+ "			\"8\": \"매수                                    \",\r\n"
				+ "			\"9\": \"                                        \",\r\n"
				+ "			\"10\": \"0000000000000\"\r\n"
				+ "		}\r\n"
				+ "	],\r\n"
				+ "	\"count\": 26\r\n"
				+ "}";
		
		Gson gson = new GsonBuilder()
		.registerTypeAdapter(SocketDto.class, new SocketDtoSerializer())
		.registerTypeAdapter(SocketDto.class, new SocketDtoDeserializer())
		.setPrettyPrinting()
		.create();
		
	//	System.out.println(gson.toJson(gson.fromJson(jsonReq, SocketDto.class)));
	}
}
