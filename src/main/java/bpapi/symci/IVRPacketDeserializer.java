package bpapi.symci;

import java.lang.reflect.Type;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;

public class IVRPacketDeserializer implements JsonDeserializer<IVRPacket> {

	@Override
	public IVRPacket deserialize(JsonElement root, Type type, JsonDeserializationContext context) throws JsonParseException {

		IVRPacket packet = new IVRPacket();
		
		JsonObject jobj = root.getAsJsonObject();
		
		Set<Entry<String, JsonElement>> entrySet = jobj.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {

			String name = entry.getKey();
			JsonElement elem = entry.getValue();
			
			if(elem.isJsonPrimitive()) {
				
				JsonPrimitive prime = elem.getAsJsonPrimitive();
				packet.properties.put(name, prime.getAsString());
				
			}else if(elem.isJsonObject()) {
				
				if(name.equalsIgnoreCase("header")) {
					packet.header = context.deserialize(elem, IVRPacketHeader.class);
				}else if(name.equalsIgnoreCase("requestBody")) {
					packet.requestBody = context.deserialize(elem, Map.class);
				}else if(name.equalsIgnoreCase("responseBody")){
					packet.responseBody = context.deserialize(elem, Map.class);
				}else {
					throw new JsonParseException("unknown property:" + name + ":" + elem.getAsString());
				}
				
			}else {
				throw new JsonParseException("unknown property:" + name + ":" + elem.getAsString());
			}
		}
		
		return packet;
	}

}
