package com.comkan.truck119.ui.repairshop

import com.comkan.truck119.data.repairshop.RepairShopApi
import com.comkan.truck119.data.repairshop.RepairShopUpdateRequest

class RepairShopRepository(
    private val api: RepairShopApi
) {

    suspend fun getMyShop(token: String) =
        api.getMyRepairShop()

    suspend fun updateMyShop(
        token: String,
        request: RepairShopUpdateRequest
    ) =
        api.updateMyRepairShop(request)
}