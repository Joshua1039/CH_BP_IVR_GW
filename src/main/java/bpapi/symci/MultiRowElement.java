package bpapi.symci;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import bpapi.log.IVRLog;

public class MultiRowElement extends PacketElement {
	
	protected Map<String, String> singleValues = new HashMap<>();
	protected List<Map<String, String>> valueList = new ArrayList<>();
	
	public MultiRowElement(List<PacketField> fieldList) {
		super(fieldList);
	}
	
	public MultiRowElement(List<PacketField> fieldList, PacketHeader header, InputStream in) throws IOException {
		
		super(fieldList);
		
		int loopCount = 0;
		int startIndex = -1;
		int endIndex = -1;
		
		if(header.getValue("10").equals("0000") == false) {
		
			try(ByteArrayOutputStream out = new ByteArrayOutputStream();){
			
				out.write(readBytes(in, header.getBodyLength()));

				String nextKey = (String) header.getValue("10");
				
				while(nextKey.equals("9999") == false) {
					
					int nextSize = Integer.parseInt(new String(readBytes(in, 8)));
					readBytes(in, 52);
					nextKey = new String(readBytes(in, 4));
					readBytes(in, 100);
					byte[] bytes = readBytes(in, nextSize - 156);
					out.write(bytes);
				}
				
				IVRLog.log(getClass(), "MULTI ROW RAW DATA:" + out.toString(ENCODING));
				
				ByteArrayInputStream bin = new ByteArrayInputStream(out.toByteArray());
				
				for(int i = 0; i < fieldList.size(); i++) {
					
					PacketField field = fieldList.get(i);
					
					switch(field.fieldType) {
					case C: // just data
						try {
							singleValues.put(String.valueOf(i), readField(bin, field));
							break;
						}catch(Exception e) {
							throw new IllegalArgumentException(field.toString() + " ERROR:" + e.toString(), e);
						}
						
					case N: // LOOP COUNT
						try {
							String value = new String(readBytes(bin, field.length));
							loopCount = Integer.parseInt(value);
							singleValues.put(String.valueOf(i), value);
							break;
						}catch(Exception e) {
							throw new IllegalArgumentException(field.toString() + " ERROR:" + e.toString(), e);
						}
						
					case S:
						startIndex = i;
						break;
						
					case L:
						break;
						
					case E:
						
						try {
							endIndex = i;
							
							for(int x = 0; x < loopCount; x++) {
							
								Map<String, String> currValueMap = new HashMap<>();					
								
								for(int z = startIndex; z <= endIndex; z++) {
	
									field = fieldList.get(z);
									currValueMap.put(String.valueOf(z), readField(bin, field));
								}
								
								valueList.add(currValueMap);
							}
							break;
						}catch(Exception e) {
							throw new IllegalArgumentException(field.toString() + " ERROR:" + e.toString(), e);
						}
					default:
						
						throw new IllegalArgumentException("unknown fieldType[" + field.fieldType + "]");
					}
				}
			}

		}else {
		
			for(int i = 0; i < fieldList.size(); i++) {
				
				PacketField field = fieldList.get(i);
				
				switch(field.fieldType) {
				case C: // just data
					singleValues.put(String.valueOf(i), readField(in, field));
					break;
					
				case N: // LOOP COUNT
					String value = new String(readBytes(in, field.length));
					loopCount = Integer.parseInt(value);
					singleValues.put(String.valueOf(i), value);
					break;
					
				case S:
					startIndex = i;
					break;
					
				case L:
					break;
					
				case E:
					endIndex = i;
					
					for(int x = 0; x < loopCount; x++) {
					
						Map<String, String> currValueMap = new HashMap<>();					
						
						for(int z = startIndex; z <= endIndex; z++) {
	
							field = fieldList.get(z);
							currValueMap.put(String.valueOf(z), readField(in, field));
						}
						
						valueList.add(currValueMap);
					}
					break;
					
				default:
					
					throw new RuntimeException("unknown fieldType[" + field.fieldType + "]");
				}
			}
		}
	}
	
	@Override
	public boolean hasEmptyValues() {
		return (valueList == null || valueList.size() == 0) && singleValues.size() == 0;
	}
	
	public Map<String, Object> getValues(){
		
		Map<String, Object> result = new HashMap<>();
		
		Set<Entry<String, String>> entrySet = singleValues.entrySet();
		for(Entry<String, String> entry : entrySet) {
			result.put(entry.getKey(), entry.getValue());
		}
		
		result.put("count", valueList.size());
		result.put("array", valueList);
		
		return result;
	}

	@Override
	public void putValue(String key, String value) {
		throw new RuntimeException("use putValue(int index, String key, String value) method.");
	}
	
	protected void addValues(Map<String, String> valueMap) {
		valueList.add(valueMap);
	}
	
	public String getValue(int index, String key) {
		return valueList.get(index).get(key);
	}
	
	@Override
	public byte[] getBytes() throws IOException {
		
		IVRLog.log(getClass(), "SINGLE VALUES:" + singleValues);
		IVRLog.log(getClass(), "MULTI VALUES: " + valueList);
		
		int loopStartIndex = -1;
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
			
			for(int i = 0; i < fieldList.size(); i++) {
				
				PacketField field = fieldList.get(i);
				
				if(field.fieldType != FieldType.S) {
				
					String value = (String) singleValues.get(String.valueOf(i));

					switch(field.dataType) {
					
					case I: // NUMBER
						out.write(getPaddedBytes(value, field.length, '0', PaddingType.PREFIX));
						break;
						
					case C:
					default:
						out.write(getPaddedBytes(value, field.length, ' ', PaddingType.SUFFIX));
						break;
					}
				}else {
					
					loopStartIndex = i;
					break;
				}
			}
			
			for(int z = 0; z < valueList.size(); z++) {
				
				Map<String, String> valueMap = valueList.get(z);
				
				for(int i = loopStartIndex; i < fieldList.size(); i++) {
					
					PacketField field = fieldList.get(i);
					
					String value = (String) valueMap.get(String.valueOf(i));
					
					switch(field.dataType) {
					
					case I: // NUMBER
						out.write(getPaddedBytes(value, field.length, '0', PaddingType.PREFIX));
						break;
						
					case C:
					default:
						out.write(getPaddedBytes(value, field.length, ' ', PaddingType.SUFFIX));
						break;
					}
				}
			}
			
			return out.toByteArray();
		}
	}

	public void setValues(Map<String, Object> values) {
		
		Map<String, String> row = null;
		
		for(int i = 0; i < fieldList.size(); i++) {
			
			PacketField field = fieldList.get(i);
			
			if(field.fieldType == FieldType.N) {
				
				singleValues.put(String.valueOf(i), (String)values.get(String.valueOf(i)));
				
			}else if(field.fieldType == FieldType.S) {
				
				if(row != null) {
					valueList.add(row);
				}else {
					row = new HashMap<>();
					row.put(String.valueOf(i), (String)values.get(String.valueOf(i)));
				}
				
			}else if(field.fieldType == FieldType.L) {
				
				if(row != null) {
					row.put(String.valueOf(i), (String)values.get(String.valueOf(i)));
				}else {
					throw new IllegalArgumentException("FieldType L cannot exist without S");
				}
			}else if(field.fieldType == FieldType.E) {
				
				if(row != null) {
					row.put(String.valueOf(i), (String)values.get(String.valueOf(i)));
					valueList.add(row);
					row = null;
				}else {
					throw new IllegalArgumentException("FieldType E cannot exist without S");
				}
			}
		}
	}
	
	public static void main(String args[]) {
		System.out.println((int)'');
		System.out.println((int)'');
		System.out.println((int)'');
		
		String json = "{"
				+ "\"0\":\"value\""
				+ "}";
		
		Gson gson = new GsonBuilder().create();
		
		System.out.println(gson.fromJson(json, Map.class));
		
	}
}
