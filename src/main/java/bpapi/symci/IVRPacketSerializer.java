package bpapi.symci;

import java.lang.reflect.Type;
import java.util.Map.Entry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

public class IVRPacketSerializer implements JsonSerializer<IVRPacket> {

	@Override
	public JsonElement serialize(IVRPacket packet, Type type, JsonSerializationContext context) {

		JsonObject packetObj = new JsonObject();
		
		JsonObject header = new JsonObject();
		header.addProperty("ani", packet.header.ani);
		header.addProperty("dnis", packet.header.dnis);
		header.addProperty("ucid", packet.header.ucid);
		
		packetObj.add("header", header);

		for(Entry<String, Object> entry : packet.properties.entrySet()) {
			packetObj.add(entry.getKey(), context.serialize(entry.getValue()));
		}
		
		packetObj.add("requestBody", context.serialize(packet.requestBody));
		
		if(packet.responseBody != null) {
			packetObj.add("responseBody", context.serialize(packet.responseBody));
		}
		
		return packetObj;
	}
}
