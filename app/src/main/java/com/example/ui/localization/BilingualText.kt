package com.example.ui.localization

import com.example.data.local.AppLanguage

fun bi(language: AppLanguage, en: String, hi: String): String =
    if (language == AppLanguage.HI) hi else en
