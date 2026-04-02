package bpapi.symci;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class IVRPacket {
	
	public IVRPacketHeader header;
	
	public Map<String, Object> properties;
	
	public Map<String, Object> requestBody;
	public Map<String, Object> responseBody;
	
	public ResponseBodyType resBodyType = ResponseBodyType.singleObject;

	public IVRPacket() {
		properties = new HashMap<>();
	}
	
	public void setResponseBody(Map<String, Object> responseBody) {
		this.responseBody = responseBody;
	}
	
	public String toJson() {
		
		Gson gson = new GsonBuilder()
				.registerTypeAdapter(IVRPacket.class, new IVRPacketSerializer())
				.registerTypeAdapter(IVRPacket.class, new IVRPacketDeserializer())
				.create();
		
		return gson.toJson(this);
	}
	
	public static IVRPacket fromJson(String json) {
		
		Gson gson = new GsonBuilder()
				.registerTypeAdapter(IVRPacket.class, new IVRPacketSerializer())
				.registerTypeAdapter(IVRPacket.class, new IVRPacketDeserializer())
				.create();
		
		return gson.fromJson(json, IVRPacket.class);
	}
	
	@Override
	public String toString() {
		return toJson();
	}
	
	public static void main(String[] args) {
		
		String json = "{\r\n"
				+ "    \"header\":{\r\n"
				+ "        \"ani\":\"01075761807\",\r\n"
				+ "        \"dnis\":\"1300\",\r\n"
				+ "        \"ucid\":\"abc101010101\"\r\n"
				+ "    },\r\n"
				+ "    \"messageName\":\"obacp_opop_005r\",\r\n"
				+ "    \"ip\":\"127.0.0.1\",\r\n"
				+ "    \"port\":\"3000\",\r\n"
				+ "   \"requestBody\":{\r\n"
				+ "        \"packetID\":\"FID_SIGANWHE_SISE\", \r\n"
				+ "        \"stockCode\":[\"12121\", \"323232\", \"232323\"]\r\n"
				+ "    },\r\n"
				+ "    \"responseBody\":{\r\n"
				+ "    }\r\n"
				+ "}";

		
		IVRPacket packet = IVRPacket.fromJson(json);
		
		System.out.println(packet.header.ani);
	}
}
