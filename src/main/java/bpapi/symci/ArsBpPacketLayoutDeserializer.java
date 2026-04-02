package bpapi.symci;

import java.lang.reflect.Type;
import java.util.Set;
import java.util.ArrayList;
import java.util.Map.Entry;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class ArsBpPacketLayoutDeserializer implements JsonDeserializer<ArsBpPacketLayout> {

	@Override
	public ArsBpPacketLayout deserialize(JsonElement root, Type type, JsonDeserializationContext context) throws JsonParseException {
		
		ArsBpPacketLayout layout = new ArsBpPacketLayout();
		
		JsonObject jobj = root.getAsJsonObject();
		
		Set<Entry<String, JsonElement>> entrySet = jobj.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {

			String name = entry.getKey();
			JsonElement elem = entry.getValue();
			
			if(name.equals("header")) {

				layout.header = new ArrayList<>();
				JsonArray arr = elem.getAsJsonArray();

				for(int i = 0; i < arr.size(); i++) {
					JsonObject aobj = arr.get(i).getAsJsonObject();
					layout.header.add(readPacketField(aobj));
				}
				
			}else if(name.equals("request")) {
				
				layout.request = new ArrayList<>();
				JsonArray arr = elem.getAsJsonArray();

				for(int i = 0; i < arr.size(); i++) {
					JsonObject aobj = arr.get(i).getAsJsonObject();
					layout.request.add(readPacketField(aobj));
				}
				
			}else if(name.equals("loopRequest")) {
				
				layout.loopRequest = new ArrayList<>();
				JsonArray arr = elem.getAsJsonArray();
				
				for(int i = 0; i < arr.size(); i++) {
					JsonObject aobj = arr.get(i).getAsJsonObject();
					layout.loopRequest.add(readPacketField(aobj));
				}
				
			}else if(name.equals("response")) {
				
				layout.response = new ArrayList<>();
				JsonArray arr = elem.getAsJsonArray();

				for(int i = 0; i < arr.size(); i++) {
					JsonObject aobj = arr.get(i).getAsJsonObject();
					layout.response.add(readPacketField(aobj));
				}
			}else if(name.equals("loopResponse")) {
				
				layout.loopResponse = new ArrayList<>();
				JsonArray arr = elem.getAsJsonArray();

				for(int i = 0; i < arr.size(); i++) {
					JsonObject aobj = arr.get(i).getAsJsonObject();
					layout.loopResponse.add(readPacketField(aobj));
				}
			}
		}
		
		return layout;
	}
	
	private PacketField readPacketField(JsonObject jobj) {
		
		PacketField field = new PacketField();
		
		field.name = jobj.get("name").getAsString();
		field.seq = jobj.get("seq").getAsInt();
		field.startPos = jobj.get("startPos").getAsInt();
		field.length = jobj.get("length").getAsInt();
		field.dataType = DataType.valueOf(jobj.get("dataType").getAsString());
		field.fieldType = FieldType.valueOf(jobj.get("fieldType").getAsString());
		field.Rfield = jobj.get("R_field") == null || Boolean.parseBoolean(jobj.get("R_field").toString()) == false ? false : true;

		return field;
	}
}
