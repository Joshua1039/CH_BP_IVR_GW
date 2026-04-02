package bpapi.symci;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class PacketConverter {
	
	public static final String encoding = "MS949";
	
	public PacketConverter(String packetDir) throws IOException, NumberFormatException {
		
		File root = new File(packetDir);
		
		if(root.exists() == false) {
			throw new IOException("not exist.");
		}
		
		File convertedRoot = new File(packetDir, "converted");
		
		if(convertedRoot.exists() == false) {
			convertedRoot.mkdirs();
		}
		
		Gson gson = new GsonBuilder()
				.setPrettyPrinting()
				.create();
		
		File headerFile = new File(root, "ArsBp.WJC");
		System.out.println(headerFile.getAbsolutePath());
		List<String> content = loadContent(headerFile);
		JsonArray header = convertToJson(headerFile, content, false);
		
		saveFile(new File(convertedRoot, "header.json"), gson.toJson(header));

		File[] files = root.listFiles(new FileFilter() {
			
			@Override
			public boolean accept(File file) {
				
				String fileName = file.getName();
				
				if(fileName.endsWith(".WJS") && fileName.contains("loop") == false) {
					return true;
				}else {
					return false;
				}
			}
		});
		
		for(int i = 0; i < files.length; i++) {
			
			int index = files[i].getName().indexOf(".");
			String packetId = files[i].getName().substring(0, index);
			
			JsonObject packet = new JsonObject();
			packet.addProperty("packetId", packetId);
//			packet.add("header", header);
			
			List<String> reqContent = loadContent(files[i]);
			JsonArray request = convertToJson(files[i], reqContent, false);
			packet.add("request", request);
			
			File loopReqFile = new File(packetDir, packetId + "_loop.WJS");
			
			if(loopReqFile.exists()) {
				List<String> loopContent = loadContent(loopReqFile);
				JsonArray loopRequest = convertToJson(loopReqFile, loopContent, true);
				packet.add("loopRequest", loopRequest);
			}
			
			File resFile = new File(packetDir, packetId + ".WJR");
			
			if(resFile.exists()) {
				List<String> resContent = loadContent(resFile);
				JsonArray response = convertToJson(resFile, resContent, false);
				packet.add("response", response);
			}else {
				packet.add("response", new JsonArray());
			}
			
			File loopFile = new File(packetDir, packetId + "_loop.WJR");
			
			if(loopFile.exists()) {
				List<String> resContent = loadContent(loopFile);
				JsonArray response = convertToJson(resFile, resContent, false);
				packet.add("loopResponse", response);
			}
			
			saveFile(new File(convertedRoot, packetId + ".json"), gson.toJson(packet));
		}
	}
	
	private void saveFile(File file, String json) throws UnsupportedEncodingException, FileNotFoundException, IOException {
		
		try(BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, false), encoding))){
			
			writer.write(json);
			writer.flush();
		}
	}
	
	private List<String> loadContent(File file) throws IOException {
		
		List<String> content = new ArrayList<>();
		
		try(BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), encoding))){
			
			String line;
			
			while((line = reader.readLine()) != null) {
				if(line.trim().length() > 0) {
					content.add(line);
				}
			}
		}
		
		return content;
	}
	
	private static JsonArray convertToJson(File file, List<String> content, boolean checkR) throws NumberFormatException {
		
		JsonArray arr = new JsonArray();

		for(int i = 0; i < content.size(); i++) {
			
			try {
			
				List<String> tokens = parseTokens(content.get(i));
				
				JsonObject field = new JsonObject();
				field.addProperty("seq", Integer.parseInt(tokens.get(0)));
				
				if(tokens.get(1).startsWith("R_")) {
					System.out.println(file.getName() + " " + tokens.get(0) + " " + tokens.get(1));
				}
				
				field.addProperty("name", tokens.get(1));
				field.addProperty("dataType", tokens.get(2));
				field.addProperty("startPos", Integer.parseInt(tokens.get(3)));
				field.addProperty("length", Integer.parseInt(tokens.get(4)));
				field.addProperty("fieldType", tokens.get(5));
				if(checkR && tokens.get(1).startsWith("R_")) {
					field.addProperty("R_field", true);
				}
				
				arr.add(field);
				
			}catch(Exception e) {
				
				System.out.println(file.getName() + " ERROR LINE(" + (i + 1) + ") " + " TOKENS=" + content.get(i) + " in " + ":ERROR:" + e.toString());
				throw e;
			}
		}

		return arr;
	}
	
	public static List<String> parseTokens(String line){
		
		List<String> tokens = new ArrayList<>();
		
		int tokenStart = -1;
		
		for(int i = 0; i < line.length(); i++) {
			
			char ch = line.charAt(i);
			
			if(ch != ' ' && ch != '\t') {
				
				if(tokenStart == -1) {
					tokenStart = i;
				}
				
			}else {
				
				if(tokenStart != -1) {
					tokens.add(line.substring(tokenStart, i));
					tokenStart = -1;
				}
			}
		}
		
		if(tokenStart != -1) {
			tokens.add(line.substring(tokenStart));
		}
		
		return tokens;
	}
	
	public static void main(String[] args) throws NumberFormatException, IOException {

		new PacketConverter("C:\\IVR\\workspaces\\packets");
		System.out.println("END");
	}
}
