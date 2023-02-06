package com.bkassistant.scannerapp.pdf;

import com.google.gson.annotations.SerializedName;

public class ListItem{

	@SerializedName("using_common_video")
	private boolean usingCommonVideo;

	@SerializedName("company_label")
	private String companyLabel;

	@SerializedName("sample_img")
	private String sampleImg;

	@SerializedName("tutorial_video")
	private TutorialVideo tutorialVideo;

	@SerializedName("document_status")
	private int documentStatus;

	@SerializedName("document_enable_reupload")
	private int documentEnableReupload;

	@SerializedName("document_decline_reason")
	private String documentDeclineReason;

	@SerializedName("type")
	private String type;

	@SerializedName("title")
	private String title;

	@SerializedName("category")
	private int category;

	@SerializedName("is_uploaded")
	private boolean isUploaded;

	@SerializedName("ocr_needed")
	private boolean ocrNeeded;

	public boolean isUsingCommonVideo(){
		return usingCommonVideo;
	}

	public String getCompanyLabel(){
		return companyLabel;
	}

	public String getSampleImg(){
		return sampleImg;
	}

	public TutorialVideo getTutorialVideo(){
		return tutorialVideo;
	}

	public int getDocumentStatus(){
		return documentStatus;
	}

	public int getDocumentEnableReupload(){
		return documentEnableReupload;
	}

	public String getDocumentDeclineReason(){
		return documentDeclineReason;
	}

	public String getType(){
		return type;
	}

	public String getTitle(){
		return title;
	}

	public int getCategory(){
		return category;
	}

	public boolean isIsUploaded(){
		return isUploaded;
	}

	public boolean isOcrNeeded(){
		return ocrNeeded;
	}
}