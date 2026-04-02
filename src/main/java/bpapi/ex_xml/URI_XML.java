package bpapi.ex_xml;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.text.ParseException;

import javax.net.ssl.SSLContext;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;


public class URI_XML extends ExternalXML {
	
	public XMLUri uri;

	public URI_XML(Element element) throws DOMException, ParseException {
		
		if(element.getNodeName().contentEquals("URI_XML") == false) {
			throw new IllegalArgumentException("invalid element " + element.getNodeName());
		}
		
		name = element.getAttribute("NAME");
		
		if(name.trim().length() == 0) {
			throw new IllegalArgumentException("URI_XML NAME attribute must be set.");
		}
		
		int intervalSec = -1;

		try {
			intervalSec = Integer.parseInt(element.getAttribute("INTERVAL_SECOND"));
		}catch(Exception e) {
			throw new IllegalArgumentException("URI_XML INTERVAL_SECOND attribute must be set.");
		}
		
		interval = new XMLInterval(intervalSec);
		
		fileInterval = new XMLInterval(intervalSec);
		
		if(fileInterval.intervalSec > 0) {
		
			fileDir = new File(element.getAttribute("FILEDIR"));
			
			if(fileDir.exists() == false) {
				fileDir.mkdirs();
			}
			
			if(fileDir.exists() == false || fileDir.isDirectory() == false) {
				throw new IllegalArgumentException(fileDir.getAbsolutePath() + " does not exist or is not a directory.");
			}
		}
		
		NodeList nodeList = element.getElementsByTagName("URI");
		
		if(nodeList.getLength() == 0) {
			throw new IllegalArgumentException("<URI> element must be set.");
		}
		
		for(int i = 0; i < nodeList.getLength(); i++) {
			
			Node node = nodeList.item(i);
			
			if(node.getNodeName().contentEquals("URI")) {
				uri = new XMLUri((Element)node);
			}
		}
	}
	
	@Override
	public Document generateXML() throws Exception {
		
		xmlDocument = generateDocument(xmlSchema);
		
		return xmlDocument;
	}

	private Document generateDocument(XMLSchema rootSchema) throws Exception {
		
		if(uri.method.contentEquals("GET")) {
			
			return sendGetRequest();
			
		}else if(uri.method.contentEquals("POST")) {
			
			return sendPostRequest();
			
		}else {
			
			throw new IllegalArgumentException("Invalid URI method[" + uri.method + "]");
		}
	}
	
	public Document sendGetRequest() throws Exception {
		
		CloseableHttpClient httpClient = null;
		
		try {
		
			SSLContext sslContext = new SSLContextBuilder()
					.loadTrustMaterial(null, (x509CertChain, authType) -> true)
					.build();
			
			RequestConfig config = RequestConfig.custom()
					.setConnectTimeout(uri.connTimeout)
					.setSocketTimeout(uri.readTimeout).build();
			
			httpClient = HttpClientBuilder
					.create()
					.setSSLContext(sslContext)
					.setConnectionManager(
							new PoolingHttpClientConnectionManager(
									RegistryBuilder.<ConnectionSocketFactory>create()
									.register("http", PlainConnectionSocketFactory.INSTANCE)
									.register("https", new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE))
									.build()
									)
							)
					.setDefaultRequestConfig(config)
					.build();
			
			HttpGet get = new HttpGet(uri.endPoint);
			
			HttpResponse response = httpClient.execute(get);
			
			HttpEntity entity = response.getEntity();
			
			if(response.getStatusLine().getStatusCode() == 200 && entity != null) {
				
				String responseBody = EntityUtils.toString(entity, "UTF-8");
				EntityUtils.consume(entity);
				
				DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
				InputSource is = new InputSource();
				is.setCharacterStream(new StringReader(responseBody));
				Document doc = builder.parse(is);
										
				return doc;
			
			}else {
			
				throw new IOException(response.getStatusLine().getStatusCode() + ": unexpected status code. HTTP error occurred.");
			}
							
		}finally {
			
			if(httpClient != null) {
				try {
					httpClient.close();
				}catch(Exception ignore) {}
			}
		}	
	}
	
	public Document sendPostRequest() throws Exception {
		
		CloseableHttpClient httpClient = null;
		
		try {
		
			SSLContext sslContext = new SSLContextBuilder()
					.loadTrustMaterial(null, (x509CertChain, authType) -> true)
					.build();
			
			RequestConfig config = RequestConfig.custom()
					.setConnectTimeout(uri.connTimeout)
					.setSocketTimeout(uri.readTimeout).build();
			
			httpClient = HttpClientBuilder
					.create()
					.setSSLContext(sslContext)
					.setConnectionManager(
							new PoolingHttpClientConnectionManager(
									RegistryBuilder.<ConnectionSocketFactory>create()
									.register("http", PlainConnectionSocketFactory.INSTANCE)
									.register("https", new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE))
									.build()
									)
							)
					.setDefaultRequestConfig(config)
					.build();
			
			HttpPost post = new HttpPost(uri.endPoint);

			post.setHeader("Accept", "*/*");
			post.setHeader(HttpHeaders.CONTENT_TYPE, "application/xml; charset=UTF-8");
			post.setEntity(new StringEntity(uri.postPayload, "UTF-8"));
			
			HttpResponse response = httpClient.execute(post);
			
			HttpEntity entity = response.getEntity();
			
			if(response.getStatusLine().getStatusCode() == 200 && entity != null) {
				
				String responseBody = EntityUtils.toString(entity, "UTF-8");
				EntityUtils.consume(entity);
				
				DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
				InputSource is = new InputSource();
				is.setCharacterStream(new StringReader(responseBody));
				Document doc = builder.parse(is);
						
				return doc;
			
			}else {
			
				throw new IOException(response.getStatusLine().getStatusCode() + ": unexpected status code. HTTP error occurred.");
			}
							
		}finally {
			
			if(httpClient != null) {
				try {
					httpClient.close();
				}catch(Exception ignore) {}
			}
		}	
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj == null || (obj instanceof URI_XML) == false) {
			return false;
		}
		
		URI_XML other = (URI_XML)obj;
		
		if(name.contentEquals(other.name) == false) {
			return false;
		}
		
		if(interval.intervalSec != other.interval.intervalSec) {
			return false;
		}
		
		if(fileInterval.intervalSec != other.fileInterval.intervalSec) {
			return false;
		}
		
		if(uri.equals(other.uri) == false) {
			return false;
		}
		
		return true;
	}
}
