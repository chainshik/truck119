package com.comkan.truck119.ui.repairshop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class RepairShopViewModelFactory(
    private val repository: RepairShopRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RepairShopEditViewModel(repository) as T
    }
}