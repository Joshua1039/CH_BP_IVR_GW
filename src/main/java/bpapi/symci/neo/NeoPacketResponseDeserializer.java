package bpapi.symci.neo;

import java.lang.reflect.Type;
import java.util.Map;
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

public class NeoPacketResponseDeserializer implements JsonDeserializer<NeoPacketResponse>{

	@Override
	public NeoPacketResponse deserialize(JsonElement rootElem, Type type, JsonDeserializationContext context) throws JsonParseException {

		NeoPacketResponse packet = new NeoPacketResponse();
		
		JsonObject root = rootElem.getAsJsonObject();
		
		Set<Entry<String, JsonElement>> entrySet = root.entrySet();
		
		for(Entry<String, JsonElement> entry : entrySet) {
			
			if(entry.getKey().equals("header")) {
				
				JsonObject header = entry.getValue().getAsJsonObject();
				packet.packetCode = header.get("queryName").getAsString();

			}else if(entry.getKey().equals("body")) {
				
				if(entry.getValue().isJsonObject() == false) {
					
					continue;
				}
				
				JsonObject body = entry.getValue().getAsJsonObject();
				
				Set<Entry<String, JsonElement>> bodyEntrySet = body.entrySet();
				
				for(Entry<String, JsonElement> bodyEntry : bodyEntrySet) {
					
					BlockValue value = new BlockValue(bodyEntry.getKey());
	
					JsonArray valueArr = bodyEntry.getValue().getAsJsonArray();
		
					for(int i = 0; i < valueArr.size(); i++) {
						value.addValue(context.deserialize(valueArr.get(i).getAsJsonObject(), Map.class));
					}
					
					packet.outValues.add(value);
				}
				
			}else if(entry.getKey().equals("errorData")) {
				
				packet.errorData = new ErrorData();
				
				JsonObject errData = entry.getValue().getAsJsonObject();
				packet.errorData.trName = errData.get("trName").getAsString();
				packet.errorData.errFlag = errData.get("errFlag").getAsString();
				packet.errorData.errMsgCode = errData.get("errMsgCode").getAsString();
				packet.errorData.errMainMsg = errData.get("errMainMsg").getAsString();
				packet.errorData.errSubMsg = errData.get("errSubMsg").getAsString();
				
			}
		}
		
		return packet;
	}
	
	public static void main(String[] args) {
		
		String json = "{\r\n"
				+ "	\"header\":\r\n"
				+ "	{\r\n"
				+ "		\"queryName\":\"obacp_opop_005r\"\r\n"
				+ "	},\r\n"
				+ "	\"errorData\":{\r\n"
				+ "		\"trName\":\"obacp_opop_005r\",\r\n"
				+ "		\"errFlag\":\"0\",\r\n"
				+ "		\"errMsgCode\":\"5766\",\r\n"
				+ "		\"errMainMsg\":\"조회가 완료되었습니다.\",\r\n"
				+ "		\"errSubMsg\":\"\"\r\n"
				+ "	},\r\n"
				+ "	\"body\":{\r\n"
				+ "		\"OutBlock1\":[\r\n"
				+ "			{\r\n"
				+ "				\"UI_ATHN_CNFR_CLS_CODE\":\"1\",\r\n"
				+ "				\"CUST_ABWR_NAME\":\"테스스\",\r\n"
				+ "				\"RCNO\":\"8702141888021\",\r\n"
				+ "				\"MANG_BRCD\":\"560\",\r\n"
				+ "				\"ACNG_GRP_CODE\":\"\",\r\n"
				+ "				\"CSNO\":\"3000380818\",\r\n"
				+ "				\"EMPL_CUST_CONN_CLS_CODE\":\"\",\r\n"
				+ "				\"PWD_ERR_TMNU\":0,\r\n"
				+ "				\"SSTM_DATE\":\"\",\r\n"
				+ "				\"USE_STA_TIME\":\"\",\r\n"
				+ "				\"BSOP_DATE\":\"\",\r\n"
				+ "				\"D1_BEF_BSOP_DATE\":\"\",\r\n"
				+ "				\"PWD_MSTK_ABLE_TMNU\":0,\r\n"
				+ "				\"ACNT_EXPL\":\"\",\r\n"
				+ "				\"CRPT_RCNO\":\"0013A88EBD9B3B30A08D08D27163102C9B57\"\r\n"
				+ "			}\r\n"
				+ "		]\r\n"
				+ "	}\r\n"
				+ "}";
		
		Gson gson = new GsonBuilder().registerTypeAdapter(NeoPacketResponse.class, new NeoPacketResponseDeserializer())
					.create();
		
		NeoPacketResponse resp = gson.fromJson(json, NeoPacketResponse.class);
		
		System.out.println(resp);
	}
	
	
}
