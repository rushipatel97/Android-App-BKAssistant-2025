package com.bkassistant.scannerapp.pdf;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public class Documents{

	@SerializedName("sign_document")
	private SignDocument signDocument;

	@SerializedName("auto_loan_companies")
	private List<AutoLoanCompaniesItem> autoLoanCompanies;

	@SerializedName("document_video")
	private DocumentVideo documentVideo;

	@SerializedName("auto_loan_types")
	private List<AutoLoanTypesItem> autoLoanTypes;

	@SerializedName("title")
	private String title;

	@SerializedName("list")
	private List<ListItem> list;

	@SerializedName("mortgage_loan_companies")
	private List<MortgageLoanCompaniesItem> mortgageLoanCompanies;

	public SignDocument getSignDocument(){
		return signDocument;
	}

	public List<AutoLoanCompaniesItem> getAutoLoanCompanies(){
		return autoLoanCompanies;
	}

	public DocumentVideo getDocumentVideo(){
		return documentVideo;
	}

	public List<AutoLoanTypesItem> getAutoLoanTypes(){
		return autoLoanTypes;
	}

	public String getTitle(){
		return title;
	}

	public List<ListItem> getList(){
		return list;
	}

	public List<MortgageLoanCompaniesItem> getMortgageLoanCompanies(){
		return mortgageLoanCompanies;
	}
}