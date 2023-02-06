package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class DocumentVideo{

	@SerializedName("en")
	private String en;

	@SerializedName("sp")
	private String sp;

	public String getEn(){
		return en;
	}

	public String getSp(){
		return sp;
	}
}