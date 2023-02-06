package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class DocListItem{

	@SerializedName("path")
	private String path;

	@SerializedName("name")
	private String name;

	public String getPath(){
		return path;
	}

	public String getName(){
		return name;
	}
}