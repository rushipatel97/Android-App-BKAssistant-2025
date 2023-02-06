package com.bkassistant.scannerapp.pdf;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class SignDocument{

	@SerializedName("doc_list")
	private List<DocListItem> docList;

	@SerializedName("enable_upload")
	private int enableUpload;

	public List<DocListItem> getDocList(){
		return docList;
	}

	public int getEnableUpload(){
		return enableUpload;
	}
}