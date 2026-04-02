package bpapi.symci;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SingleRowElement extends PacketElement {
	
	protected Map<String, Object> valueMap;

	public SingleRowElement(List<PacketField> fieldList) {
		super(fieldList);
	}

	public SingleRowElement(List<PacketField> bodyFields, InputStream in) throws IOException {
		super(bodyFields, in);
	}
	
	public void setValues(Map<String, Object> values) {
		this.valueMap = values;
	}

	@Override
	protected void putValue(String key, String value) {
		if(valueMap == null) {
			valueMap = new HashMap<>();
		}
		valueMap.put(key, value);
	}
	
	public Map<String, Object> getValues(){
		return (valueMap == null ? new HashMap<>() : valueMap);
	}
	
	public Object getValue(String key) {
		return valueMap.get(key);
	}

	@Override
	public boolean hasEmptyValues() {
		return (valueMap == null || valueMap.size() == 0);
	}
	
	public byte[] getBytes() throws IOException {
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
		
			for(int i = 0; i < fieldList.size(); i++) {
				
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
			
			return out.toByteArray();
		}
	}
}
