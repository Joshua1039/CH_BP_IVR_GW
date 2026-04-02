package bpapi.util;

import java.io.IOException;

import javax.net.ssl.SSLContext;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;

public class HttpRequestSender {
	
	public static HttpResult sendHttpRequest(HttpRequestBase httpReq, String resEncoding, int connTimeOut, int readTimeOut) throws Exception {
		
		CloseableHttpClient httpClient = null;
		
		try {
		
			SSLContext sslContext = new SSLContextBuilder()
					.loadTrustMaterial(null, (x509CertChain, authType) -> true)
					.build();
			
			RequestConfig config = RequestConfig.custom()
					.setConnectTimeout(connTimeOut)
					.setSocketTimeout(readTimeOut).build();
			
			httpClient = HttpClientBuilder
					.create()
					.setSSLContext(sslContext)
					.setConnectionManager(
							new PoolingHttpClientConnectionManager(
									RegistryBuilder.<ConnectionSocketFactory>create()
									.register("HTTP", PlainConnectionSocketFactory.INSTANCE)
									.register("HTTPS", new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE))
									.build()
									)
							)
					.setDefaultRequestConfig(config)
					.build();

			HttpResponse response = httpClient.execute(httpReq);
			
			HttpEntity entity = response.getEntity();
			
			// logging...
			
			if(response.getStatusLine().getStatusCode() >= 200 && response.getStatusLine().getStatusCode() <= 299) {

				HttpResult result = new HttpResult();
				result.statusCode = response.getStatusLine().getStatusCode();
				result.body = EntityUtils.toString(entity, "utf-8");
				
				return result;
			
			}else {
			
				throw new IOException(response.getStatusLine().getStatusCode() + ": unexpected status code. HTTP error occurred.[" + EntityUtils.toString(entity, resEncoding) + "]");
			}
			
		}catch (ConnectTimeoutException e) {
			
			throw new IOException("cannot connect to ers." + e.toString(), e);
			
		}finally {
			
			if(httpClient != null) {
				try {
					httpClient.close();
				}catch(Exception ignore) {}
			}
		}	
	}
}
