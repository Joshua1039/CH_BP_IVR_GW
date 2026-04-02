package bpapi.bpservice;

import java.util.ArrayList;

import com.fasterxml.jackson.databind.ObjectMapper;

import bpapi.bpservice.ksc5601.stringToKSC5601List;
import bpapi.dto.KscDto;

public class KSC5601Service {

	public static KscDto getTTSMent(KscDto reqDto) {
		ArrayList<String> playList;
		try {
			playList = stringToKSC5601List.playVoice(Integer.parseInt(reqDto.getTtsType()), reqDto.getTtsMent());

//			Map<String, Object> map = new HashMap<>();
//	        map.put("ttsment", playList);

			ObjectMapper objectMapper = new ObjectMapper();
//	        String json = objectMapper.writeValueAsString(map);
			String json = objectMapper.writeValueAsString(playList);

			reqDto.setKsc5601Ment(json);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return reqDto;
	}
}
