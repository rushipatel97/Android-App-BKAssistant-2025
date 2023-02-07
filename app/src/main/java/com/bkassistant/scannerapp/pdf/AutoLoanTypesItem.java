package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class AutoLoanTypesItem{

	@SerializedName("value")
	private String value;

	@SerializedName("key")
	private String key;

	public String getValue(){
		return value;
	}

	public String getKey(){
		return key;
	}
}