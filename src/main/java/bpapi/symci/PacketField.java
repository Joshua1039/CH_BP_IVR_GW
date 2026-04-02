package bpapi.symci;

public class PacketField {
	
	public int seq;
	public String name;
	public DataType dataType;
	public FieldType fieldType;
	public int startPos;
	public int length;
	public boolean Rfield;
	
	@Override
	public String toString() {
		return seq + ":" + name + ":" + dataType + ":" + fieldType + ":" + startPos + ":" + length;
	}
}
