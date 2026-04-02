package bpapi.symci;

import java.lang.reflect.Type;
import java.util.ArrayList;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class PacketHeaderLayoutDeserializer implements JsonDeserializer<PacketHeaderLayout> {

	@Override
	public PacketHeaderLayout deserialize(JsonElement root, Type type, JsonDeserializationContext context) throws JsonParseException {

		PacketHeaderLayout layout = new PacketHeaderLayout();
		
		layout.layout = new ArrayList<>();
		JsonArray arr = root.getAsJsonArray();

		for(int i = 0; i < arr.size(); i++) {
			JsonObject aobj = arr.get(i).getAsJsonObject();
			layout.layout.add(readPacketField(aobj));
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

		return field;
	}
}
