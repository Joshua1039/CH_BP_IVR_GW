package bpapi.symci.neo;

public class NeoPacketField {

	public String name;
	public String desc;
	public FieldDataType type;
	public int length;
	
	public String[] orgData;
	
	@Override
	public String toString() {
		return name + ":" + desc + ":" + type + ":" + length;
	}
}
