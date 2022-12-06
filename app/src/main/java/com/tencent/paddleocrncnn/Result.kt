package com.tencent.paddleocrncnn

// this class is used for color detection and store data inside this model class
class Result(
    var left: Int,
    var top: Int,
    var right: Int,
    var bot: Int,
    var confidence: Float,
    var label: String
)