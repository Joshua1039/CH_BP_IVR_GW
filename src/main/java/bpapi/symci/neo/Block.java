package bpapi.symci.neo;

import java.util.ArrayList;
import java.util.List;

public class Block {
	
	public enum Type {
		input, output, nextflag
	}
	
	public String name;
	public Type type;
	public int occurs = 1;
	public List<NeoPacketField> format = new ArrayList<>();
	
	public Block(String name) {
		this.name = name;
	}
	
	@Override
	public String toString() {
		return name + "[" + type + "] FORMATS[" + format + "]";
	}
}
