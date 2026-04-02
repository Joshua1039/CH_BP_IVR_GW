package bpapi.symci.neo;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import bpapi.defaultset.IVRDefault;
import bpapi.dto.HeaderDto;
import bpapi.log.IVRLog;
import bpapi.session.IVRSession;
import bpapi.session.IVRSessionManager;
import bpapi.symci.MCIServerInfo;
import bpapi.symci.NODEJSServerInfo;
import bpapi.util.HttpRequestSender;
import bpapi.util.HttpResult;
import bpapi.util.XMLHandler;

public class NeoPacketRequest {

	public String packetID;
	public NeoPacketLayout layout;
	public boolean nextBlock;
	
	public Map<String, Object> inValues = new HashMap<>();
	
	protected NeoPacketRequest() {}
	
	public NeoPacketRequest(String packetID, NeoPacketLayout layout) {
		this.packetID = packetID;
		this.layout = layout;
	}
	
	public NeoPacketRequest(String packetID, NeoPacketLayout layout, boolean nextBlock) {
		this.packetID = packetID;
		this.layout = layout;
		this.nextBlock = nextBlock;
	}
	
	public NeoPacketRequest(JsonObject packet) {
		
		
	}
	
	public void setValues(Map<String, Object> inBlockValues) {
		this.inValues = inBlockValues;
	}
	
	public String toJson() {
		
		Gson gson = new GsonBuilder().create();
		
		JsonObject root = new JsonObject();
		
		JsonObject header = new JsonObject();
		header.addProperty("queryName", packetID);
		root.add("header", header);

		JsonObject queryDataHeader = new JsonObject();
		queryDataHeader.addProperty("FRQRP_CHANNEL_MEDIA_TYPE", "030");
		root.add("queryDataHeader", queryDataHeader);
		
		JsonObject body = new JsonObject();
		root.add("body", body);
		
		int seqNo = 0;
		
		IVRLog.log(getClass(), "INVALUES:" + inValues);
		
		if(nextBlock == true) {
			
			for(int i = 0; i < layout.nextBlocks.size(); i++) {
				
				Block block = layout.nextBlocks.get(i);
				JsonArray blockArr = new JsonArray();
				body.add(block.name, blockArr);
				
				JsonObject valueObj = new JsonObject();
				
				for(int z = 0; z < block.format.size(); z++) {
					
					String name = block.format.get(z).name;
					Object value = inValues.get(String.valueOf(seqNo++));
					
					if(value == null) {
						valueObj.addProperty(name, "");
					}else {
						valueObj.addProperty(name, value.toString());
					}
				}
				
				blockArr.add(valueObj);
			}
		}
		
		for(int i = 0; i < layout.inBlocks.size(); i++) {
			
			Block block = layout.inBlocks.get(i);
			
			JsonArray blockArr = new JsonArray();
			body.add(block.name, blockArr);
			
			JsonObject valueObj = new JsonObject();
			
			for(int z = 0; z < block.format.size(); z++) {
				
				String name = block.format.get(z).name;
				Object value = inValues.get(String.valueOf(seqNo++));
				
				if(value == null) {
					valueObj.addProperty(name, "");
				}else {
					valueObj.addProperty(name, value.toString());
				}
			}
			
			blockArr.add(valueObj);
		}
		
		return gson.toJson(root);
	}
	
	public static NeoPacketResponse sendPacket(HeaderDto header, NODEJSServerInfo info, NeoPacketRequest request, NeoPacketLayout layout, int connTimeout, int readTimeout) throws Exception {
		
		IVRSession session = IVRSessionManager.getSession(header);
		
		String json = request.toJson();
		
		URI uri = new URI(info.scheme + info.ip + ":" + info.port + info.path);
		
		HttpPost post = new HttpPost(uri);
		post.addHeader("Content-Type", "application/json");
		post.setEntity(new StringEntity(json, "utf-8"));

		IVRLog.log(session, NeoPacketRequest.class, "[" + uri +  "] SEND:" + json);
				
		HttpResult result = HttpRequestSender.sendHttpRequest(
					post, 
					"utf-8", 
					connTimeout, 
					readTimeout);

		IVRLog.log(session, NeoPacketRequest.class, "RECV:" + result.body);
		
		Gson gson = new GsonBuilder().registerTypeAdapter(NeoPacketResponse.class, new NeoPacketResponseDeserializer()).create();
		
		return gson.fromJson(result.body, NeoPacketResponse.class);
	}
	
	public static void main(String args[]) {
		
		Gson gson = new GsonBuilder().create();
		String json = "{\"name\":[]}";
		
		JsonObject root = gson.fromJson(json, JsonElement.class).getAsJsonObject();
		Set<Entry<String, JsonElement>> entrySet = root.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {
			
			if(entry.getKey().startsWith("name")) {

				System.out.println((entry.getValue() == null) + " " + entry.getValue().isJsonArray()); 
				
				
				JsonArray arr = entry.getValue().getAsJsonArray();
				
				System.out.println(arr.size());
			}
		}
	}
}
