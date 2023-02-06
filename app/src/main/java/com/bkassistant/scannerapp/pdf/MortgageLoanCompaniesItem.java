package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class MortgageLoanCompaniesItem{

	@SerializedName("mortgage_city")
	private String mortgageCity;

	@SerializedName("mortgage_state")
	private String mortgageState;

	@SerializedName("ocr_sample_image")
	private Object ocrSampleImage;

	@SerializedName("mortgage_zip")
	private String mortgageZip;

	@SerializedName("mortgage_address")
	private String mortgageAddress;

	@SerializedName("id")
	private int id;

	@SerializedName("mortgage_name")
	private String mortgageName;

	public String getMortgageCity(){
		return mortgageCity;
	}

	public String getMortgageState(){
		return mortgageState;
	}

	public Object getOcrSampleImage(){
		return ocrSampleImage;
	}

	public String getMortgageZip(){
		return mortgageZip;
	}

	public String getMortgageAddress(){
		return mortgageAddress;
	}

	public int getId(){
		return id;
	}

	public String getMortgageName(){
		return mortgageName;
	}
}