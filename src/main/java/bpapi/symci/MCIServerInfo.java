package bpapi.symci;

public class MCIServerInfo {
		
	public String ip;
	public int port;
	
	public int connTimeout;
	public int readTimeout;
	
	public MCIServerInfo() {}
	
	public MCIServerInfo(String ip, int port) {
		this.ip = ip;
		this.port = port;
	}

	@Override
	public String toString() {
		return ip + ":" + port;
	}
}
