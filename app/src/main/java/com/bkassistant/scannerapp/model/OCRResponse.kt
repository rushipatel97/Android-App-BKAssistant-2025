package com.bkassistant.scannerapp.model

class OCRResponse : java.io.Serializable{
    var serviceName: String = ""
    var accountNumber: String = ""
    var statementDate: String = ""
    var monthlyPayment: String = ""
    var pastDueAmount: String = ""
    var loanTotalAmount: String = ""
    var interestRate: String = ""
    var vin: String = ""

    var year: String = ""
    var wagesAndSalaries = ""
    var taxExemptInterest = ""
    var qualifiedDividends = ""
    var iraDistributions = ""
    var pensionsAndAnnuities = ""
    var socialSecurityBenefits = ""
    var otherIncomeFromSchedule = ""

    var licenseNumber = ""
    var nameOnLicense = ""
    var address = ""
    var lastName = ""
    var dob = ""
    var expireDate = ""
    var postalCode = ""
    var city = ""
    var state = ""

    var w2Name = ""
    var w2GrossDistribution = ""
    var w2Year = ""

    var overPaidAmount = ""
    var refundAmount = ""

    var ssn = ""

    constructor()
}