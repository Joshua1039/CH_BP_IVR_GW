package bpapi.tts;

public class TTSServer {
	
	public String ip;
	public String port;
	public String name;
	
	public int getIntPort() {
		return Integer.parseInt(port);
	}
	
	@Override
	public String toString() {
		return name + "(" + ip + ":" + port + ")";
	}
}
