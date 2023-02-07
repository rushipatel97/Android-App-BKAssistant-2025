package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class AutoLoanCompaniesItem{

	@SerializedName("alcomp_name")
	private String alcompName;

	@SerializedName("alcomp_state")
	private String alcompState;

	@SerializedName("ocr_sample_image")
	private Object ocrSampleImage;

	@SerializedName("alcomp_address")
	private String alcompAddress;

	@SerializedName("id")
	private int id;

	@SerializedName("alcomp_city")
	private String alcompCity;

	@SerializedName("alcomp_zip")
	private String alcompZip;

	public String getAlcompName(){
		return alcompName;
	}

	public String getAlcompState(){
		return alcompState;
	}

	public Object getOcrSampleImage(){
		return ocrSampleImage;
	}

	public String getAlcompAddress(){
		return alcompAddress;
	}

	public int getId(){
		return id;
	}

	public String getAlcompCity(){
		return alcompCity;
	}

	public String getAlcompZip(){
		return alcompZip;
	}
}