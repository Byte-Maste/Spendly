package com.example.spendly.data

enum class ServiceType(val displayName: String, val url: String) {
    SWIGGY("Swiggy", "https://www.swiggy.com/my-account"),
    ZOMATO("Zomato", "https://www.zomato.com"),
    BLINKIT("Blinkit", "https://blinkit.com/account"),
    ZEPTO("Zepto", "https://www.zeptonow.com/account/orders"),
    BIGBASKET("BigBasket", "https://www.bigbasket.com/member/my-account/")
}
