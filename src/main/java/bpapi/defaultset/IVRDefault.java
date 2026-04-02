package bpapi.defaultset;

public class IVRDefault {
	
	public static final String IVR_SERVER_NAME = "CHIVRREAL";
	public static final String IVR_SERVER_NUM = "9999";
	
	public static final String IVR_LOG_PATH = "/home/IVRUser/gatewayServer/logs/IVR/";
	public static final String IVR_LOG_LEVEL = "DEBUG";
	public static final String IVR_LOG_TARGET = "CONSOLE";

	public static final String ERS_LOG_PATH = "/home/IVRUser/gatewayServer/logs/ERS/";
	public static final String ERS_URL_EVT = "http://192.168.217.50:8900/dc/api/v1/ivrevt";
	public static final String ERS_URL_SVC = "http://192.168.217.50:8900/dc/api/v1/ivrsvc";
	public static final String ERS_URL_CALL = "http://192.168.217.50:8900/dc/api/v1/ivrcall";
	
	public static final int ERS_CONNTIMEOUT = 3000;
	public static final int ERS_READTIMEOUT = 5000;
	
	public static final int MCI_CONNTIMEOUT = 5000;
	public static final int MCI_READTIMEOUT = 30000;
	
	public static final String NODE_URL = "http://172.26.14.131:7795/query";
	
	
	public static final int SESSION_MAX_TTS_FILES_COUNT = 201;
}
