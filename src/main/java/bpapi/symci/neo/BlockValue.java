package bpapi.symci.neo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BlockValue {

	public String name;
	public List<Map<String, Object>> values = new ArrayList<>();
	
	public BlockValue(String name) {
		this.name = name;
	}
	
	public void addValue(Map<String, Object> value) {
		values.add(value);
	}
	
	@Override
	public String toString() {
		return name + ":" + values;
	}
}
