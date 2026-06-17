package com.example.viewmodel

sealed interface ActionState {
    object Idle : ActionState
    data class Loading(val msg: String) : ActionState
    data class Success(val successMsg: String) : ActionState
    data class Error(val errorMsg: String) : ActionState
    data class ToastMessage(val text: String) : ActionState
}
