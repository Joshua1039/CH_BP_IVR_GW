package bpapi.symci;

public class NODEJSServerInfo {
	public String scheme;
	public String ip;
	public int port;
	public String path;
	
	public int connTimeout;
	public int readTimeout;
	
	public NODEJSServerInfo() {}
	
	public NODEJSServerInfo(String ip, int port) {
		this.ip = ip;
		this.port = port;
	}

	@Override
	public String toString() {
		return ip + ":" + port;
	}
}
