package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import upca.example.lidil.models.Coupon

class CouponViewModel : ViewModel() {
    fun find(code: String, coupons: List<Coupon>): Coupon? = coupons.firstOrNull { it.code.equals(code.trim(), true) }
    fun isValid(code: String, coupons: List<Coupon>): Boolean = find(code, coupons) != null
}
