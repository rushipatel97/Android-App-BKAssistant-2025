package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class Data{

	@SerializedName("documents")
	private Documents documents;

	public Documents getDocuments(){
		return documents;
	}
}