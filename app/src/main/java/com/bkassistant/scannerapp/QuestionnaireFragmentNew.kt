package com.bkassistant.scannerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bkassistant.scannerapp.adapter.QuestionnaireAdapter
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentProfileBinding
import com.bkassistant.scannerapp.databinding.FragmentQuestionnaireNewBinding
import com.bkassistant.scannerapp.model.QuestionnaireModel
import com.bkassistant.scannerapp.utils.BkUtils.Companion.getQuestionnaireList

class QuestionnaireFragmentNew : BaseFragment() {
    lateinit var questionnaireNewBinding: FragmentQuestionnaireNewBinding
    lateinit var questionnaireModelList: ArrayList<QuestionnaireModel>
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        questionnaireNewBinding =
            FragmentQuestionnaireNewBinding.inflate(inflater, container, false)

        return questionnaireNewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        questionnaireModelList = getQuestionnaireList()
        questionnaireNewBinding.recyclerview.layoutManager = LinearLayoutManager(context)
        val questionnaireAdapter = QuestionnaireAdapter(questionnaireModelList, requireContext())
        questionnaireNewBinding.recyclerview.adapter = questionnaireAdapter
    }
}