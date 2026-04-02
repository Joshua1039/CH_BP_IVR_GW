package bpapi.symci.neo;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class NeoPacketLayout {
	
	public String meta;
	public String name;
	public String queryType;
	
	public List<Block> inBlocks = new ArrayList<>();
	public List<Block> outBlocks = new ArrayList<>();
	public List<Block> nextBlocks = new ArrayList<>();
	
	public NeoPacketLayout() {}
	
	@Override
	public String toString() {
		return meta + ":" + name + ":" + queryType + ":" + inBlocks + " " + outBlocks + " " + nextBlocks;
	}
	
	public static void main(String[] args) {
		
		String layout = "{\r\n"
				+ "	\"meta\": \"ARS 전용 온라인 사고등록 조회,obaci_accd_017r,COMPRESS,DIGSIGN=0,RECLEN=4,SERVERNO=9,DESCRIPTION=실명확인번호,계좌번호,비밀번호,처리구분으로 해당 사고 내역 조회를 한다.,VERSION=00000001,CREATER=최문정,CREDATE=20130619,MODIFYER=NONE\",\r\n"
				+ "	\"name\": \"obaci_accd_017r\",\r\n"
				+ "	\"querytype\": \".Func\",\r\n"
				+ "	\"blocks\":\r\n"
				+ "	{\r\n"
				+ "		\"InBlock1\":\r\n"
				+ "		{\r\n"
				+ "			\"type\": \"input\",\r\n"
				+ "			\"format\":\r\n"
				+ "			[\r\n"
				+ "				\"계좌번호,ACNO,string,9,0,0,9\",\r\n"
				+ "				\"계좌 비밀번호,ACNT_PWD,string,68,0,0,68\",\r\n"
				+ "				\"처리 구분 코드,PROS_CLS_CODE,string,1,0,0,1\",\r\n"
				+ "				\"사고 등록 대상 구분 코드,ACDN_REG_TRGT_CLS_CODE,string,1,0,0,1\",\r\n"
				+ "				\"실명확인번호,RCNO,string,13,0,0,13\"\r\n"
				+ "			]\r\n"
				+ "		},\r\n"
				+ "		\"OutBlock1\":\r\n"
				+ "		{\r\n"
				+ "			\"type\": \"output\",\r\n"
				+ "			\"occurs\": \"30\",\r\n"
				+ "			\"format\":\r\n"
				+ "			[\r\n"
				+ "				\"계좌번호,ACNO,string,9,0,0,9\",\r\n"
				+ "				\"계좌일련번호,ASNO,string,3,0,0,3\",\r\n"
				+ "				\"사고 유형 코드,ACDN_TYPE_CODE,string,2,0,0,2\",\r\n"
				+ "				\"사고 등록 일자,ACDN_REG_DATE,string,8,0,0,8\",\r\n"
				+ "				\"사고 등록 일련번호,ACDN_REG_SRNO,numstring,11,0,0,10\",\r\n"
				+ "				\"사고 해제 일자,ACDN_RVOK_DATE,string,8,0,0,8\",\r\n"
				+ "				\"신용 카드번호,CRDT_CDNO,string,16,0,0,16\",\r\n"
				+ "				\"코드 명,CODE_NAME,string,100,0,0,100\",\r\n"
				+ "				\"UI 실명번호,UI_RLNO,string,13,0,0,13\",\r\n"
				+ "				\"UI 지역번호 1,UI_ARCD_1,string,4,0,0,4\",\r\n"
				+ "				\"UI 국번호 1,UI_TONO_1,string,4,0,0,4\",\r\n"
				+ "				\"UI 전화번호 1,UI_TELNO_1,string,4,0,0,4\",\r\n"
				+ "				\"대외기관 코드,EXIN_CODE,string,3,0,0,3\",\r\n"
				+ "				\"신용카드 제휴 코드,CRCR_HPEO_CODE,string,5,0,0,5\"\r\n"
				+ "			]\r\n"
				+ "		},\r\n"
				+ "		\"NextBlock1\":\r\n"
				+ "		{\r\n"
				+ "			\"type\": \"nextflag\",\r\n"
				+ "			\"format\":\r\n"
				+ "			[\r\n"
				+ "				\"사고 등록 일자,ACDN_REG_DATE,string,8,0,0,8\",\r\n"
				+ "				\"사고 등록 일련번호,ACDN_REG_SRNO,numstring,11,0,0,10\",\r\n"
				+ "				\"지급1 정지 발생 일련번호,PRVS_SUSP_OCRN_SRNO,numstring,4,0,0,3\"\r\n"
				+ "			]\r\n"
				+ "		}\r\n"
				+ "	}\r\n"
				+ "}";
		
		Gson gson = new GsonBuilder()
				.registerTypeAdapter(NeoPacketLayout.class, new NeoPacketLayoutDeserializer())
				.create();
		
		System.out.println(gson.fromJson(layout, NeoPacketLayout.class));
	}
}
