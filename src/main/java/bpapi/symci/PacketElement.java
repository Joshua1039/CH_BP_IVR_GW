package bpapi.symci;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public abstract class PacketElement {
	
	public static final String ENCODING = "euc-kr";
	
	private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
	
	protected List<PacketField> fieldList;
	protected int fieldLength;
	
	protected PacketElement() {
		fieldList = new ArrayList<>();
		fieldLength = 0;
	}

	protected PacketElement(List<PacketField> fieldList) {
		
		this.fieldList = fieldList;
		
		fieldLength = 0;
		
		for(int i = 0; i < fieldList.size(); i++) {
			PacketField field = fieldList.get(i);
			fieldLength += field.length;
		}
	}
	
	public int getFieldCount() {
		return fieldList.size();
	}
	
	public int getFieldLength() {
		return fieldLength;
	}
	
	protected abstract void putValue(String key, String value);
	
	protected PacketElement(List<PacketField> fieldList, InputStream in) throws IOException {

		this.fieldList = fieldList;
		
		fieldLength = 0;
		
		for(int i = 0; i < fieldList.size(); i++) {
			
			PacketField field = fieldList.get(i);
			String value = readField(in, field);
			putValue(String.valueOf(i), value);
			
			fieldLength += field.length;
		}
	}
	
	protected String readField(InputStream in, PacketField field) throws IOException {
		
		byte[] value = readBytes(in, field.length);
		
		if(field.dataType == DataType.I) { // NUMBER
			
			for(int z = 0; z < field.length; z++) {
				if(value[z] == 48) { // '0'
					return new String(value, z, field.length - z, "euc-kr").trim();
				}
			}
			
			throw new IOException("cannot read number[" + field.name + "] properly. '0' not found in data[" + new String(value, "euc-kr") + "]");
		
		}else {
			return new String(value, ENCODING).trim();
		}
	}

	public byte[] readBytes(InputStream in, int length) throws IOException {
		
		int data;
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
			
			while((data = in.read()) != -1) {
				
				out.write((byte)(data & 0x00ff));
				
				if(out.size() == length) {
					return out.toByteArray();
				}
			}
			
			throw new IOException("cannot read data length=" + length);
		}
	}
	
	public int setBytes(byte[] data, int offset) throws IOException {
		
		for(int i = 0; i < fieldList.size(); i++) {
			
			PacketField field = fieldList.get(i);
			
			if(field.dataType == DataType.I) { // NUMBER

				boolean added = false;
				
				for(int z = 0; z < field.length; z++) {
					
					if(data[offset + z] == 48) { // '0'
						String value = new String(data, offset + z, field.length - z, "euc-kr");
						putValue(String.valueOf(i), value);
						offset += field.length;
						added = true;
					}
				}
				
				if(added == false) {
					throw new IOException("cannot read number.");
				}
				
			}else { // STRING
				String value = new String(data, offset, field.length, "euc-kr");
				putValue(String.valueOf(i), value);
				offset += field.length;
			}
		}
		
		return offset;
	}
	
	protected byte[] getPaddedBytes(String value, int length, char padChar, PaddingType padType) throws IOException {
		
		byte[] bytes;
		
		if(value == null) {
			
			bytes = new byte[length];
			
			for(int i = 0; i < length; i++) {
				bytes[i] = (byte)padChar;
			}
			
			return bytes;
		}
		
		bytes = value.getBytes(ENCODING);
		
		// bytes length is larger than expected length
		if(bytes.length > length) {
			throw new IllegalStateException("value[" + value + "] value.getBytes() length=" + bytes.length + " is larger than exepcted length[" + length + "]");
		}
		
		try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
			
			int remains = length - bytes.length;

			if(padType == PaddingType.SUFFIX) {
				
				out.write(bytes);
				
				for(int i = 0; i < remains; i++) {
					out.write((byte)padChar);
				}
			
			}else {
				
				for(int i = 0; i < remains; i++) {
					out.write((byte)padChar);
				}
				
				out.write(bytes);
			}

			return out.toByteArray();
		}
	}
	
	public abstract byte[] getBytes() throws IOException;

	public static String getPaddedNumber(int value, int length) {
		return String.format("%0" + length + "d", value);
	}
	
	public static String getLocalIpAddr() {
		return "";
	}
	
	public static String getToday() {
		return dateFormat.format(new Date());
	}
	
	public abstract boolean hasEmptyValues();
}
