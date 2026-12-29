package com.neatroots.coffee_app.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neatroots.coffee_app.data.location.LocationTracker
import com.neatroots.coffee_app.di.AppContainer
import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CheckoutTotals
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.PaymentMethod
import com.neatroots.coffee_app.domain.repository.CartRepository
import com.neatroots.coffee_app.domain.repository.OrderRepository
import com.neatroots.coffee_app.domain.usecase.CalculateCheckoutTotalsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val deliveryType: DeliveryType = DeliveryType.DELIVER,
    val deliveryAddress: String = "",
    val couponInput: String = "",
    val appliedCoupon: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH_ON_DELIVERY,
    val totals: CheckoutTotals = CheckoutTotals(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val placedOrderId: String? = null,
)

class CheckoutViewModel(
    private val cartRepository: CartRepository = AppContainer.cartRepository,
    private val orderRepository: OrderRepository = AppContainer.orderRepository,
    private val locationTracker: LocationTracker = AppContainer.locationTracker,
    private val checkoutTotalsUseCase: CalculateCheckoutTotalsUseCase = AppContainer.calculateCheckoutTotalsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            cartRepository.observeCartItems().collect { items ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        items = items,
                        totals = checkoutTotalsUseCase(
                            items = items,
                            deliveryType = current.deliveryType,
                            couponInput = current.appliedCoupon,
                        ),
                    )
                }
            }
        }
        viewModelScope.launch {
            locationTracker.currentLocation.collect { location ->
                _uiState.update { it.copy(deliveryAddress = location.displayAddress) }
            }
        }
    }

    fun selectDeliveryType(type: DeliveryType) {
        _uiState.update { current ->
            current.copy(
                deliveryType = type,
                totals = checkoutTotalsUseCase(
                    items = current.items,
                    deliveryType = type,
                    couponInput = current.appliedCoupon,
                ),
                errorMessage = null,
            )
        }
    }

    fun onCouponInputChange(value: String) {
        _uiState.update { it.copy(couponInput = value.uppercase()) }
    }

    fun applyCoupon() {
        _uiState.update { current ->
            val result = checkoutTotalsUseCase(
                items = current.items,
                deliveryType = current.deliveryType,
                couponInput = current.couponInput,
            )
            current.copy(
                appliedCoupon = if (!result.isCouponError && result.appliedCouponCode != null) {
                    result.appliedCouponCode
                } else {
                    ""
                },
                totals = result,
            )
        }
    }

    fun removeCoupon() {
        _uiState.update { current ->
            current.copy(
                couponInput = "",
                appliedCoupon = "",
                totals = checkoutTotalsUseCase(
                    items = current.items,
                    deliveryType = current.deliveryType,
                    couponInput = "",
                ),
            )
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method, errorMessage = null) }
    }

    fun placeOrder() {
        val current = _uiState.value
        // Duplicate-order guard: ignore repeated taps while an order is already being placed.
        if (current.isSubmitting || current.placedOrderId != null) return
        if (current.items.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Your bag is empty.") }
            return
        }
        if (current.deliveryType == DeliveryType.DELIVER && current.deliveryAddress.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please add a delivery address.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                val order = orderRepository.placeOrder(
                    items = current.items,
                    totals = current.totals,
                    deliveryType = current.deliveryType,
                    deliveryAddress = current.deliveryAddress,
                    paymentMethod = current.paymentMethod,
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        placedOrderId = order.orderId,
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "Could not place order. Please try again.",
                    )
                }
            }
        }
    }
}
