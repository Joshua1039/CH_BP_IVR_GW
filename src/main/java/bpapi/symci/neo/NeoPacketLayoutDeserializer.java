package bpapi.symci.neo;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.Map.Entry;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class NeoPacketLayoutDeserializer implements JsonDeserializer<NeoPacketLayout> {

	@Override
	public NeoPacketLayout deserialize(JsonElement rootElem, Type type, JsonDeserializationContext context) throws JsonParseException {
		
		NeoPacketLayout layout = new NeoPacketLayout();
		JsonObject root = rootElem.getAsJsonObject();
		
		layout.meta = root.get("meta").getAsString();
		layout.name = root.get("name").getAsString();
		layout.queryType = root.get("querytype").getAsString();
		
		JsonObject blocks = root.get("blocks").getAsJsonObject();
		
		Set<Entry<String, JsonElement>> entrySet = blocks.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {
			
//			System.out.println(entry.getKey());
			
			Block block = readBlock(entry.getKey(), entry.getValue());
			
			if(block.name.startsWith("InBlock")) {
				layout.inBlocks.add(block);
			}else if(block.name.startsWith("OutBlock")) {
				layout.outBlocks.add(block);
			}else {
				layout.nextBlocks.add(block);
			}
		}

		return layout;
	}
	
	public Block readBlock(String name, JsonElement blockElem) {
		
		Block block = new Block(name);
		
		JsonObject blockObj = blockElem.getAsJsonObject();
		block.type = Block.Type.valueOf(blockObj.get("type").getAsString());
		
		JsonArray format = blockObj.get("format").getAsJsonArray();
		
		for(int i = 0; i < format.size(); i++) {
			
			String strFormat = format.get(i).getAsString();
			String[] splits = strFormat.split("\\,");
			
			NeoPacketField field = new NeoPacketField();
			field.desc = splits[0];
			field.name = splits[1];
			field.type = FieldDataType.valueOf(splits[2]);
			field.length = Integer.parseInt(splits[3]);
			field.orgData = splits;
			
			block.format.add(field);
		}
		
		if(blockObj.get("occurs") != null) {
			block.occurs = Integer.parseInt(blockObj.get("occurs").getAsString());
		}
		
		return block;
	}
	
}
