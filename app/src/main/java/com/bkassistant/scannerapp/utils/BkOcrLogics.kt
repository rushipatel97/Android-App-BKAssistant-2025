package com.bkassistant.scannerapp.utils

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.bkassistant.scannerapp.documents.UploadDocumentActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.model.OCRRectValueResponse
import com.bkassistant.scannerapp.model.OCRResponse
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Matcher
import java.util.regex.Pattern


class BkOcrLogics {

    var imageHeight: Int = 0
    var imageWidth: Int = 0
    var serviceName: String = ""

    enum class DocumentType {
        wellsFargoMortgage,//d
        flagStarBankMortgage,//d
        freedomMortgage,//d
        pennyMacMortgage,//d
        seleneFinanceMortgage,//d
        bayViewMortgage,//d
        newRezMortgage,//d
        loanDepotMortgage,//d
        fayServicingMortgage,//d
        usBankMortgage,//d
        chaseMortgage,//d
        mrCooperMortgage,//d
        gregoryFundingMortgage,
        spsMortgage,//d
        carringtonMortgage,//d
        specializedLoanServicing,//d
        shellPointMortgage,//d
        rushMoreMortgage,//d
        roundPointMortgage,//d
        twentyFirstCentMortgage,//d
        priorYearTaxReturns,
        lastYearTaxReturns,
        lastYearW2,
        yearBeforeW2,
        none
    }

    private fun getDocumentType(strings: String): DocumentType {
        val string = strings.toLowerCase()
        if (string.contains("wells fargo")) {
            serviceName = "Wells Fargo"
            return DocumentType.wellsFargoMortgage
        } else if (string.contains("flagstar bank")) {
            serviceName = "Flagstar Bank"
            return DocumentType.flagStarBankMortgage
        } else if (string.contains("freedom mortgage")) {
            serviceName = "Freedom Mortgage"
            return DocumentType.freedomMortgage
        } else if (string.contains("pennymac loan services")) {
            serviceName = "Pennymac Loan Services"
            return DocumentType.pennyMacMortgage
        } else if (string.contains("selene®") || string.contains("selene")) {
            serviceName = "Selene"
            return DocumentType.seleneFinanceMortgage
        } else if (string.contains("bayview")) {
            serviceName = "Bay View"
            return DocumentType.bayViewMortgage
        } else if (string.contains("newrez")) {
            serviceName = "Newrez"
            return DocumentType.newRezMortgage
        } else if (string.contains("loandepot")) {
            serviceName = "Loandepot"
            return DocumentType.loanDepotMortgage
        } else if (string.contains("fay servicing") || string.contains("fayservicing")) {
            serviceName = "Fay Servicing"
            return DocumentType.fayServicingMortgage
        } else if (string.contains("usbank")) {
            serviceName = "USBank"
            return DocumentType.usBankMortgage
        } else if (string.contains("chase") || string.contains("Chaso")) {
            serviceName = "Chase"
            return DocumentType.chaseMortgage
        } else if (string.contains("mr. cooper")) {
            serviceName = "Mr. Cooper"
            return DocumentType.mrCooperMortgage
        } else if (string.contains("gregory funding")) {
            serviceName = "Gregory Funding"
            return DocumentType.gregoryFundingMortgage
        } else if (string.contains("select portfolio servicing")) {
            serviceName = "Select Portfolio Servicing"
            return DocumentType.spsMortgage
        } else if (string.contains("carrington")) {
            serviceName = "Carrington"
            return DocumentType.carringtonMortgage
        } else if (string.contains("specialized loan servicing")) {
            serviceName = "Specialized Loan Servicing"
            return DocumentType.specializedLoanServicing
        } else if (string.contains("shellpoint mortgage servicing")) {
            serviceName = "Shellpoint Mortgage Servicing"
            return DocumentType.shellPointMortgage
        } else if (string.contains("rushmore loan")) {
            serviceName = "Rushmore Loan"
            return DocumentType.rushMoreMortgage
        } else if (string.contains("roundpointmortgage")) {
            serviceName = "Roundpointmortgage"
            return DocumentType.roundPointMortgage
        } else if (string.contains("21st mortgage corporation")) {
            serviceName = "21st mortgage corporation"
            return DocumentType.twentyFirstCentMortgage
        } else {
            if (string.contains("SERVICING".toLowerCase()) || string.contains("fayserv")
                || string.contains("fay se") || string.contains("fayse") || string.contains("FSERVICING".toLowerCase()) ||
                string.contains("www.feyse")
            ) {
                serviceName = "Fay Servicing"
                return DocumentType.fayServicingMortgage
            }

            return DocumentType.none
        }
    }

    fun getDocumentTypes(strings: Array<String>): DocumentType {
        var documentType: DocumentType = DocumentType.none

        for (string in strings) {
            if (string.contains("wells fargo")) {
                documentType = DocumentType.wellsFargoMortgage
            } else if (string.contains("flagstar bank")) {
                documentType = DocumentType.flagStarBankMortgage
            } else if (string.contains("freedom mortgage")) {
                documentType = DocumentType.freedomMortgage
            } else if (string.contains("pennymac loan services")) {
                documentType = DocumentType.pennyMacMortgage
            } else if (string.contains("selene®")) {
                documentType = DocumentType.seleneFinanceMortgage
            } else if (string.contains("bayview")) {
                documentType = DocumentType.bayViewMortgage
            } else if (string.contains("newrez")) {
                documentType = DocumentType.newRezMortgage
            } else if (string.contains("loandepot")) {
                documentType = DocumentType.loanDepotMortgage
            } else if (string.contains("fay servicing") || string.contains("fayservicing")) {
                documentType = DocumentType.fayServicingMortgage
            } else if (string.contains("usbank")) {
                documentType = DocumentType.usBankMortgage
            } else if (string.contains("chase")) {
                documentType = DocumentType.chaseMortgage
            } else if (string.contains("mr. cooper")) {
                documentType = DocumentType.mrCooperMortgage
            } else if (string.contains("gregory funding")) {
                documentType = DocumentType.gregoryFundingMortgage
            } else if (string.contains("select portfolio servicing")) {
                documentType = DocumentType.spsMortgage
            } else if (string.contains("carrington mortgage services")) {
                documentType = DocumentType.carringtonMortgage
            } else if (string.contains("specialized loan servicing")) {
                documentType = DocumentType.specializedLoanServicing
            } else if (string.contains("shellpoint mortgage servicing")) {
                documentType = DocumentType.shellPointMortgage
            } else if (string.contains("rushmore loan")) {
                documentType = DocumentType.rushMoreMortgage
            } else if (string.contains("roundpointmortgage")) {
                documentType = DocumentType.roundPointMortgage
            } else if (string.contains("21st mortgage corporation")) {
                documentType = DocumentType.twentyFirstCentMortgage
            } else {
                documentType = DocumentType.none
            }

            if (documentType != DocumentType.none) {
                break
            }
        }
        return documentType
    }

    private fun getAccountNumberRegex(documentType: DocumentType): String {
        var patternText = ""
        if (documentType == DocumentType.wellsFargoMortgage || documentType == DocumentType.freedomMortgage || documentType == DocumentType.seleneFinanceMortgage ||
            documentType == DocumentType.newRezMortgage || documentType == DocumentType.usBankMortgage || documentType == DocumentType.chaseMortgage ||
            documentType == DocumentType.mrCooperMortgage || documentType == DocumentType.spsMortgage || documentType == DocumentType.specializedLoanServicing ||
            documentType == DocumentType.shellPointMortgage || documentType == DocumentType.rushMoreMortgage || documentType == DocumentType.roundPointMortgage
        ) {
            patternText = "[0-9]{10}"
        } else if (documentType == DocumentType.pennyMacMortgage || documentType == DocumentType.loanDepotMortgage || documentType == DocumentType.carringtonMortgage) {
            patternText = "^[0-9]{10}$"
        } else if (documentType == DocumentType.flagStarBankMortgage) {
            patternText = "[0-9]{9}"
        } else if (documentType == DocumentType.fayServicingMortgage) {
            patternText = "^[0-9]{6}$"
        } else if (documentType == DocumentType.bayViewMortgage) {
            patternText = "^[0-9]{6}$"
        } else if (documentType == DocumentType.gregoryFundingMortgage) {
            patternText = "[0-9]{6}-[0-9]{3}"
        } else if (documentType == DocumentType.twentyFirstCentMortgage) {
            patternText = "[0-9]{6}-[0-9]{1}"
        }
        return patternText
    }

    private fun getDateRegex(documentType: DocumentType): String {
        var patternText = ""
        if (documentType == DocumentType.wellsFargoMortgage || documentType == DocumentType.flagStarBankMortgage || documentType == DocumentType.freedomMortgage ||
            documentType == DocumentType.bayViewMortgage || documentType == DocumentType.loanDepotMortgage || documentType == DocumentType.usBankMortgage ||
            documentType == DocumentType.specializedLoanServicing || documentType == DocumentType.carringtonMortgage
        ) {
            patternText = "[0-9]{2}/[0-9]{2}/[0-9]{2}"
        } else if (documentType == DocumentType.pennyMacMortgage) {
            patternText = "[a-z] [0-9], [0-9]{4}"
        } else if (documentType == DocumentType.seleneFinanceMortgage || documentType == DocumentType.newRezMortgage || documentType == DocumentType.fayServicingMortgage ||
            documentType == DocumentType.chaseMortgage || documentType == DocumentType.mrCooperMortgage || documentType == DocumentType.gregoryFundingMortgage ||
            documentType == DocumentType.spsMortgage || documentType == DocumentType.shellPointMortgage || documentType == DocumentType.rushMoreMortgage ||
            documentType == DocumentType.twentyFirstCentMortgage || documentType == DocumentType.roundPointMortgage
        ) {
            patternText = "[0-9]{2}/[0-9]{2}/[0-9]{4}"
        }

        return patternText
    }

    private fun getInterestRateRegex(documentType: DocumentType): String {
        if (documentType == DocumentType.bayViewMortgage) {
            return "[0-9]+.*[0-9]*%"
        }
        return "[0-9]+.[0-9]+%"
    }

    private fun getDateFormat(documentType: DocumentType): String {
        var dateFormat = ""

        when (documentType) {
            DocumentType.wellsFargoMortgage, DocumentType.flagStarBankMortgage, DocumentType.freedomMortgage, DocumentType.bayViewMortgage, DocumentType.loanDepotMortgage,
            DocumentType.usBankMortgage, DocumentType.carringtonMortgage, DocumentType.specializedLoanServicing
            -> dateFormat = "MM/dd/yy"

            DocumentType.pennyMacMortgage
            -> dateFormat = "MMMM dd, yyyy"

            DocumentType.newRezMortgage, DocumentType.fayServicingMortgage, DocumentType.chaseMortgage, DocumentType.mrCooperMortgage, DocumentType.spsMortgage,
            DocumentType.shellPointMortgage, DocumentType.rushMoreMortgage, DocumentType.twentyFirstCentMortgage, DocumentType.seleneFinanceMortgage
            -> dateFormat = "MM/dd/yyyy"

            DocumentType.gregoryFundingMortgage, DocumentType.roundPointMortgage, DocumentType.none
            -> dateFormat = ""

            else -> { // Note the block
                dateFormat = ""
            }
        }

        return dateFormat
    }

    private fun parseSSNNumber(result: Text): OCRResponse {

        var resultSSN = ""
        /*val dashRegex = "^(?!219-09-9999|078-05-1120)(?!666|000|9\\d{2})\\d{3}-(?!00)\\d{2}-(?!0{4})\\d{4}\$"
        val spaceRegex = "^(?!219 09 9999|078 05 1120)(?!666|000|9\\d{2})\\d{3} (?!00)\\d{2} (?!0{4})\\d{4}\$"
        val noDashNoSpaceRegex = "^(?!219099999|078051120)(?!666|000|9\\d{2})\\d{3}(?!00)\\d{2}(?!0{4})\\d{4}\$"*/

        val dashRegex = "^(?!666|000|9\\d{2})\\d{3}-(?!00)\\d{2}-(?!0{4})\\d{4}\$"
        val spaceRegex = "^(?!666|000|9\\d{2})\\d{3} (?!00)\\d{2} (?!0{4})\\d{4}\$"
        val noDashNoSpaceRegex = "^(?!666|000|9\\d{2})\\d{3}(?!00)\\d{2}(?!0{4})\\d{4}\$"
        val nineNumbersRegex = "^\\d{9}\$"

        val ocrResponse = OCRResponse()

        for (textBlock in result.textBlocks) {
            for (textLine in textBlock.lines) {
                for (textElement in textLine.elements) {
                    val value = textElement.text.trim().toLowerCase()

                    val dashMatcher: Matcher = Pattern.compile(dashRegex).matcher(value)
                    val spaceMatcher: Matcher = Pattern.compile(spaceRegex).matcher(value)
                    val noDashNoSpaceMatcher: Matcher =
                        Pattern.compile(noDashNoSpaceRegex).matcher(value)

                    var newText = value.replace(" ", "")
                    newText = newText.replace("-", "")

                    val nineMatcher = Pattern.compile(nineNumbersRegex).matcher(newText)

                    if (dashMatcher.find()) {
                        resultSSN =
                            textElement.text.substring(dashMatcher.start(), dashMatcher.end())
                        ocrResponse.ssn = resultSSN
                        return ocrResponse
                    } else if (spaceMatcher.find()) {
                        resultSSN =
                            textElement.text.substring(spaceMatcher.start(), spaceMatcher.end())
                        ocrResponse.ssn = resultSSN
                        return ocrResponse
                    } else if (noDashNoSpaceMatcher.find()) {
                        resultSSN = textElement.text.substring(
                            noDashNoSpaceMatcher.start(),
                            noDashNoSpaceMatcher.end()
                        )
                        ocrResponse.ssn = resultSSN
                        return ocrResponse
                    } else if (nineMatcher.find()) {
                        resultSSN = newText.substring(
                            nineMatcher.start(),
                            nineMatcher.end()
                        )
                        ocrResponse.ssn = resultSSN
                        return ocrResponse
                    }
                }
            }
        }

        ocrResponse.ssn = resultSSN
        return ocrResponse
    }

    private fun parseOCRStatement(result: Text): OCRResponse {
        var documentType: DocumentType = DocumentType.none
        documentType = getDocumentType(result.text)

        if (documentType == DocumentType.none) {
            return OCRResponse()
        } else {
            val accountNumberRegex = getAccountNumberRegex(documentType)
            val dateRegex = getDateRegex(documentType)
            val interestRateRegex = getInterestRateRegex(documentType)
            return parseOCRData(
                documentType,
                result,
                accountNumberRegex,
                dateRegex,
                interestRateRegex
            )
        }
    }

    private fun parseOCRData(
        documentType: DocumentType,
        resultText: Text,
        accountNumberRegex: String,
        dateRegex: String,
        interestRateRegex: String
    ): OCRResponse {

        var accountNumber = ""
        val dates: ArrayList<String> = ArrayList()
        var statementDate = ""

        val ocrAmountArray: ArrayList<OCRRectValueResponse> = ArrayList()
        val ocrInterestRateArray: ArrayList<OCRRectValueResponse> = ArrayList()

        for (textBlock in resultText.textBlocks) {
            for (textLine in textBlock.lines) {
                for (textElement in textLine.elements) {
                    val value = textElement.text.trim().toLowerCase()

                    val pattern = Pattern.compile(accountNumberRegex)
                    val matcher: Matcher = pattern.matcher(value)

                    if (matcher.find()) {
                        // Account number capture
                        val subString = value.substring(matcher.start(), matcher.end())
                        accountNumber = subString
                    } else {
                        val match = Pattern.compile(dateRegex).matcher(value)

                        if (match.find()) {
                            // Date capture
                            val subString = value.substring(match.start(), match.end())
                            dates.add(subString)
                        } else {
                            val amountValue = getAmountValue(value, documentType)

                            if (amountValue != "") {
                                //if (val candidate = currentObservation.topCandidates(1).first) {
                                //val stringRange = 0 ..< amountValue.lastIndex
                                //val boxObservation = try ? candidate.boundingBox(stringRange)
                                //val boundingBox = boxObservation?.boundingBox ?? .zero

                                //val boundingBox  = boundingBoxFromText(resultText, amountValue)
                                val ocrRectResponse =
                                    OCRRectValueResponse(textElement.boundingBox!!, amountValue)
                                ocrAmountArray.add(ocrRectResponse)
                                //}
                            } else {
                                val interestRateRegexMatcher =
                                    Pattern.compile(interestRateRegex).matcher(value)

                                if (interestRateRegexMatcher.find()) {
                                    val interestRateValue = value.substring(
                                        interestRateRegexMatcher.start(),
                                        interestRateRegexMatcher.end()
                                    )

                                    /*if (val candidate = currentObservation.topCandidates(1).first) {
                                            val stringRange = interestRateValue.startIndex ..< interestRateValue.endIndex
                                            val boxObservation = try ? candidate.boundingBox(stringRange)
                                            val boundingBox = boxObservation?.boundingBox ??.zero*/

                                    //val boundingBox  = boundingBoxFromText(resultText, interestRateValue)
                                    val ocrRectResponse = OCRRectValueResponse(
                                        textElement.boundingBox!!,
                                        interestRateValue
                                    )
                                    ocrInterestRateArray.add(ocrRectResponse)
                                    //}
                                }
                            }
                        }
                    }
                }
            }
        }


        val formatedDate = getDateFormat(documentType)
        val secondLargestDate = getSecondLargestDate(dates, formatedDate)
        if (secondLargestDate != null && formatedDate != "") {
            statementDate = getStringDate(secondLargestDate, formatedDate)
        }

        // sorting ocrAmountArray based on y axis
        val sortedXAmountArray = ocrAmountArray
        sortedXAmountArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        val sortedXInterestArray = ocrInterestRateArray
        sortedXInterestArray.sortBy { it.boundingRect.top > it.boundingRect.top }

        val ocrResponse: OCRResponse = getOCRAmountResponse(documentType, sortedXAmountArray)
        ocrResponse.accountNumber = accountNumber
        ocrResponse.statementDate = statementDate
        ocrResponse.interestRate = getOCRInterestRate(documentType, sortedXInterestArray)
        return ocrResponse
    }

    fun mlkitReader(imageUri: Uri, context: Context, type: String) {
        val TAG = "MLKITRESULTLOGS"

        /*if (type == "ssn" || type == "mortgage" || type == "loan" || type == "driverLicense") {
            return
        }*/
        val uri = imageUri
        val image = InputImage.fromFilePath(context, uri)
        var ocrResponse = OCRResponse()

        imageWidth = image.width
        imageHeight = image.height
        //getDropboxIMGSize(imageUri)


        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        /*val result = */recognizer.process(image)
            .addOnSuccessListener { visionText ->

                val resultText = visionText.text
                Log.d(TAG, "RESULT::::$resultText")

                if (type == "ssn") {
                    ocrResponse = parseSSNNumber(visionText)
                    (context as AddDocumentPhotoActivity).setDataSSN(ocrResponse)
                } else if (type == "mortgage") {
                    ocrResponse = parseOCRStatement(visionText)
                    ocrResponse.serviceName = serviceName
                    if (context is UploadDocumentActivity) {
                        (context as UploadDocumentActivity).setData(ocrResponse)
                    } else {
                        (context as AddDocumentPhotoActivity).setData(ocrResponse)
                    }
                } else if (type == "loan") {
                    ocrResponse = parseAutoLoanOCRStatement(visionText)
                    ocrResponse.serviceName = serviceName
                    if (context is UploadDocumentActivity) {
                        (context as UploadDocumentActivity).setData(ocrResponse)
                    } else {
                        (context as AddDocumentPhotoActivity).setData(ocrResponse)
                    }

                } else if (type == "driverLicense") {
                    ocrResponse = parseDLOCRStatement(visionText)
                    ocrResponse.serviceName = serviceName
                    (context as AddDLPhotoActivity).setData(ocrResponse)
                }/* else if (type == "tax") {
                    ocrResponse = parseTaxOCRStatement(visionText, DocumentType.priorYearTaxReturns)
                    ocrResponse.serviceName = serviceName
                    (context as AddDocumentPhotoActivity).setDataTax(ocrResponse)
                } else if (type == "tax2") {
                    ocrResponse = parseTaxPage2OCRStatement(visionText, DocumentType.priorYearTaxReturns)
                    ocrResponse.serviceName = serviceName
                    (context as AddDocumentPhotoActivity).setDataTax(ocrResponse)
                } else if (type == "driverLicense") {
                    ocrResponse = parseDLOCRStatement(visionText)
                    ocrResponse.serviceName = serviceName
                    (context as AddDLPhotoActivity).setData(ocrResponse)
                } else if (type == "w2Statements") {
                    ocrResponse = parseW2OCRStatement(visionText)
                }*/


                /*for (block in visionText.textBlocks) {
                    val blockText = block.text
                    val blockCornerPoints = block.cornerPoints
                    val blockFrame = block.boundingBox
                    Log.d(TAG, "Block::::$blockText")
                    Log.d(TAG, "BlockCornerPoints::::${blockCornerPoints.toString()}")
                    Log.d(TAG, "BlockFrame::::${blockFrame.toString()}")

                    for (line in block.lines) {
                        val lineText = line.text
                        val lineCornerPoints = line.cornerPoints
                        val lineFrame = line.boundingBox
                        Log.d(TAG, "Line::::$lineText")
                        Log.d(TAG, "LineCornerPoints::::${lineCornerPoints.toString()}")
                        Log.d(TAG, "LineFrame::::${lineFrame.toString()}")

                        for (element in line.elements) {
                            val elementText = element.text
                            val elementCornerPoints = element.cornerPoints
                            val elementFrame = element.boundingBox
                            Log.d(TAG, "Element::::$elementText")
                            Log.d(
                                TAG,
                                "ElementCornerPoints::::${elementCornerPoints.contentToString()}"
                            )
                            Log.d(TAG, "ElementFrame::::${elementFrame.toString()}")
                        }
                    }
                }*/
            }
            .addOnFailureListener { e ->
                Log.d("MLKITRESULT", e.message.toString())
            }
    }

    private fun getAmountValue(text: String, documentType: DocumentType): String {
        val regex = "[0-9],*[0-9]*.*[0-9]*$"

        if (text.contains("-") || text.contains("%") || text.endsWith(",")) {
            return ""
        }

        if (!text.contains(".") && !text.contains(",")) {
            return ""
        }

        val pattern = Pattern.compile(regex)
        val matcher: Matcher = pattern.matcher(text)

        if (matcher.find()) {
            val subString: String = text.substring(matcher.start(), matcher.end())
            val hasDollarPrefix = subString.startsWith("$")
            when (documentType) {
                DocumentType.flagStarBankMortgage -> {
                    val splittedSubStrings = subString.split(" ")

                    val firstSplittedString = splittedSubStrings[0]
                    val patterns = Pattern.compile(regex)
                    val matchers: Matcher = patterns.matcher(firstSplittedString)

                    val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                    val matchersLast: Matcher = patterns.matcher(lastSplittedString)

                    return if (matchers.find() && hasDollarPrefix) {
                        "$" + firstSplittedString.substring(matchers.start(), matchers.end())
                    } else if (matchersLast.find() && hasDollarPrefix) {
                        "$" + lastSplittedString.substring(
                            matchersLast.start(),
                            matchersLast.end()
                        )
                    } else {
                        "$$subString"
                    }
                }

                DocumentType.pennyMacMortgage, DocumentType.fayServicingMortgage, DocumentType.specializedLoanServicing, DocumentType.roundPointMortgage
                -> {
                    val splittedSubStrings = subString.split(" ")

                    val firstSplittedString = splittedSubStrings[0]
                    val patterns = Pattern.compile(regex)
                    val matchers: Matcher = patterns.matcher(firstSplittedString)

                    return if (matchers.find()) {
                        "$" + firstSplittedString.substring(matchers.start(), matchers.end())
                    } else {
                        "$$subString"
                    }
                }

                DocumentType.carringtonMortgage -> {
                    val splittedSubStrings = subString.split(" ")

                    val patterns = Pattern.compile(regex)
                    val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                    val matchersLast: Matcher = patterns.matcher(lastSplittedString)

                    return if (matchersLast.find()) {
                        "$" + lastSplittedString.substring(
                            matchersLast.start(),
                            matchersLast.end()
                        )
                    } else {
                        "$$subString"
                    }
                }

                DocumentType.shellPointMortgage -> {
                    val splittedSubStrings = subString.split(" ")

                    val patterns = Pattern.compile(regex)
                    val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                    val matchersLast: Matcher = patterns.matcher(lastSplittedString)

                    return if (matchersLast.find()) {
                        "$" + lastSplittedString.substring(
                            matchersLast.start(),
                            matchersLast.end()
                        )
                    } else {
                        "$$subString"
                    }
                }

                else -> return "$$subString"
            }
        } else {
            if (documentType == DocumentType.carringtonMortgage) {
                val splittedSubStrings = text.split(" ")

                val patterns = Pattern.compile(regex)
                val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                val matchersLast: Matcher = patterns.matcher(lastSplittedString)

                if (matchersLast.find() && lastSplittedString.startsWith("$")) {
                    val receivedString =
                        lastSplittedString.substring(matchersLast.start(), matchersLast.end())
                    return "$$receivedString"
                } else {
                    val stringArray: ArrayList<String> = ArrayList()

                    var nextIndex = 0
                    for (currentSubString in splittedSubStrings) {
                        val matchersLasts: Matcher = patterns.matcher(currentSubString)

                        if (matchersLasts.find() && currentSubString.startsWith("$")) {
                            stringArray.add(currentSubString)
                            nextIndex = nextIndex.plus(1)
                            val lastCharacter = currentSubString.last()
                            if (lastCharacter.toString() == "." && nextIndex == (splittedSubStrings.size - 1)) {
                                stringArray.add(splittedSubStrings[nextIndex])
                            }
                        }

                    }
                    return if (stringArray.isEmpty()) {
                        ""
                    } else {
                        val stringBuilder = StringBuilder()
                        for (sA in stringArray) {
                            stringBuilder.append(sA)
                        }

                        //val finalAmountString = stringArray . joined ("")
                        stringBuilder.toString()
                    }
                }
            } else if (documentType == DocumentType.twentyFirstCentMortgage) {
                val splittedSubStrings = text.split(" ")

                val patterns = Pattern.compile(regex)
                val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                val matchersLast: Matcher = patterns.matcher(lastSplittedString)
                return if (matchersLast.find()) {
                    val receivedString =
                        lastSplittedString.substring(matchersLast.start(), matchersLast.end())
                    if (lastSplittedString.startsWith("$")) {
                        "$$receivedString"
                    } else {
                        ""
                    }
                } else {
                    ""
                }
            } else if (documentType == DocumentType.newRezMortgage) {
                val splittedSubStrings = text.split(" ")

                val patterns = Pattern.compile(regex)
                val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                val matchersLast: Matcher = patterns.matcher(lastSplittedString)

                return if (matchersLast.find()) {
                    val receivedString =
                        lastSplittedString.substring(matchersLast.start(), matchersLast.end())
                    if (lastSplittedString.startsWith("$")) {
                        "$$receivedString"
                    } else {
                        ""
                    }
                } else {
                    ""
                }
            } else if (documentType == DocumentType.rushMoreMortgage) {
                val splittedSubStrings = text.split(" ")
                var amountString = ""

                for (subString in splittedSubStrings) {
                    if (subString.startsWith("$")) {
                        val patterns = Pattern.compile(regex)
                        val matchersLast: Matcher = patterns.matcher(subString)

                        if (matchersLast.find()) {
                            val receivedString =
                                subString.substring(matchersLast.start(), matchersLast.end())
                            amountString = "$$receivedString"
                        }
                    }
                }
                return amountString
            } else if (documentType == DocumentType.spsMortgage) {
                val splittedSubStrings = text.split(" ")
                val patterns = Pattern.compile(regex)
                val lastSplittedString = splittedSubStrings[splittedSubStrings.size - 1]
                val matchersLast: Matcher = patterns.matcher(lastSplittedString)

                return if (matchersLast.find()) {
                    val receivedString =
                        lastSplittedString.substring(matchersLast.start(), matchersLast.end())
                    if (lastSplittedString.startsWith("$")) {
                        "$$receivedString"
                    } else {
                        ""
                    }
                } else {
                    ""
                }
            }
            return ""
        }
    }

    // This will be the statement date (The second largest date)
    private fun getSecondLargestDate(dateArray: ArrayList<String>, dateFormat: String): Date? {
        val dates: ArrayList<Date> = ArrayList()

        for (dr in dateArray) {
            //val outputFormat = SimpleDateFormat(dateFormat, Locale.US)
            try {
                val originalFormat = SimpleDateFormat(dateFormat)
                val date = originalFormat.parse(dr);
                dates.add(date!!)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }

        dates.sortBy { it.time }

        return if (dates.size > 1) {
            dates[1]
        } else if (dates.size == 1) {
            dates[0]
        } else {
            null
        }
    }

    private fun getStringDate(date: Date, dateFormat: String): String {
        val outputFormat = SimpleDateFormat(dateFormat, Locale.US)
        return outputFormat.format(date)
    }

    private fun getOCRInterestRate(
        documentType: DocumentType,
        interestArray: ArrayList<OCRRectValueResponse>
    ): String {
        var interestRate = ""

        if (documentType == DocumentType.wellsFargoMortgage) {
            // Divide in 1 group array
            // 1: x > 0.4 && x < 0.8
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.4 && xOrigin < 0.8) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.flagStarBankMortgage) {
            // Divide in 1 group array
            // 1: x < 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.freedomMortgage) {
            // Divide in 1 group array
            // 1: x < 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.pennyMacMortgage) {
            // Divide in 1 group array
            // 1: x < 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.65) {
                    arrayGroupOne.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.seleneFinanceMortgage) {
            // Divide in 1 group array
            // 1: x < 0.55
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.55) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.bayViewMortgage) {
            // Divide in 1 group array
            // 1: x < 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.newRezMortgage) {
            // Divide in 1 group array
            // 1: x < 0.65
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.65) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.loanDepotMortgage) {
            // Divide in 1 group array
            // 1: x < 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.fayServicingMortgage) {
            // Divide in 1 group array
            // 1: x < 0.4
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.4) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.chaseMortgage) {
            // Divide in 1 group array
            // 1: x < 0.4
            // 2: x > 0.4 && x < 0.7
            // 3: x > 0.7
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.4) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.mrCooperMortgage) {
            // Divide in 1 group array
            // 1: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.5) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.gregoryFundingMortgage) {
            // Divide in 1 group array
            // 1: x < 0.45
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.45) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.spsMortgage) {
            // Divide in 1 group array
            // 1: x > 0.4
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.4) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.carringtonMortgage) {
            // Divide in 1 group array
            // 1: x > 0.35
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.35) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.specializedLoanServicing) {
            // Divide in 1 group array
            // 1: x < 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.shellPointMortgage) {
            // Divide in 1 group array
            // 1: x < 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.rushMoreMortgage) {
            // Divide in 1 group array
            // 1: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.50) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.roundPointMortgage) {
            // Divide in 1 group array
            // 1: x < 0.30
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.30) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.twentyFirstCentMortgage) {
            // Divide in 1 group array
            // 1: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in interestArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.50) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                interestRate = arrayGroupOne[0].text
            }
        }
        return interestRate
    }

    private fun getOCRAmountResponse(
        documentType: DocumentType,
        amountArray: ArrayList<OCRRectValueResponse>
    ): OCRResponse {

        val ocrResponse = OCRResponse()
        if (documentType == DocumentType.wellsFargoMortgage) {
            // Divide in 3 group array
            // 1: x<0.4
            // 2: x > 0.4 && x < 0.8
            // 3: x > 0.8
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupThree: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.4) {
                    arrayGroupOne.add(item)
                } else if (xOrigin > 0.4 && xOrigin < 0.8) {
                    arrayGroupTwo.add(item)
                } else {
                    arrayGroupThree.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupThree.sortBy { it.boundingRect.top > it.boundingRect.top }

            /* logic to get amounts starts here */
            if (arrayGroupOne.size > 3) {
                ocrResponse.monthlyPayment = arrayGroupOne[3].text
            }
            if (arrayGroupOne.size > 4) {
                ocrResponse.pastDueAmount = arrayGroupOne[4].text
            }

            if (arrayGroupTwo.size > 1) {
                ocrResponse.loanTotalAmount = arrayGroupTwo[0].text
            }

        } else if (documentType == DocumentType.flagStarBankMortgage) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 5) {
                ocrResponse.monthlyPayment = arrayGroupTwo[5].text
            }

            if (arrayGroupTwo.size > 7) {
                ocrResponse.pastDueAmount = arrayGroupTwo[7].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }

        } else if (documentType == DocumentType.freedomMortgage) {
            // Divide in 2 group array
            // 1: x<0.5
            // 2: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 2) {
                ocrResponse.pastDueAmount = arrayGroupTwo[2].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.pennyMacMortgage) {
            // Divide in 2 group array
            // 1: x < 0.65
            // 2: x > 0.35
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.65) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 8) {
                ocrResponse.pastDueAmount = arrayGroupTwo[8].text
            }
            if (arrayGroupTwo.size > 4) {
                ocrResponse.monthlyPayment = arrayGroupTwo[4].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }
        } else if (documentType == DocumentType.seleneFinanceMortgage) {
            // Divide in 2 group array
            // 1: x < 0.55
            // 2: x > 0.45
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val accountMatcherLast = Pattern.compile("[a-zA-Z]").matcher(item.text)

                if (accountMatcherLast.find() || item.text.endsWith(".")) {

                } else {
                    val xOrigin = getX(item.boundingRect.left)
                    if (xOrigin < 0.55) {
                        arrayGroupOne.add(item)
                        Log.d("arrayGroupTwo", item.text)
                    } else {
                        arrayGroupTwo.add(item)
                        Log.d("arrayGroupTwo2", item.text)
                    }
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 1) {
                ocrResponse.pastDueAmount = arrayGroupTwo[1].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }
        } else if (documentType == DocumentType.bayViewMortgage) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 6) {
                ocrResponse.pastDueAmount = arrayGroupTwo[6].text
            }

            if (arrayGroupTwo.size > 1) {
                ocrResponse.monthlyPayment = arrayGroupTwo[1].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }
        } else if (documentType == DocumentType.newRezMortgage) {
            // Divide in 2 group array
            // 1: x < 0.60
            // 2: x > 0.40

            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                /*val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.60) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }*/

                val accountMatcherLast = Pattern.compile("[a-zA-Z]").matcher(item.text)

                if (accountMatcherLast.find() || item.text.endsWith(".")) {

                } else {
                    val xOrigin = getX(item.boundingRect.left)
                    if (xOrigin < 0.60) {
                        arrayGroupOne.add(item)
                    } else {
                        arrayGroupTwo.add(item)
                    }
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }


            if (arrayGroupTwo.size > 0) {
                ocrResponse.monthlyPayment = arrayGroupTwo[0].text
            }

            if (arrayGroupTwo.size > 7) {
                ocrResponse.pastDueAmount = arrayGroupTwo[7].text

                if (ocrResponse.pastDueAmount == ocrResponse.monthlyPayment) {
                    ocrResponse.pastDueAmount = arrayGroupTwo[6].text
                }
            }

            if (arrayGroupOne.size > 1) {
                ocrResponse.loanTotalAmount = arrayGroupOne[1].text
            }
        } else if (documentType == DocumentType.loanDepotMortgage) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                /*val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }*/

                val accountMatcherLast = Pattern.compile("[a-zA-Z]").matcher(item.text)

                if (accountMatcherLast.find() || item.text.endsWith(".")) {

                } else {
                    val xOrigin = getX(item.boundingRect.left)
                    if (xOrigin < 0.50) {
                        arrayGroupOne.add(item)
                    } else {
                        arrayGroupTwo.add(item)
                    }
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 7) {
                ocrResponse.pastDueAmount = arrayGroupTwo[7].text
            }
            if (arrayGroupTwo.size > 5) {
                ocrResponse.monthlyPayment = arrayGroupTwo[5].text
            }
            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }
        } else if (documentType == DocumentType.fayServicingMortgage) {
            // Divide in 2 group array
            // 1: x < 0.4
            // 2: x > 0.6
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()


            for (item in amountArray) {
                /*val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.4) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }*/

                val accountMatcherLast = Pattern.compile("[a-zA-Z]").matcher(item.text)

                if (accountMatcherLast.find() || item.text.endsWith(".")) {

                } else {
                    val xOrigin = getX(item.boundingRect.left)
                    if (xOrigin < 0.4) {
                        arrayGroupOne.add(item)
                    } else {
                        arrayGroupTwo.add(item)
                    }
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 0) {
                ocrResponse.monthlyPayment = arrayGroupTwo[0].text
            }
            if (arrayGroupTwo.size > 3) {
                ocrResponse.pastDueAmount = arrayGroupTwo[3].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }
        } else if (documentType == DocumentType.chaseMortgage) {
            // Divide in 3 group array
            // 1: x < 0.4
            // 2: x > 0.4 && x < 0.7
            // 3: x > 0.7
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupThree: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.4) {
                    arrayGroupOne.add(item)
                } else if (xOrigin > 0.4 && xOrigin < 0.7) {
                    arrayGroupTwo.add(item)
                } else {
                    arrayGroupThree.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupThree.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupThree.size > 6) {
                ocrResponse.pastDueAmount = arrayGroupThree[6].text
            }

            if (arrayGroupThree.size > 4) {
                ocrResponse.monthlyPayment = arrayGroupThree[4].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text

            }
        } else if (documentType == DocumentType.mrCooperMortgage) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                /*val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }*/

                val accountMatcherLast = Pattern.compile("[a-zA-Z]").matcher(item.text)

                if (accountMatcherLast.find() || item.text.endsWith(".")) {

                } else {
                    val xOrigin = getX(item.boundingRect.left)
                    if (xOrigin < 0.50) {
                        arrayGroupOne.add(item)
                    } else {
                        arrayGroupTwo.add(item)
                    }
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 8) {
                ocrResponse.monthlyPayment = arrayGroupOne[8].text
            }
            if (arrayGroupOne.size > 6) {
                ocrResponse.pastDueAmount = arrayGroupOne[6].text
            }

            if (arrayGroupTwo.size > 2) {
                ocrResponse.loanTotalAmount = arrayGroupTwo[2].text
            }

        } else if (documentType == DocumentType.gregoryFundingMortgage) {
            // Divide in 2 group array
            // 1: x < 0.45
            // 2: x > 0.55
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.45) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 3) {
                ocrResponse.monthlyPayment = arrayGroupTwo[3].text
            }
            if (arrayGroupTwo.size > 6) {
                ocrResponse.pastDueAmount = arrayGroupTwo[6].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.spsMortgage) {
            // Divide in 2 group array
            // 1: x > 0.4
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.4) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 0) {
                ocrResponse.monthlyPayment = arrayGroupOne[0].text
            }
            if (arrayGroupOne.size > 8) {
                ocrResponse.pastDueAmount = arrayGroupOne[8].text
            }

            if (arrayGroupOne.size > 11) {
                ocrResponse.loanTotalAmount = arrayGroupOne[11].text
            }

        } else if (documentType == DocumentType.carringtonMortgage) {
            // Divide in 2 group array
            // 1: x < 0.35
            // 2: x > 0.35
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.35) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupOne.size > 3) {
                ocrResponse.monthlyPayment = arrayGroupOne[3].text
            } else if (arrayGroupOne.size == 1) {
                ocrResponse.monthlyPayment = arrayGroupOne[0].text
            }
            if (arrayGroupOne.size > 4) {
                ocrResponse.pastDueAmount = arrayGroupOne[4].text
            }

            val updatedArrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in arrayGroupTwo) {
                if (getY(item.boundingRect.top) < 70) {
                    updatedArrayGroupTwo.add(item)
                }
            }

            updatedArrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (updatedArrayGroupTwo.size > 0) {
                ocrResponse.loanTotalAmount = updatedArrayGroupTwo[0].text
            }

        } else if (documentType == DocumentType.specializedLoanServicing) {
            // Divide in 2 group array
            // 1: x < 0.50
            // 2: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 5) {
                ocrResponse.monthlyPayment = arrayGroupTwo[arrayGroupTwo.size - 5].text
            }

            if (arrayGroupTwo.size > 3) {
                ocrResponse.pastDueAmount = arrayGroupTwo[3].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.shellPointMortgage) {
            // Divide in 2 group array
            // 1: x < 0.50
            // 2: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 4) {
                ocrResponse.monthlyPayment = arrayGroupTwo[4].text
            }

            if (arrayGroupTwo.size > 6) {
                ocrResponse.pastDueAmount = arrayGroupTwo[6].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.rushMoreMortgage) {
            // Divide in 2 group array
            // 1: x < 0.50
            // 2: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                /*val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }*/

                val accountMatcherLast = Pattern.compile("[a-zA-Z]").matcher(item.text)

                if (accountMatcherLast.find() || item.text.endsWith(".")) {

                } else {
                    val xOrigin = getX(item.boundingRect.left)
                    if (xOrigin < 0.50) {
                        arrayGroupOne.add(item)
                    } else {
                        arrayGroupTwo.add(item)
                    }
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            for (arrayGroup in arrayGroupTwo) {
                Log.d("arrayGroupTwo", arrayGroup.text)
            }

            if (arrayGroupTwo.size > 3) {
                ocrResponse.monthlyPayment = arrayGroupTwo[3].text
            }

            if (arrayGroupTwo.size > 5) {
                ocrResponse.pastDueAmount = arrayGroupTwo[5].text
            }

            if (arrayGroupTwo.size > 6) {
                ocrResponse.loanTotalAmount = arrayGroupTwo[6].text
            }

        } else if (documentType == DocumentType.roundPointMortgage) {
            // Divide in 2 group array
            // 1: x < 0.30
            // 2: x > 0.30 && x < 0.70
            // 3: x > 0.70
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.30) {
                    arrayGroupOne.add(item)
                } else if (xOrigin > 0.30 && xOrigin < 0.70) {
                    // no values needed for this span
                } else {
                    arrayGroupTwo.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 5) {
                ocrResponse.monthlyPayment = arrayGroupTwo[5].text
            }

            if (arrayGroupTwo.size > 8) {
                ocrResponse.pastDueAmount = arrayGroupTwo[8].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text
            }

        } else if (documentType == DocumentType.twentyFirstCentMortgage) {
            // Divide in 2 group array
            // 1: x < 0.50
            // 2: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            ocrResponse.monthlyPayment = arrayGroupOne.last().text

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne[0].text
            }
        } else if (documentType == DocumentType.usBankMortgage) {
            // Divide in 2 group array
            // 1: x < 0.50
            // 2: x > 0.50
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.50) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            if (arrayGroupTwo.size > 4) {
                ocrResponse.monthlyPayment = arrayGroupTwo[4].text
            }

            if (arrayGroupOne.size > 5) {
                ocrResponse.loanTotalAmount = arrayGroupOne[5].text
            }
        }
        return ocrResponse
    }

    // Implementation for auto loan ocr detection starts from here
    enum class AutoLoanDocumentType {
        globalLendingAutoLoan,//d
        capitalOneAutoLoan,//d
        toyotaFinanceAutoLoan,//d
        cpsAutoLoan,//d
        santanderConsumerUSAutoLoan,//d
        mrCooperAutoLoan, //d
        none
    }

    private fun getAutoLoanDocumentType(strings: String): AutoLoanDocumentType {
        val string = strings.toLowerCase()
        return if (string.contains("global lending")) {
            serviceName = "Global Lending"
            AutoLoanDocumentType.globalLendingAutoLoan
        } else if (string.contains("capital one")) {
            serviceName = "Capital One"
            AutoLoanDocumentType.capitalOneAutoLoan
        } else if (string.contains("toyota")) {
            serviceName = "Toyota"
            AutoLoanDocumentType.toyotaFinanceAutoLoan
        } else if (string.contains("consumer portfolio services")) {
            serviceName = "Consumer Portfolio Services"
            AutoLoanDocumentType.cpsAutoLoan
        } else if (string.contains("santander consumer usa")) {
            serviceName = "Santander Consumer USA"
            AutoLoanDocumentType.santanderConsumerUSAutoLoan
        } else if (string.contains("mr. cooper")) {
            serviceName = "Mr. Cooper"
            AutoLoanDocumentType.mrCooperAutoLoan
        } else {
            AutoLoanDocumentType.none
        }
    }

    private fun getAutoLoanDocumentType(strings: ArrayList<String>): AutoLoanDocumentType {
        var documentType: AutoLoanDocumentType = AutoLoanDocumentType.none
        for (string in strings) {
            if (string.contains("global lending")) {
                documentType = AutoLoanDocumentType.globalLendingAutoLoan
            } else if (string.contains("capital one")) {
                return AutoLoanDocumentType.capitalOneAutoLoan
            } else if (string.contains("toyota")) {
                return AutoLoanDocumentType.toyotaFinanceAutoLoan
            } else if (string.contains("consumer portfolio services")) {
                return AutoLoanDocumentType.cpsAutoLoan
            } else if (string.contains("santander consumer usa")) {
                return AutoLoanDocumentType.santanderConsumerUSAutoLoan
            } else if (string.contains("mr. cooper")) {
                return AutoLoanDocumentType.mrCooperAutoLoan
            } else {
                return AutoLoanDocumentType.none
            }
        }
        return documentType

    }

    private fun getAutoLoanAccountNumberRegex(documentType: AutoLoanDocumentType): String {
        var patternText = ""
        when (documentType) {
            AutoLoanDocumentType.globalLendingAutoLoan, AutoLoanDocumentType.cpsAutoLoan, AutoLoanDocumentType.santanderConsumerUSAutoLoan -> {
                patternText = "^[0-9]{10}$"
            }

            AutoLoanDocumentType.capitalOneAutoLoan -> {
                patternText = "^[0-9]{13}$"
            }

            AutoLoanDocumentType.toyotaFinanceAutoLoan -> {
                patternText = "^[0-9]+[0-9]{7}$"
            }

            AutoLoanDocumentType.mrCooperAutoLoan -> {
                patternText = "[0-9]{10}"
            }

            else -> {
                patternText = ""
            }
        }
        return patternText
    }

    private fun getAutoLoanDateRegex(documentType: AutoLoanDocumentType): String {
        var patternText = ""
        if (documentType == AutoLoanDocumentType.globalLendingAutoLoan) {
            patternText = "[a-z]+ [0-9]+, [0-9]{4}"
        } else if (documentType == AutoLoanDocumentType.capitalOneAutoLoan || documentType == AutoLoanDocumentType.toyotaFinanceAutoLoan || documentType == AutoLoanDocumentType.cpsAutoLoan ||
            documentType == AutoLoanDocumentType.santanderConsumerUSAutoLoan || documentType == AutoLoanDocumentType.mrCooperAutoLoan
        ) {
            patternText = "[0-9]{2}/[0-9]{2}/[0-9]{4}"
        }

        return patternText
    }

    private fun getAutoLoanDateFormat(documentType: AutoLoanDocumentType): String {
        var dateFormat = ""
        when (documentType) {
            AutoLoanDocumentType.globalLendingAutoLoan
            -> dateFormat = "MMMM dd, yyyy"

            AutoLoanDocumentType.capitalOneAutoLoan, AutoLoanDocumentType.toyotaFinanceAutoLoan, AutoLoanDocumentType.cpsAutoLoan, AutoLoanDocumentType.santanderConsumerUSAutoLoan, AutoLoanDocumentType.mrCooperAutoLoan
            -> dateFormat = "MM/dd/yyyy"

            else -> {
                dateFormat = ""
            }

        }
        return dateFormat
    }

    private fun getAutoLoanVINRegex(documentType: AutoLoanDocumentType): String {
        if (documentType == AutoLoanDocumentType.globalLendingAutoLoan) {
            return "^[0-9]*[A-Z]*[a-z]*[0-9]*[A-Z]*[a-z]*$"
        }
        return "^[0-9]*[A-Z]*[a-z]*[0-9]*[A-Z]*[a-z]*$"
    }

    private fun parseAutoLoanOCRStatement(resultText: Text): OCRResponse {
        var documentType: AutoLoanDocumentType = AutoLoanDocumentType.none
        documentType = getAutoLoanDocumentType(resultText.text)

        if (documentType == AutoLoanDocumentType.none) {
            return OCRResponse()
        } else {
            val accountNumberRegex = getAutoLoanAccountNumberRegex(documentType)
            val dateRegex = getAutoLoanDateRegex(documentType)
            return parseAutoLoanOCRData(documentType, resultText, accountNumberRegex, dateRegex)
        }
    }

    private fun parseAutoLoanOCRData(
        documentType: AutoLoanDocumentType,
        resultText: Text,
        accountNumberRegex: String,
        dateRegex: String
    ): OCRResponse {

        var accountNumber = ""
        val dateArray: ArrayList<String> = ArrayList()
        var statementDate = ""

        val ocrAmountArray: ArrayList<OCRRectValueResponse> = ArrayList()
        val ocrVINArray: ArrayList<OCRRectValueResponse> = ArrayList()


        for (textBlock in resultText.textBlocks) {
            for (textLine in textBlock.lines) {
                for (textElement in textLine.elements) {
                    val value = textElement.text

                    val splittedString = value.split(" ")

                    val accountMatcher = Pattern.compile(accountNumberRegex).matcher(value)
                    lateinit var accountMatcherToyoto: Matcher
                    if (documentType == AutoLoanDocumentType.toyotaFinanceAutoLoan) {
                        accountMatcherToyoto = Pattern.compile("^[0-9]+ [0-9]{7}\$").matcher(value)
                    }

                    val splittedLastString = splittedString.last()
                    val accountMatcherLast =
                        Pattern.compile(accountNumberRegex).matcher(splittedLastString)

                    val dateRegexMatcher = Pattern.compile(dateRegex).matcher(value)

                    if (accountMatcher.find()) {
                        val subString =
                            value.substring(accountMatcher.start(), accountMatcher.end())
                        accountNumber = subString
                    } else if (accountMatcherLast.find()) {
                        val subString =
                            splittedLastString.substring(
                                accountMatcherLast.start(),
                                accountMatcherLast.end()
                            )
                        accountNumber = subString
                    } else if (documentType == AutoLoanDocumentType.toyotaFinanceAutoLoan && accountMatcherToyoto.find()) {
                        val subString =
                            value.substring(
                                accountMatcherToyoto.start(),
                                accountMatcherToyoto.end()
                            )
                        accountNumber = subString
                    } else if (dateRegexMatcher.find()) {
                        val subString =
                            value.substring(dateRegexMatcher.start(), dateRegexMatcher.end())
                        dateArray.add(subString)
                    } else if (!getAutoLoanAmountValue(value, documentType).isEmpty()) {
                        val amountValue = getAutoLoanAmountValue(value, documentType)

                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = 0 ..< amountValue.lastIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                                val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, amountValue)
                        val ocrRectResponse =
                            OCRRectValueResponse(textElement.boundingBox!!, amountValue)
                        ocrAmountArray.add(ocrRectResponse)
                        //}
                    } else if (!getAutoLoanVINValue(documentType, value).isEmpty()) {
                        val vinValue = getAutoLoanVINValue(documentType, value)
                        /*if (
                        val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = vinValue.startIndex ..< vinValue.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                                val boundingBox = boxObservation?.boundingBox ?? .zero*/

                        //val boundingBox  = boundingBoxFromText(resultText, vinValue)
                        val ocrRectResponse =
                            OCRRectValueResponse(textElement.boundingBox!!, vinValue)
                        ocrVINArray.add(ocrRectResponse)
                        //}
                    }
                }
            }
        }

        val secondLargestDate = getSecondLargestDate(dateArray, getAutoLoanDateFormat(documentType))

        if (secondLargestDate != null) {
            statementDate = getStringDate(secondLargestDate, getAutoLoanDateFormat(documentType))
        }

        // sorting ocrAmountArray based on y axis
        ocrAmountArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        ocrVINArray.sortBy { it.boundingRect.top > it.boundingRect.top }

        val ocrResponse = getAutoLoanOCRAmountResponse(documentType, ocrAmountArray)
        ocrResponse.accountNumber = accountNumber
        ocrResponse.statementDate = statementDate
        ocrResponse.vin = getOCRVINResponse(documentType, ocrVINArray)
        return ocrResponse
    }

    private fun getAutoLoanAmountValue(text: String, documentType: AutoLoanDocumentType): String {
        val regex = "[0-9],*[0-9]*.*[0-9]*$"

        if (text.contains("-") || text.contains("%") || text.endsWith(",")) {
            return ""
        }

        if (!text.contains(".") && !text.contains(",")) {
            return ""
        }

        val hasDollarPrefix = text.startsWith("$")

        val patterns = Pattern.compile(regex)
        val matchers: Matcher = patterns.matcher(text)

        if (matchers.find() && hasDollarPrefix) {
            val subString = text.substring(matchers.start(), matchers.end())
            return "$$subString"
        } else {
            if (documentType == AutoLoanDocumentType.globalLendingAutoLoan) {
                val splittedString = text.split(" ")
                val firstSplit = splittedString.first()

                val match = Pattern.compile(regex).matcher(firstSplit)

                if (match.find()) {
                    val subString = firstSplit.substring(match.start(), match.end())
                    return "$$subString"
                } else if (Pattern.compile(regex).matcher(text).find()) {
                    val range = Pattern.compile(regex).matcher(text)
                    val subString = text.substring(range.start(), range.end())
                    return "$$subString"
                } else {
                    return ""
                }
            } else if (documentType == AutoLoanDocumentType.santanderConsumerUSAutoLoan) {
                val splittedString = text.split(" ")

                val match = Pattern.compile(regex).matcher(splittedString.last())
                if (match.find()) {
                    val subString = text.substring(match.start(), match.end())
                    val hasDollarPrefix = splittedString.last().startsWith("$")
                    if (hasDollarPrefix) {
                        return "$$subString"
                    } else {
                        return ""
                    }
                } else {
                    return ""
                }
            }
            return ""
        }
    }

    private fun getAutoLoanVINValue(documentType: AutoLoanDocumentType, text: String): String {
        if (documentType == AutoLoanDocumentType.capitalOneAutoLoan || documentType == AutoLoanDocumentType.toyotaFinanceAutoLoan ||
            documentType == AutoLoanDocumentType.cpsAutoLoan || documentType == AutoLoanDocumentType.santanderConsumerUSAutoLoan
        ) {
            return ""
        }
        val regex = getAutoLoanVINRegex(documentType)

        val patterns = Pattern.compile(regex)
        val matchers: Matcher = patterns.matcher(text)

        if (matchers.find()) {
            val subString = text.substring(matchers.start(), matchers.end())
            return subString
        } else {
            return ""
        }
    }

    private fun getAutoLoanOCRAmountResponse(
        documentType: AutoLoanDocumentType,
        amountArray: ArrayList<OCRRectValueResponse>
    ): OCRResponse {

        val ocrResponse = OCRResponse()
        if (documentType == AutoLoanDocumentType.globalLendingAutoLoan) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5

            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            /*for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }*/

            /*arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }*/

            val updatedArrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            /*for (i in arrayGroupOne) {
                val yOrigin = getY(i.boundingRect.top)
                if (yOrigin > 0.40 && yOrigin < 0.75) {
                    updatedArrayGroupOne.add(i)
                }
            }*/

            /* logic to get amounts starts here */
            if (amountArray.size > 4) {
                ocrResponse.monthlyPayment = amountArray[4].text
            }
            if (amountArray.size > 0) {
                ocrResponse.pastDueAmount = amountArray[0].text
            }

            if (amountArray.size > 1) {
                ocrResponse.loanTotalAmount = amountArray[amountArray.size - 2].text
            }

        } else if (documentType == AutoLoanDocumentType.capitalOneAutoLoan) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5

            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }

            /* logic to get amounts starts here */
            if (arrayGroupOne.size > 0) {
                ocrResponse.monthlyPayment = arrayGroupOne.first().text
            }
            if (arrayGroupOne.size > 1) {
                ocrResponse.pastDueAmount = arrayGroupOne[1].text
            }

            if (arrayGroupTwo.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupTwo.first().text
            }

        } else if (documentType == AutoLoanDocumentType.toyotaFinanceAutoLoan) {
            // Divide in 1 group array
            // 1: x < 0.45

            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.45) {
                    arrayGroupOne.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            /* logic to get amounts starts here */
            if (arrayGroupOne.size > 0) {
                ocrResponse.pastDueAmount = arrayGroupOne.first().text
            }
            if (arrayGroupOne.size > 3) {
                ocrResponse.monthlyPayment = arrayGroupOne[3].text
            }

            if (arrayGroupOne.size > 0) {
                ocrResponse.loanTotalAmount = arrayGroupOne.last().text
            }

        } else if (documentType == AutoLoanDocumentType.cpsAutoLoan) {
            // Divide in 1 group array
            // 1: x > 0.5

            /*val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.5) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }*/

            /* logic to get amounts starts here */
            if (amountArray.size > 0) {
                ocrResponse.monthlyPayment = amountArray.first().text
            }
            if (amountArray.size > 1) {
                ocrResponse.pastDueAmount = amountArray[1].text
            }

            if (amountArray.size > 4) {
                ocrResponse.loanTotalAmount = amountArray[4].text
            }

        } else if (documentType == AutoLoanDocumentType.santanderConsumerUSAutoLoan) {
            // Divide in 1 group array
            // 1: x > 0.5

            /*val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin > 0.5) {
                    arrayGroupOne.add(item)
                }
            }

            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }*/

            /* logic to get amounts starts here */
            if (amountArray.size > 0) {
                ocrResponse.monthlyPayment = amountArray[0].text
            }
            if (amountArray.size > 1) {
                ocrResponse.pastDueAmount = amountArray[1].text
            }

            if (amountArray.size > 4) {
                ocrResponse.loanTotalAmount = amountArray[4].text
            }

        } else if (documentType == AutoLoanDocumentType.mrCooperAutoLoan) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5
            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
            val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in amountArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                } else {
                    arrayGroupTwo.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }


            if (arrayGroupOne.size > 4) {
                ocrResponse.monthlyPayment = arrayGroupOne[4].text
            }

            if (arrayGroupOne.size > 6) {
                ocrResponse.pastDueAmount = arrayGroupOne[6].text
            }

            if (arrayGroupTwo.size > 1) {
                ocrResponse.loanTotalAmount = arrayGroupTwo[1].text
            }

        }
        return ocrResponse
    }

    private fun getOCRVINResponse(
        documentType: AutoLoanDocumentType,
        vinArray: ArrayList<OCRRectValueResponse>
    ): String {

        var vinText = ""
        if (documentType == AutoLoanDocumentType.globalLendingAutoLoan) {
            // Divide in 2 group array
            // 1: x < 0.5
            // 2: x > 0.5

            val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

            for (item in vinArray) {
                val xOrigin = getX(item.boundingRect.left)
                if (xOrigin < 0.5) {
                    arrayGroupOne.add(item)
                }
            }


            arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

            /* logic to get amounts starts here */
            if (arrayGroupOne.size > 0) {
                vinText = arrayGroupOne[0].text
            }

        }
        return vinText
    }

    private fun parseTaxOCRStatement(
        resultText: Text,
        documentType: DocumentType
    ): OCRResponse {
        if (documentType == DocumentType.none) {
            return OCRResponse()
        } else {
            val amountRegex = "^[0-9]*,[0-9]*.$"
            val year = "[0-9]{4}$"

            return parseTaxOCRData(documentType, resultText, year, amountRegex)
        }
    }

    private fun parseTaxOCRData(
        documentType: DocumentType,
        resultText: Text,
        yearRegex: String,
        amountRegex: String
    ): OCRResponse {

        val yearArray: ArrayList<OCRRectValueResponse> = ArrayList()
        val ocrAmountArray: ArrayList<OCRRectValueResponse> = ArrayList()

        for (textBlock in resultText.textBlocks) {
            for (textLine in textBlock.lines) {
                for (textElement in textLine.elements) {
                    val value = textElement.text.trim()

                    val yearRegexMatcher = Pattern.compile(yearRegex).matcher(value)
                    val amountRegexMatcher = Pattern.compile(amountRegex).matcher(value)

                    if (yearRegexMatcher.find()) {
                        val subString =
                            value.substring(yearRegexMatcher.start(), yearRegexMatcher.end())
                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = subString.startIndex ..< subString.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val response = OCRRectValueResponse(textElement.boundingBox!!, subString)
                        yearArray.add(response)
                        //}
                    } else if (amountRegexMatcher.find()) {
                        val subString =
                            value.substring(amountRegexMatcher.start(), amountRegexMatcher.end())
                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = subString.startIndex ..< subString.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val ocrRectResponse =
                            OCRRectValueResponse(textElement.boundingBox!!, (subString))
                        ocrAmountArray.add(ocrRectResponse)
                        //}
                    } else {
                        val splittedStrings = value.split(" ")

                        for (subString in splittedStrings) {

                            val yearRegex2Matcher = Pattern.compile(yearRegex).matcher(value)

                            if (yearRegex2Matcher.find()) {
                                val subString = value.substring(
                                    yearRegex2Matcher.start(),
                                    yearRegex2Matcher.end()
                                )
                                /*if ( val candidate = currentObservation.topCandidates(1).first) {
                                    val stringRange = subString.startIndex ..< subString.endIndex
                                    val boxObservation = try ? candidate.boundingBox(stringRange)
                                    val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                //val boundingBox  = boundingBoxFromText(resultText, subString)
                                val response =
                                    OCRRectValueResponse(textElement.boundingBox!!, (subString))
                                yearArray.add(response)
                                //  }
                            } else if (subString.startsWith("(") || subString.endsWith(")")) {
                                var updatedString = subString.replace("(", "")
                                updatedString = subString.replace(")", "")
                                val exactYearPattern = "^[0-9]{4}$"
                                if (matches(updatedString, exactYearPattern)) {
                                    /*if (val candidate = currentObservation.topCandidates(1).first) {
                                        val stringRange = updatedString.startIndex ..< updatedString.endIndex
                                        val boxObservation = try ? candidate.boundingBox(stringRange)
                                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                    //val boundingBox  = boundingBoxFromText(resultText, updatedString)
                                    val response = OCRRectValueResponse(
                                        textElement.boundingBox!!,
                                        (updatedString)
                                    )
                                    yearArray.add(response)
                                    //}
                                }
                            }
                        }

                        var index = -1
                        for (i in splittedStrings) {
                            index = index.plus(1)

                            val currentSplittedString = splittedStrings[index]
                            val firstStringRegex = "^[0-9]+,$"
                            val lastStringRegex = "^[0-9]+.$"
                            val finalString: StringBuilder = StringBuilder()

                            val firstStringRegexMatcher =
                                Pattern.compile(firstStringRegex).matcher(currentSplittedString)

                            if (firstStringRegexMatcher.find()) {
                                val subSubString = currentSplittedString.substring(
                                    firstStringRegexMatcher.start(),
                                    firstStringRegexMatcher.end()
                                )
                                finalString.append((subSubString))

                                val nextIndex = index + 1
                                if (nextIndex < splittedStrings.size) {
                                    val nextSplittedString = splittedStrings[nextIndex]
                                    val lastStringRegexMatcher = Pattern.compile(lastStringRegex)
                                        .matcher(currentSplittedString)

                                    if (lastStringRegexMatcher.find()) {
                                        val finalNextSplittedString = nextSplittedString.substring(
                                            lastStringRegexMatcher.start(),
                                            lastStringRegexMatcher.end()
                                        )
                                        finalString.append(finalNextSplittedString)
                                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                                            val stringRange = subSubString.startIndex ..< subSubString.endIndex
                                            val boxObservation = try ? candidate.boundingBox(stringRange)
                                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                        //val boundingBox  = boundingBoxFromText(resultText, finalString.toString())
                                        val response = OCRRectValueResponse(
                                            textElement.boundingBox!!,
                                            finalString.toString()
                                        )
                                        ocrAmountArray.add(response)
                                        //}
                                    }
                                }
                            } else {
                                val newAmountRegex = "^[0-9]*,*[0-9]*.*$"

                                val amountRegexMatcher =
                                    Pattern.compile(amountRegex).matcher(currentSplittedString)
                                val newAmountRegexMatcher =
                                    Pattern.compile(newAmountRegex).matcher(currentSplittedString)

                                if (amountRegexMatcher.find()) {
                                    val subString = currentSplittedString.substring(
                                        amountRegexMatcher.start(),
                                        amountRegexMatcher.end()
                                    )
                                    /*if ( val candidate = currentObservation.topCandidates(1).first && matches(subString, "[0-9]+")) {
                                        val stringRange = subString.startIndex ..< subString.endIndex
                                        val boxObservation = try ? candidate.boundingBox(stringRange)
                                        val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                    //val boundingBox  = boundingBoxFromText(resultText, subString)
                                    val ocrRectResponse =
                                        OCRRectValueResponse(textElement.boundingBox!!, (subString))
                                    ocrAmountArray.add(ocrRectResponse)
                                    //}
                                } else if (newAmountRegexMatcher.find()) {
                                    val subString = currentSplittedString.substring(
                                        newAmountRegexMatcher.start(),
                                        newAmountRegexMatcher.end()
                                    )
                                    /*if ( val candidate = currentObservation.topCandidates(1).first && matches((subString), "[0-9]+")) {
                                        val stringRange = subString.startIndex ..< subString.endIndex
                                        val boxObservation = try ? candidate.boundingBox(stringRange)
                                        val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                    //val boundingBox  = boundingBoxFromText(resultText, subString)
                                    val ocrRectResponse =
                                        OCRRectValueResponse(textElement.boundingBox!!, subString)
                                    ocrAmountArray.add(ocrRectResponse)
                                    //}
                                }
                            }
                        }
                    }
                }
            }
        }

        // sorting ocrAmountArray based on y axis
        val sortedXAmountArray = ocrAmountArray
        sortedXAmountArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        val sortedXYearArray = yearArray
        sortedXYearArray.sortBy { it.boundingRect.top > it.boundingRect.top }

        val year = getYear(sortedXYearArray)
        val ocrResponse = getAmountValues(sortedXAmountArray, year)
        ocrResponse.year = year
        return ocrResponse
    }

    private fun getAmountValues(
        amountArray: ArrayList<OCRRectValueResponse>,
        years: String
    ): OCRResponse {

        val ocrResponse = OCRResponse()

        var year = years
        var yAxisMargin = 0.038

        if (year == "") {
            year = "2021"
        }
        val integerYear = Integer.parseInt(year)
        if (integerYear < 2021) {
            yAxisMargin = 0.025
        }

        // Logic for getting wages/salaries
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
        val arrayGroupTwo: ArrayList<OCRRectValueResponse> = ArrayList()
        val arrayGroupThree: ArrayList<OCRRectValueResponse> = ArrayList()
        val arrayGroupFour: ArrayList<OCRRectValueResponse> = ArrayList()
        val arrayGroupFive: ArrayList<OCRRectValueResponse> = ArrayList()
        val arrayGroupSix: ArrayList<OCRRectValueResponse> = ArrayList()

        for (amountItem in amountArray) {
            val xOrigin = getX(amountItem.boundingRect.left)
            val yOrigin = getY(amountItem.boundingRect.top)
            if (xOrigin > 0.80) {
                if (yOrigin > (0.49 + yAxisMargin) && yOrigin < (0.52 + yAxisMargin)) {
                    arrayGroupOne.add(amountItem)
                }
            } else if (xOrigin > 0.75) {
//                if yOrigin > 0.4 {
//                    arrayGroupTwo.add(amountItem)
//                }
            }

            if ((xOrigin > 0.46 && xOrigin < 0.50) && (yOrigin > (0.44 + yAxisMargin) && yOrigin < (0.456 + yAxisMargin))) {
                arrayGroupSix.add(amountItem)
            } else if ((xOrigin > 0.46 && xOrigin < 0.50) && (yOrigin > (0.456 + yAxisMargin) && yOrigin < (0.472 + yAxisMargin))) {
                arrayGroupFive.add(amountItem)
            } else if ((xOrigin > 0.46 && xOrigin < 0.50) && (yOrigin > (0.472 + yAxisMargin) && yOrigin < (0.488 + yAxisMargin))) {
                arrayGroupFour.add(amountItem)
            } else if ((xOrigin > 0.46 && xOrigin < 0.50) && (yOrigin > (0.488 + yAxisMargin) && yOrigin < (0.504 + yAxisMargin))) {
                arrayGroupThree.add(amountItem)
            } else if ((xOrigin > 0.46 && xOrigin < 0.50) && (yOrigin > (0.504 + yAxisMargin) && yOrigin < (0.520 + yAxisMargin))) {
                arrayGroupTwo.add(amountItem)
            }
        }

        arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
        arrayGroupTwo.sortBy { it.boundingRect.top > it.boundingRect.top }
        arrayGroupThree.sortBy { it.boundingRect.top > it.boundingRect.top }
        arrayGroupFour.sortBy { it.boundingRect.top > it.boundingRect.top }
        arrayGroupFive.sortBy { it.boundingRect.top > it.boundingRect.top }
        arrayGroupSix.sortBy { it.boundingRect.top > it.boundingRect.top }

        if (arrayGroupOne.size > 0) {
            ocrResponse.wagesAndSalaries = arrayGroupOne[0].text
        }

        if (arrayGroupTwo.size > 0) {
            ocrResponse.taxExemptInterest = arrayGroupTwo[0].text
        }

        if (arrayGroupThree.size > 0) {
            ocrResponse.qualifiedDividends = arrayGroupThree[0].text
        }

        if (arrayGroupFour.size > 0) {
            ocrResponse.iraDistributions = arrayGroupFour[0].text
        }

        if (arrayGroupFive.size > 0) {
            ocrResponse.pensionsAndAnnuities = arrayGroupFive[0].text
        }

        if (arrayGroupSix.size > 0) {
            ocrResponse.socialSecurityBenefits = arrayGroupSix[0].text
        }

        return ocrResponse
    }

    private fun getYear(yearArray: ArrayList<OCRRectValueResponse>): String {
        var yearText = ""
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

        for (year in yearArray) {
            val xOrigin = getX(year.boundingRect.left)
            if (xOrigin > 0.4 && xOrigin < 0.6) {
                arrayGroupOne.add(year)
            }
        }

        arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

        if (arrayGroupOne.size > 0) {
            yearText = arrayGroupOne.first().text
        }

        return yearText
    }

    private fun parseTaxPage2OCRStatement(
        resultText: Text,
        documentType: DocumentType
    ): OCRResponse {
        if (documentType == DocumentType.none) {
            return OCRResponse()
        } else {
            val amountRegex = "^[0-9]*,*[0-9]*.*$"
            return parseTaxPage2OCRData(documentType, resultText, amountRegex)
        }
    }

    private fun parseTaxPage2OCRData(
        documentType: DocumentType,
        resultText: Text,
        amountRegex: String
    ): OCRResponse {

        val ocrAmountArray: ArrayList<OCRRectValueResponse> = ArrayList()
        var year = ""


        for (textBlock in resultText.textBlocks) {
            for (textLine in textBlock.lines) {
                for (textElement in textLine.elements) {
                    val value = textElement.text.trim().toLowerCase()

                    val splittedStrings = value.split(" ")

                    for (splitItem in splittedStrings) {
                        if (splitItem.contains("(") && splitItem.contains(")")) {
                            val rangeMatcher = Pattern.compile("[0-9]").matcher(splitItem)

                            if (rangeMatcher.find()) {
                                val yearString =
                                    splitItem.substring(rangeMatcher.start(), rangeMatcher.end())
                                year = yearString
                            }
                        }
                    }

                    val amountRangeMatcher = Pattern.compile("[0-9]$").matcher(value)

                    if (amountRangeMatcher.find()) {
                        val subString =
                            value.substring(amountRangeMatcher.start(), amountRangeMatcher.end())
                        /*if (val candidate = currentObservation.topCandidates(1).first) {
                        val stringRange = subString.startIndex ..< subString.endIndex
                        val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/

                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val ocrRectResponse =
                            OCRRectValueResponse(textElement.boundingBox!!, (subString))
                        ocrAmountArray.add(ocrRectResponse)
                        //}
                    }

                    val amountRegexMatcher = Pattern.compile(amountRegex).matcher(value)

                    if (amountRegexMatcher.find()) {
                        val subString =
                            value.substring(amountRegexMatcher.start(), amountRegexMatcher.end())
                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = subString.startIndex ..< subString.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val ocrRectResponse =
                            OCRRectValueResponse(textElement.boundingBox!!, subString)
                        ocrAmountArray.add(ocrRectResponse)
                        //}
                    } else {
                        val splittedStrings = value.split(" ")

                        var index = -1
                        for (i in splittedStrings) {
                            index = index.plus(1)
                            val currentSplittedString = splittedStrings[index]
                            val firstStringRegex = "^[0-9]+,$"
                            val lastStringRegex = "^[0-9]+.$"

                            val firstStringRegexMatcher =
                                Pattern.compile(firstStringRegex).matcher(currentSplittedString)

                            val finalString: StringBuilder = StringBuilder()
                            if (firstStringRegexMatcher.find()) {
                                val subSubString = currentSplittedString.substring(
                                    firstStringRegexMatcher.start(),
                                    firstStringRegexMatcher.end()
                                )
                                finalString.append(subSubString)

                                val nextIndex = index + 1
                                if (nextIndex < splittedStrings.size) {
                                    val nextSplittedString = splittedStrings[nextIndex]
                                    val lastStringRegexMatcher =
                                        Pattern.compile(lastStringRegex).matcher(nextSplittedString)
                                    if (lastStringRegexMatcher.find()) {
                                        val finalNextSplittedString = nextSplittedString.substring(
                                            lastStringRegexMatcher.start(),
                                            lastStringRegexMatcher.end()
                                        )
                                        finalString.append(finalNextSplittedString)
                                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                                            val stringRange = subSubString.startIndex ..< subSubString.endIndex
                                            val boxObservation = try ? candidate.boundingBox(stringRange)
                                                val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                        //val boundingBox  = boundingBoxFromText(resultText, finalString.toString())
                                        val response = OCRRectValueResponse(
                                            textElement.boundingBox!!,
                                            finalString.toString()
                                        )
                                        ocrAmountArray.add(response)
                                        //}
                                    }
                                }
                            } else {
                                val newAmountRegex = "^[0-9]*,*[0-9]*.*$"

                                val amountRegexMatcher =
                                    Pattern.compile(amountRegex).matcher(currentSplittedString)
                                val newAmountRegexMatcher =
                                    Pattern.compile(newAmountRegex).matcher(currentSplittedString)

                                if (amountRegexMatcher.find()) {
                                    val subString = currentSplittedString.subSequence(
                                        amountRegexMatcher.start(),
                                        amountRegexMatcher.end()
                                    )
                                    /*if (val candidate = currentObservation.topCandidates(1).first && matches(subString, "[0-9]+")) {
                                        val stringRange = subString.startIndex ..< subString.endIndex
                                        val boxObservation = try ? candidate.boundingBox(stringRange)
                                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                    //val boundingBox  = boundingBoxFromText(resultText, subString.toString())
                                    val ocrRectResponse = OCRRectValueResponse(
                                        textElement.boundingBox!!,
                                        subString.toString()
                                    )
                                    ocrAmountArray.add(ocrRectResponse)
                                    // }
                                } else if (newAmountRegexMatcher.find()) {
                                    val subString = currentSplittedString.substring(
                                        newAmountRegexMatcher.start(),
                                        newAmountRegexMatcher.end()
                                    )
                                    /*if ( val candidate = currentObservation.topCandidates(1).first && matches(subString,"[0-9]+")) {
                                        val stringRange = subString.startIndex ..< subString.endIndex
                                        val boxObservation = try ? candidate.boundingBox(stringRange)
                                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                                    //val boundingBox  = boundingBoxFromText(resultText, subString)
                                    val ocrRectResponse =
                                        OCRRectValueResponse(textElement.boundingBox!!, (subString))
                                    ocrAmountArray.add(ocrRectResponse)
                                    // }
                                }
                            }
                        }
                    }
                }
            }
        }

        // sorting ocrAmountArray based on y axis
        val sortedXAmountArray = ocrAmountArray
        sortedXAmountArray.sortBy { it.boundingRect.top > it.boundingRect.top }

        val ocrResponse = getPage2AmountValues(sortedXAmountArray, year)
        return ocrResponse
    }

    private fun getPage2AmountValues(
        amountArray: ArrayList<OCRRectValueResponse>,
        years: String
    ): OCRResponse {

        var year = years

        val ocrResponse = OCRResponse()
        if (year == "") {
            year = "2021"
        }
        val integerYear = Integer.parseInt(year)
        var yAxisMargin: Double = 0.0
        if (integerYear < 2021) {
            yAxisMargin = 0.025
        }

        // Logic for getting wages/salaries
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

        for (amountItem in amountArray) {
            val xOrigin = getX(amountItem.boundingRect.left)
            val yOrigin = getY(amountItem.boundingRect.top)


            if (xOrigin > 0.77) {
                if (yOrigin > (0.625 + yAxisMargin) && yOrigin < (0.655 + yAxisMargin)) {
                    arrayGroupOne.add(amountItem)
                }
            } else if (xOrigin > 0.75) {
                // if yOrigin > 0.4 {
                // arrayGroupTwo.add(amountItem)
                // }
            }
        }

        arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

        if (arrayGroupOne.size > 0) {
            ocrResponse.overPaidAmount = arrayGroupOne[0].text
        }

        if (arrayGroupOne.size > 1) {
            ocrResponse.refundAmount = arrayGroupOne[1].text
        }

        return ocrResponse
    }

    // OCR detection for W2 statement:
// Capturing systemName, grossDistribution and year from W2 Statement
    private fun parseW2OCRStatement(resultText: Text): OCRResponse {
        val nameRegex = "^[A-Z]*[a-z]*[A-Z]*[a-z]*$"
        val amountRegex = "^[0-9],*[0-9]*.*[0-9]*$"
        val yearRegex = "[0-9]{4}$"
        return parseW2OCRData(resultText, nameRegex, amountRegex, yearRegex)
    }

    private fun parseW2OCRData(
        resultText: Text,
        nameRegex: String,
        amountRegex: String,
        yearRegex: String
    ): OCRResponse {

        val nameRectResponseArray: ArrayList<OCRRectValueResponse> = ArrayList()
        val yearRectResponseArray: ArrayList<OCRRectValueResponse> = ArrayList()
        val amountRectResponseArray: ArrayList<OCRRectValueResponse> = ArrayList()


        for (textBlock in resultText.textBlocks) {
            for (textLine in textBlock.lines) {
                for (textElement in textLine.elements) {
                    val value = textElement.text.trim()

                    val nameTextPattern = nameRegex
                    val yearTextPattern = yearRegex

                    val nameTextPatternMatcher = Pattern.compile(nameTextPattern).matcher(value)
                    val yearTextPatternMatcher = Pattern.compile(yearTextPattern).matcher(value)
                    val amountRegexMatcher = Pattern.compile(amountRegex).matcher(value)

                    if (nameTextPatternMatcher.find()) {
                        val subString = value.substring(
                            nameTextPatternMatcher.start(),
                            nameTextPatternMatcher.end()
                        )
                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = value.startIndex ..< value.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val response = OCRRectValueResponse(textElement.boundingBox!!, (subString))
                        nameRectResponseArray.add(response)
                        //}
                    } else if (yearTextPatternMatcher.find()) {
                        val subString = value.substring(
                            yearTextPatternMatcher.start(),
                            yearTextPatternMatcher.end()
                        )
                        /*if (
                            val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = value.startIndex ..< value.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val response = OCRRectValueResponse(textElement.boundingBox!!, (subString))
                        yearRectResponseArray.add(response)
                        //}
                    } else if (amountRegexMatcher.find()) {
                        val subString =
                            value.substring(amountRegexMatcher.start(), amountRegexMatcher.end())
                        /*if ( val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = value.startIndex ..< value.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, subString)
                        val response = OCRRectValueResponse(textElement.boundingBox!!, (subString))
                        amountRectResponseArray.add(response)
                        //}
                    } else {
                        /*if (val candidate = currentObservation.topCandidates(1).first) {
                            val stringRange = value.startIndex ..< value.endIndex
                            val boxObservation = try ? candidate.boundingBox(stringRange)
                            val boundingBox = boxObservation?.boundingBox ?? .zero*/
                        //val boundingBox  = boundingBoxFromText(resultText, value)
                        val response = OCRRectValueResponse(textElement.boundingBox!!, value)
                        nameRectResponseArray.add(response)
                        //}
                    }
                }
            }
        }

        val ocrResponse = OCRResponse()
        ocrResponse.w2Name = getNameValue(nameRectResponseArray)
        ocrResponse.w2GrossDistribution = getGrossDistribution(amountRectResponseArray)
        ocrResponse.w2Year = getW2Year(yearRectResponseArray)
        return ocrResponse
    }

    private fun getNameValue(array: ArrayList<OCRRectValueResponse>): String {

        val sortedXArray = array
        sortedXArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
        var name = ""

        for (item in sortedXArray) {
            val xOrigin = getX(item.boundingRect.left)
            if (xOrigin < 0.15) {
                arrayGroupOne.add(item)
            }
        }

        arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }

        if (arrayGroupOne.size > 1) {
            name = arrayGroupOne[1].text
        }

        return name
    }

    private fun getGrossDistribution(array: ArrayList<OCRRectValueResponse>): String {
        val sortedXArray = array
        sortedXArray.sortBy { it.boundingRect.left > it.boundingRect.left }
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
        var grossDistribution = ""

        for (item in sortedXArray) {
            val xOrigin = getX(item.boundingRect.left)
            if (xOrigin > 0.48 && xOrigin < 0.70) {
                arrayGroupOne.add(item)
            }
        }

        arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
        if (arrayGroupOne.size > 0) {
            grossDistribution = arrayGroupOne[0].text
        }
        return grossDistribution
    }

    fun getW2Year(array: ArrayList<OCRRectValueResponse>): String {
        val sortedXArray = array
        sortedXArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()
        var w2Year = ""

        for (item in sortedXArray) {
            val xOrigin = getX(item.boundingRect.left)
            val yOrigin = getY(item.boundingRect.top)
            if (xOrigin > 0.55 && (yOrigin > 0.78 && yOrigin < 0.85)) {
                arrayGroupOne.add(item)
            }
        }

        arrayGroupOne.sortBy { it.boundingRect.top > it.boundingRect.top }
        if (arrayGroupOne.size > 0) {
            w2Year = arrayGroupOne[0].text
        }
        return w2Year
    }

    // OCR detection for Driver's License
    private fun parseDLOCRStatement(resultText: Text): OCRResponse {

        val dlNoRegex = "[A-Z]*[0-9]+$"
        val nameRegex = "[A-Z]+$"
        val dobRegex = "[0-9]{2}/[0-9]{2}/[0-9]{4}"
        val expireDateRegex = "[0-9]{2}/[0-9]{2}/[0-9]{4}"
        return parseDLOCRData(resultText, dlNoRegex, nameRegex, dobRegex, expireDateRegex)
    }

    private fun isStateAddress(inputString: String): Pair<String, String>? {
        val regexPattern = """\b([A-Z]{2})\s(\d{5})(?:-\d{4})?\b""".toRegex()
        val matchResult = regexPattern.find(inputString)

        if (matchResult != null) {
            val stateCode = matchResult.groupValues[1]
            val zipCode = matchResult.groupValues[2]
            return Pair(stateCode, zipCode)
        } else {
            return null
        }
    }

    private fun parseDLOCRData(
        resultText: Text,
        dlNoRegex: String,
        nameRegex: String,
        dobRegex: String,
        expireDateRegex: String
    ): OCRResponse {
        val ocrResponse = OCRResponse()

        val nameRectResponseArray: ArrayList<OCRRectValueResponse> = ArrayList()
        val dateRectResponseArray: ArrayList<OCRRectValueResponse> = ArrayList()

        var nextTrue = false
        for (textBlock in resultText.textBlocks) {
            var position = -1

            for (textLine in textBlock.lines) {
                if (isAddress(textLine.text)) {
                    ocrResponse.address = textLine.text
                }
                val stateLine = isStateAddress(textLine.text)
                if (stateLine != null) {
                    ocrResponse.address = ocrResponse.address + textLine.text
                    ocrResponse.postalCode = stateLine.second
                    ocrResponse.state = stateLine.first
                    val city = textLine.text
                    ocrResponse.city =
                        city.replace(stateLine.first, "").replace(stateLine.second, "")
                            .replace(",", " ").replace("|", " ").trim()
                }

                if (textLine.text.contains("GIVEN NAMES", true)) {
                    ocrResponse.nameOnLicense = isLikelyName(textLine.text)
                }
                position = position.plus(1)
                if (ocrResponse.address == "" && textLine.text.contains("Address", true)) {
                    if (textLine.text.split("Address").size > 1) {
                        ocrResponse.address = textLine.text.split("Address")[1].toString().trim()
                    } else {
                        ocrResponse.address = textBlock.lines[position + 1].text
                    }
                }

                if (nextTrue) {

                    if (textLine.text.equals("DRIVER LICENSE", true)) {

                    } else {
                        ocrResponse.address = textLine.text
                        if (textLine.text.contains("DOB")) {
                            ocrResponse.address = textLine.text.split("DOB")[0]
                        }

                        if (isPostalCode(ocrResponse.address)) {
                            ocrResponse.postalCode = ocrResponse.address
                        } else {
                            ocrResponse.postalCode = ""
                            ocrResponse.city = ""
                            ocrResponse.state = ""
                        }
                        nextTrue = false
                    }
                }

                if (textLine.text.contains("FN")) {
                    var fn = textLine.text.split("FN")
                    if (fn.size > 1) {
                        ocrResponse.nameOnLicense = fn[1]
                    }
                    nextTrue = true
                }

                if (textLine.text.contains("LN")) {
                    var fn = textLine.text.split("LN")
                    if (fn.size > 1) {
                        ocrResponse.lastName = fn[1]
                    }
                }

                for (textElement in textLine.elements) {
                    val value = textElement.text.trim()

                    if (isPostalCode(value)) {
                        ocrResponse.postalCode = value
                    }

                    val dlNoRegexMatcher = Pattern.compile(dlNoRegex).matcher(value)
                    val nameRegexMatcher = Pattern.compile(nameRegex).matcher(value)

                    if (dlNoRegexMatcher.find()) {
                        val subString =
                            value.substring(dlNoRegexMatcher.start(), dlNoRegexMatcher.end())
                        // condition for driving license number
                        if (matches(
                                subString,
                                "^[A-Z]+[0-9]+$"
                            ) && ocrResponse.licenseNumber.isEmpty()
                        ) {
                            ocrResponse.licenseNumber = subString
                        } else {
                            val splittedString = value.split(" ")

                            for (split in splittedString) {
                                val dobRegexMatcher = Pattern.compile(dobRegex).matcher(split)

                                if (dobRegexMatcher.find()) {
                                    val subStrings = split.substring(
                                        dobRegexMatcher.start(),
                                        dobRegexMatcher.end()
                                    )

                                    val response =
                                        OCRRectValueResponse(
                                            textElement.boundingBox!!,
                                            (subStrings)
                                        )
                                    dateRectResponseArray.add(response)
                                    //}
                                }
                            }
                        }
                    } else if (nameRegexMatcher.find()) {
                        val subString =
                            value.substring(nameRegexMatcher.start(), nameRegexMatcher.end())
                        val response = OCRRectValueResponse(textElement.boundingBox!!, (subString))
                        nameRectResponseArray.add(response)
                        //}
                    } else {
                        var splittedString = value.split(" ")

                        for (split in splittedString) {

                            val dobRegexMatcher = Pattern.compile(dobRegex).matcher(split)

                            if (dobRegexMatcher.find()) {
                                val subString =
                                    split.substring(dobRegexMatcher.start(), dobRegexMatcher.end())
                                val response =
                                    OCRRectValueResponse(textElement.boundingBox!!, (subString))
                                dateRectResponseArray.add(response)
                                //}
                            }
                        }
                    }
                }
            }
        }

        nameRectResponseArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        dateRectResponseArray.sortBy { it.boundingRect.top > it.boundingRect.top }

        if (ocrResponse.nameOnLicense == "") {
            ocrResponse.nameOnLicense = getLicenseName(nameRectResponseArray)
        }
        val strings = getDates(dateRectResponseArray)
        ocrResponse.dob = strings[0]
        ocrResponse.expireDate = strings[1]
        return ocrResponse
    }

    fun isPostalCode(text: String): Boolean {
        // Define a regular expression pattern for a US postal code (ZIP code)
        val postalCodePattern = Regex("\b\\d{5}(?:-\\d{4})?\b")

        // Check if the text matches the postal code pattern
        return postalCodePattern.containsMatchIn(text)
    }

    fun isAddress(text: String): Boolean {
        // Define a regular expression pattern for a US address (simplified for example purposes)
        val addressPattern = Regex("""\d+\s+\w+\s+\w+\s*,\s*\w+\s*,?\s*\d{5}(-\d{4})?""")

        // Check if the text matches the address pattern
        return addressPattern.containsMatchIn(text)
    }

    fun isLikelyName(text: String): String {
        // Define a regular expression pattern for a name (simplified for example purposes)

        if (text.contains("GIVEN NAME")) {
            return text.split("GIVEN NAMES")[1].toString().trim()
        }
        return ""
    }

    private fun getLicenseName(array: ArrayList<OCRRectValueResponse>): String {

        val nameOnLicense: StringBuilder = java.lang.StringBuilder()
        val arrayGroupOne: ArrayList<OCRRectValueResponse> = ArrayList()

        for (item in array) {
            val xOrigin = getX(item.boundingRect.left)
            if (xOrigin > 0.40 && xOrigin < 0.60) {
                arrayGroupOne.add(item)
            }
        }

        if (arrayGroupOne.size > 4) {
            nameOnLicense.append(arrayGroupOne[4].text).append(" ")
        }

        if (arrayGroupOne.size > 5) {
            nameOnLicense.append(arrayGroupOne[5].text)
        }

        return nameOnLicense.toString()
    }

    private fun getDates(array: ArrayList<OCRRectValueResponse>): ArrayList<String> {
        var dob = ""
        var expiryDate = ""
        /*val ySortedArray = array
        ySortedArray.sortBy { it.boundingRect.top > it.boundingRect.top }
        if (ySortedArray.size > 1) {
            dob = ySortedArray[1].text
        }

        if (ySortedArray.size > 0) {
            expiryDate = ySortedArray[0].text
        }*/
        val ySortedArray: ArrayList<Date> = ArrayList()
        val format = SimpleDateFormat("MM/dd/yyyy")
        for (ar in array) {
            try {
                if (ar.text != "") {
                    val date = format.parse(ar.text)
                    if (date != null) {
                        ySortedArray.add(date)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val dateFormat = SimpleDateFormat("MM/dd/yyyy")

        ySortedArray.sortBy { it.time }

        if (ySortedArray.size > 0) {
            try {
                dob = dateFormat.format(ySortedArray[0])
            } catch (e: ParseException) {
                e.printStackTrace()
            }
        }

        if (ySortedArray.size > 2) {
            try {
                expiryDate = dateFormat.format(ySortedArray[2])
            } catch (e: ParseException) {
                e.printStackTrace()
            }
        } else if (ySortedArray.size > 1) {
            try {
                expiryDate = dateFormat.format(ySortedArray[1])
            } catch (e: ParseException) {
                e.printStackTrace()
            }
        }

        val string: ArrayList<String> = ArrayList()
        string.add(dob)
        string.add(expiryDate)
        return string
    }

    private fun matches(string: String, pattern: String): Boolean {
        val matcher = Pattern.compile(pattern).matcher(string)
        return matcher.find()
    }

    private fun boundingBoxFromText(resultText: Text, amountValue: String): android.graphics.Rect {
        for (textblock in resultText.textBlocks) {
            for (textLine in textblock.lines) {
                for (textElement in textLine.elements) {
                    if (textElement.equals(amountValue)) {
                        val boundingBox = textElement.boundingBox
                        return boundingBox!!
                    }
                }
            }
        }
        return android.graphics.Rect()
    }

    private fun getDropboxIMGSize(uri: Uri) {
        val options: BitmapFactory.Options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(File(uri.path!!).getAbsolutePath(), options)
        imageHeight = options.outHeight
        imageWidth = options.outWidth
    }

    private fun getX(left: Int): Double {
        return left.toDouble() / imageWidth.toDouble()
    }

    private fun getY(top: Int): Double {
        return (1 - (top.toDouble() / imageHeight.toDouble()))
    }
}